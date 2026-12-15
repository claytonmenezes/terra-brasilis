package com.terrabrasilis.estudio;

import com.geckolib.animatable.GeoEntity;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.WritableByteChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.lwjgl.system.MemoryUtil;

/**
 * Estúdio de filmagem (só em desenvolvimento, com -Pestudio): lê um roteiro de estudio/cmd.txt e move a câmera, roda
 * comandos, fotografa e grava o que o jogo desenha. Não faz parte do jar do mod.
 */
@EventBusSubscriber(modid = "terrabrasilis", value = Dist.CLIENT)
public final class Estudio {
    private static final Path DIR = Path.of("estudio");
    private static final Path CMD = DIR.resolve("cmd.txt");
    private static final int FPS = 30;

    private static final ArrayDeque<String> queue = new ArrayDeque<>();
    private static int wait;

    /** Pontos {x, y, z, alvoX, alvoY, alvoZ}; nulo = câmera normal. */
    private static List<double[]> path;
    private static long pathStart;
    private static double pathSecs;
    private static float fov = 60;
    private static int follow = -1;
    private static Vec3 pos = Vec3.ZERO;
    private static Method setPosition;

    private static Process ffmpeg;
    private static ArrayBlockingQueue<NativeImage> frames;
    private static Thread writer;
    private static long recStart;
    private static long recFrames;
    private static long recTotal;
    private static int rendered;
    private static String recName;
    private static volatile int inFlight;

    private Estudio() {}

    private static void log(String s) {
        try {
            Files.writeString(DIR.resolve("log.txt"), s + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (Exception ignored) {}
    }

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        mc.options.pauseOnLostFocus = false;
        if (mc.level == null || mc.player == null) return;
        try {
            if (Files.exists(CMD)) {
                List<String> lines = Files.readAllLines(CMD);
                Files.delete(CMD);
                queue.clear();
                wait = 0;
                queue.addAll(lines);
            }
        } catch (Exception e) {
            log("ERRO leitura " + e);
        }
        if (wait > 0) {
            wait--;
            return;
        }
        while (!queue.isEmpty() && wait == 0) {
            String line = queue.poll().strip();
            if (line.isEmpty() || line.startsWith("#")) continue;
            try {
                run(mc, line);
            } catch (Throwable t) {
                log("ERRO [" + line + "] " + t);
            }
            if (queue.isEmpty()) log("FIM");
        }
    }

    private static void run(Minecraft mc, String line) throws Exception {
        if (line.startsWith("/")) {
            var server = mc.getSingleplayerServer();
            server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), line.substring(1)));
            return;
        }
        String[] a = line.split("\\s+");
        switch (a[0]) {
            case "wait" -> wait = Integer.parseInt(a[1]);
            case "sync" -> { // espera a gravação acabar
                if (ffmpeg != null) {
                    queue.addFirst("sync");
                    wait = 2;
                }
            }
            case "echo" -> log(line.substring(5));
            case "where" -> log("player " + mc.player.position() + " yaw " + mc.player.getYRot() + " cam " + pos);
            case "size" -> mc.getWindow().setWindowed(Integer.parseInt(a[1]), Integer.parseInt(a[2]));
            case "hud" -> hud = a[1].equals("1");
            case "quit" -> mc.stop();
            case "rd" -> mc.options.renderDistance().set(Integer.parseInt(a[1]));
            case "key" -> {
                for (KeyMapping k : mc.options.keyMappings) if (k.getName().equals(a[1])) k.setDown(a[2].equals("1"));
            }
            case "close" -> mc.setScreenAndShow(null);
            // path <segundos> <fov> x,y,z,ax,ay,az ...   (segundos 0 = parada)
            case "path" -> {
                List<double[]> p = new ArrayList<>();
                for (int i = 3; i < a.length; i++) {
                    String[] n = a[i].split(",");
                    double[] d = new double[6];
                    for (int j = 0; j < 6; j++) d[j] = Double.parseDouble(n[j]);
                    p.add(d);
                }
                pathSecs = Double.parseDouble(a[1]);
                fov = Float.parseFloat(a[2]);
                pathStart = System.nanoTime();
                follow = -1;
                path = p;
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            }
            // follow <tipo>: os pontos passam a ser relativos à entidade desse tipo mais perto do jogador
            case "follow" -> {
                Entity best = null;
                for (Entity e : mc.level.entitiesForRendering()) {
                    if (!e.getType().toString().endsWith(a[1])) continue;
                    if (best == null || e.distanceTo(mc.player) < best.distanceTo(mc.player)) best = e;
                }
                follow = best == null ? -1 : best.getId();
                if (best == null) log("ERRO follow: sem " + a[1]);
            }
            case "free" -> {
                path = null;
                mc.options.setCameraType(CameraType.FIRST_PERSON);
            }
            case "fp" -> mc.options.setCameraType(CameraType.FIRST_PERSON);
            // anim <tipo> <controlador> <animação>, em todas as entidades carregadas no servidor
            case "anim" -> {
                var server = mc.getSingleplayerServer();
                var dim = mc.level.dimension();
                server.execute(() -> {
                    int n = 0;
                    for (Entity e : server.getLevel(dim).getAllEntities()) {
                        if (e.getType().toString().endsWith(a[1]) && e instanceof GeoEntity g) {
                            g.triggerAnim(a[2], a[3]);
                            n++;
                        }
                    }
                    log("anim " + a[3] + " x" + n);
                });
            }
            case "list" -> {
                for (Entity e : mc.level.entitiesForRendering())
                    if (a.length < 2 || e.getType().toString().contains(a[1])) log(e.getType() + " " + e.position() + " yaw " + e.getYRot());
            }
            case "shot" -> Screenshot.takeScreenshot(mc.gameRenderer.mainRenderTarget(), img -> {
                try (img) {
                    img.writeToFile(DIR.resolve("shots").resolve(a[1] + ".png"));
                    log("foto " + a[1] + " " + img.getWidth() + "x" + img.getHeight());
                } catch (Exception e) {
                    log("ERRO foto " + e);
                }
            });
            case "rec" -> {
                recName = a[1];
                recTotal = Math.round(Double.parseDouble(a[2]) * FPS);
                recFrames = 0;
                rendered = 0;
                int w = mc.gameRenderer.mainRenderTarget().width, h = mc.gameRenderer.mainRenderTarget().height;
                ffmpeg = new ProcessBuilder("ffmpeg", "-y", "-loglevel", "error", "-f", "rawvideo", "-pix_fmt", "rgba", "-s", w + "x" + h,
                        "-r", "" + FPS, "-i", "-", "-f", "pulse", "-thread_queue_size", "1024", "-i", "estudio.monitor",
                        "-vf", "scale=1920:1080:flags=lanczos:force_original_aspect_ratio=increase,crop=1920:1080",
                        "-c:v", "h264_nvenc", "-preset", "p5", "-rc", "vbr", "-cq", "17", "-b:v", "0", "-pix_fmt", "yuv420p",
                        "-c:a", "pcm_s16le", "-shortest", DIR.resolve("rec").resolve(recName + ".mkv").toString())
                        .redirectError(DIR.resolve("ffmpeg.log").toFile()).start();
                frames = new ArrayBlockingQueue<>(400);
                OutputStream out = ffmpeg.getOutputStream();
                Process proc = ffmpeg;
                writer = new Thread(() -> {
                    try (WritableByteChannel ch = Channels.newChannel(out)) {
                        for (long n = 0; n < recTotal; n++) {
                            try (NativeImage img = frames.take()) {
                                ByteBuffer b = MemoryUtil.memByteBuffer(img.getPointer(), img.getWidth() * img.getHeight() * 4);
                                while (b.hasRemaining()) ch.write(b);
                            }
                        }
                    } catch (Exception e) {
                        log("ERRO gravação " + e);
                    }
                    try {
                        proc.waitFor();
                    } catch (InterruptedException ignored) {}
                    log("gravado " + recName + " quadros " + recTotal + " desenhados " + rendered);
                    ffmpeg = null;
                }, "estudio-ffmpeg");
                writer.start();
                recStart = System.nanoTime();
            }
            // cuca wake|phase N|lethal|attack 0/1|move x y z|auto 0/1|sing|staff|state NOME
            case "cuca" -> server(mc, level -> {
                for (Entity e : level.getAllEntities()) {
                    if (!(e instanceof com.terrabrasilis.cuca.CucaEntity c)) continue;
                    var p = level.players().getFirst();
                    switch (a[1]) {
                        case "wake" -> log("wake " + c.cauldronEntity().awaken(p));
                        case "phase" -> c.fight().enterPhase(Integer.parseInt(a[2]), false);
                        case "lethal" -> c.fight().startLethal(true);
                        case "attack" -> {
                            c.triggerAnim("action", "cast");
                            c.fight().phase().attack(c.fight(), p, a[2].equals("1"));
                        }
                        case "move" -> c.fight().moveTo(new net.minecraft.core.BlockPos(Integer.parseInt(a[2]), Integer.parseInt(a[3]), Integer.parseInt(a[4])));
                        case "auto" -> c.fight().autonomous = a[2].equals("1");
                        case "sing" -> com.terrabrasilis.cuca.CucaLullaby.start(c.fight());
                        case "staff" -> c.fight().staff();
                        case "reset" -> c.cauldronEntity().reset(level);
                        default -> log("ERRO cuca " + line);
                    }
                }
            });
            case "matinta" -> server(mc, level -> {
                for (Entity e : level.getAllEntities()) {
                    if (!(e instanceof com.terrabrasilis.matinta.MatintaEntity m)) continue;
                    if (a[1].equals("fight")) m.startFight(level.players().getFirst());
                    else m.setState(com.terrabrasilis.matinta.MatintaState.byName(a[1]));
                }
            });
            case "iara" -> server(mc, level -> {
                for (Entity e : level.getAllEntities())
                    if (e instanceof com.terrabrasilis.iara.IaraEntity i) i.setState(com.terrabrasilis.iara.IaraState.byName(a[1]));
            });
            case "curupira" -> server(mc, level -> {
                for (Entity e : level.getAllEntities())
                    if (e instanceof com.terrabrasilis.curupira.CurupiraEntity c) {
                        if (a[1].equals("fight")) c.startFight(level.players().getFirst(), level.players());
                        else c.setState(com.terrabrasilis.curupira.CurupiraState.byName(a[1]));
                    }
            });
            // go <tipo> x y z velocidade: manda o bicho andar até lá
            case "go" -> server(mc, level -> {
                for (Entity e : level.getAllEntities())
                    if (e.getType().toString().endsWith(a[1]) && e instanceof net.minecraft.world.entity.Mob m)
                        log("go " + m.getNavigation().moveTo(Double.parseDouble(a[2]), Double.parseDouble(a[3]), Double.parseDouble(a[4]), Double.parseDouble(a[5])));
            });
            // ground x z: altura do chão
            case "ground" -> server(mc, level -> log("ground " + a[1] + " " + a[2] + " = " + level.getHeight(
                    net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Integer.parseInt(a[1]), Integer.parseInt(a[2]))));
            default -> log("ERRO comando " + line);
        }
    }

    /** Um quadro a cada 1/30 s do relógio; se o jogo atrasar, repete o último para o tempo não encolher. */
    @SubscribeEvent
    static void frame(RenderFrameEvent.Post event) {
        if (ffmpeg == null || recFrames >= recTotal) return;
        rendered++;
        long due = (System.nanoTime() - recStart) * FPS / 1_000_000_000L + 1;
        int n = (int) Math.min(due - recFrames, recTotal - recFrames);
        if (n <= 0) return;
        recFrames += n;
        Screenshot.takeScreenshot(Minecraft.getInstance().gameRenderer.mainRenderTarget(), img -> {
            for (int i = 1; i < n; i++) {
                NativeImage copy = new NativeImage(img.getWidth(), img.getHeight(), false);
                copy.copyFrom(img);
                frames.offer(copy);
            }
            frames.offer(img);
        });
    }

    private static void server(Minecraft mc, java.util.function.Consumer<net.minecraft.server.level.ServerLevel> job) {
        var server = mc.getSingleplayerServer();
        var dim = mc.level.dimension();
        server.execute(() -> {
            try {
                job.accept(server.getLevel(dim));
            } catch (Throwable t) {
                log("ERRO servidor " + t);
            }
        });
    }

    private static boolean hud;

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    static void gui(net.neoforged.neoforge.client.event.RenderGuiEvent.Pre event) {
        if (!hud) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    static void hand(net.neoforged.neoforge.client.event.RenderHandEvent event) {
        if (!hud) event.setCanceled(true);
    }

    private static double[] sample() {
        double t = pathSecs <= 0 ? 0 : Math.min(1, (System.nanoTime() - pathStart) / 1e9 / pathSecs);
        t = t * (path.size() - 1);
        int i = (int) Math.min(Math.floor(t), Math.max(0, path.size() - 2));
        double f = t - i;
        double[] r = new double[6];
        for (int j = 0; j < 6; j++) {
            double p1 = at(i)[j], p2 = at(i + 1)[j], p0 = i == 0 ? 2 * p1 - p2 : at(i - 1)[j];
            double p3 = i + 2 >= path.size() ? 2 * p2 - p1 : at(i + 2)[j];
            r[j] = 0.5 * (2 * p1 + (p2 - p0) * f + (2 * p0 - 5 * p1 + 4 * p2 - p3) * f * f + (3 * p1 - p0 - 3 * p2 + p3) * f * f * f);
        }
        return r;
    }

    private static double[] at(int i) {
        return path.get(Math.max(0, Math.min(path.size() - 1, i)));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void angles(ViewportEvent.ComputeCameraAngles event) {
        if (path == null) return;
        double[] s = sample();
        Vec3 base = Vec3.ZERO;
        Minecraft mc = Minecraft.getInstance();
        if (follow >= 0) {
            Entity e = mc.level.getEntity(follow);
            if (e != null) base = e.getPosition(mc.getDeltaTracker().getGameTimeDeltaPartialTick(false));
        }
        pos = base.add(s[0], s[1], s[2]);
        Vec3 d = base.add(s[3], s[4], s[5]).subtract(pos);
        event.setYaw((float) Math.toDegrees(Math.atan2(-d.x, d.z)));
        event.setPitch((float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z))));
        event.setRoll(0);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void place(CalculateDetachedCameraDistanceEvent event) throws Exception {
        if (path == null) return;
        if (setPosition == null) {
            setPosition = Camera.class.getDeclaredMethod("setPosition", double.class, double.class, double.class);
            setPosition.setAccessible(true);
        }
        setPosition.invoke(event.getCamera(), pos.x, pos.y, pos.z);
        event.setDistance(0);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void fov(ViewportEvent.ComputeFov event) {
        if (path != null) event.setFOV(fov);
    }
}
