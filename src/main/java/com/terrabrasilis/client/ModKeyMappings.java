package com.terrabrasilis.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.network.DashPayload;
import com.terrabrasilis.saci.SaciBinding;
import com.terrabrasilis.saci.SaciCommands;
import java.util.UUID;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForge;

/** Tecla do dash (padrão V). O cliente só pede; o servidor decide. */
public final class ModKeyMappings {
    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(TerraBrasilis.id("main"));
    public static final KeyMapping DASH = new KeyMapping("key.terrabrasilis.dash", InputConstants.Type.KEYBOARD, InputConstants.KEY_V, CATEGORY);
    public static final KeyMapping SACI_COMMANDS = new KeyMapping("key.terrabrasilis.saci_commands", InputConstants.Type.KEYBOARD, InputConstants.KEY_G, CATEGORY);

    private ModKeyMappings() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(ModKeyMappings::onRegisterKeys);
        NeoForge.EVENT_BUS.addListener(ModKeyMappings::onClientTick);
        NeoForge.EVENT_BUS.addListener(AirDoubleJumpInput::onClientTick);
        NeoForge.EVENT_BUS.addListener(SupremeAura::onClientTick);
        modBus.addListener(SupremeAura::onRegisterProviders);
    }

    private static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        event.register(DASH);
        event.register(SACI_COMMANDS);
    }

    /** O bicho na mira até {@link SaciCommands#PRANK_RANGE} blocos (blocos tampam a visão), fora o próprio Saci; -1 se nenhum. */
    private static int pickTarget(Minecraft mc, UUID saciId) {
        Entity camera = mc.getCameraEntity();
        if (camera == null || mc.level == null) return -1;
        double range = SaciCommands.PRANK_RANGE;
        Vec3 eye = camera.getEyePosition(1.0f);
        Vec3 look = camera.getViewVector(1.0f);
        Vec3 end = eye.add(look.scale(range));
        HitResult block = mc.level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, camera));
        if (block.getType() != HitResult.Type.MISS) end = block.getLocation();
        AABB box = camera.getBoundingBox().expandTowards(look.scale(range)).inflate(1.0);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(camera, eye, end, box,
                e -> e instanceof Mob && e.isPickable() && !e.isSpectator() && !e.getUUID().equals(saciId), eye.distanceToSqr(end));
        return hit == null ? -1 : hit.getEntity().getId();
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        while (DASH.consumeClick()) {
            ClientPacketDistributor.sendToServer(DashPayload.INSTANCE);
        }
        Minecraft mc = Minecraft.getInstance();
        while (SACI_COMMANDS.consumeClick()) {
            if (mc.player == null || mc.gui.screen() != null) continue;
            UUID saciId = SaciBinding.wornSaci(mc.player).orElse(null);
            if (saciId == null) continue;
            mc.gui.setScreen(new SaciCommandWheelScreen(pickTarget(mc, saciId)));
        }
    }
}
