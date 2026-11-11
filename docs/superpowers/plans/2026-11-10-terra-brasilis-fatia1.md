# Terra Brasilis — Fatia 1 (Saci + Nióbio) Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Entregar o mod NeoForge `terrabrasilis` com minério/liga de Aço de Nióbio, set completo de equipamento + Facão, e o mob Saci (roubo, fuga, peneira, gorro Curios com dash), com arte final feita via Blockbench MCP.

**Architecture:** Mod NeoForge (ModDevGradle) organizado por funcionalidade (`niobio/`, `saci/`, `client/`, `network/`, `datagen/`, `registry/`). Todo JSON de dados é gerado por datagen. Lógica testável vive em classes pequenas sem estado (`StealLogic`, `SaciTargeting`, `DashLogic`, `MacheteAreaBreaker`) exercitadas por GameTests.

**Tech Stack:** Java 25, Minecraft 26.3, NeoForge 26.3.0.x (≥ 26.3.0.102), ModDevGradle 2.0.148, GeckoLib 5.5.7 (`geckolib-neoforge-26.3`), Curios 17.0.1+26.3, GameTest framework, Blockbench ≥ 5.2 + BlockBenchMCP.

**Spec:** `docs/superpowers/specs/2026-11-10-terra-brasilis-fatia1-design.md`

## Global Constraints

- Mod ID `terrabrasilis`; nome de exibição `Terra Brasilis`; pacote `com.terrabrasilis`; `mod_group_id=com.terrabrasilis`.
- Minecraft `26.3`; NeoForge `26.3.0.102` (ou o 26.3.0.x estável mais recente); Java toolchain **25**.
- Dependências **obrigatórias** em `neoforge.mods.toml`: `geckolib` e `curios` (type `required`).
- IDs de registro em inglês snake_case (ex.: `niobium_steel_ingot`); nomes exibidos em `pt_br` (principal) e `en_us`.
- Todo JSON de dados/asset gerável vem de datagen (`./gradlew runData`); arquivos gerados em `src/generated/resources` são commitados.
- Texturas/modelos provisórios usam **os mesmos caminhos** dos finais (troca de arte não muda código).
- Lógica de jogo (roubo, captura, dash, cooldown) decidida **apenas no servidor**.
- APIs vanilla/NeoForge mudam entre versões: quando o plano nomeia um conceito vanilla (`ToolMaterial`, `ArmorMaterial`, `Item.Properties#sword`, `ValueOutput`, registro de GameTest), use o equivalente exato de 26.3 conferindo o código-fonte descompilado no projeto e https://docs.neoforged.net.
- Licença do mod: `All Rights Reserved` (padrão do MDK) até o usuário decidir outra.
- Commits terminam com `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`.

## Review Focus

1. **Saci morto por algo que não é jogador** (queda, lava, flecha de esqueleto): item roubado e gorro devem dropar mesmo assim → teste `saciDropsOnNonPlayerDeath` (Task 8).
2. **Saci com item roubado sai da área carregada/servidor reinicia**: item deve sobreviver no NBT → teste `saciStolenItemSurvivesSaveLoad` (Task 8).
3. **Jogador cujo único item é o da mão selecionada**: Saci não rouba nada, ri e some → teste `saciLaughsWhenNothingStealable` (Task 8).
4. **Facão com pouca durabilidade quebrando área**: para de quebrar quando a ferramenta quebra, sem crash nem blocos extras de graça → teste `macheteStopsWhenToolBreaks` (Task 6).
5. **Cliente spammando o pacote de dash**: só o primeiro dentro de 100 ticks tem efeito → teste `dashRespectsCooldown` (Task 11).

---

## Estrutura de arquivos

```
build.gradle, settings.gradle, gradle.properties        (Task 1, a partir do MDK 26.3)
src/main/templates/META-INF/neoforge.mods.toml          (Task 1)
src/main/java/com/terrabrasilis/
  TerraBrasilis.java                                    entrypoint (@Mod)
  TerraBrasilisClient.java                              entrypoint cliente (@Mod dist=CLIENT)
  registry/ModBlocks.java, ModItems.java, ModEntities.java, ModSounds.java,
           ModCreativeTabs.java, ModTags.java, ModAttachments.java, ModEntityDataSerializers.java
  niobio/NiobiumMaterials.java                          ToolMaterial + ArmorMaterial
  niobio/MacheteItem.java, MacheteAreaBreaker.java
  niobio/NiobiumArmorItem.java                          (Task 14: GeoItem)
  saci/SaciEntity.java, SaciState.java, StealLogic.java, SaciTargeting.java
  saci/goal/SaciApproachGoal.java, SaciFleeGoal.java
  saci/SieveItem.java, SieveProjectile.java
  saci/SaciHatItem.java, SaciHat.java                   (Curios)
  saci/DashLogic.java
  network/DashPayload.java, ModNetwork.java
  client/SaciRenderer.java, SaciModel.java, SaciHatCurioRenderer.java,
         NiobiumArmorRenderer.java, ModKeyMappings.java, ClientDashHandler.java
  datagen/DataGenerators.java + um provider por tipo (Recipes, BlockLoot, EntityLoot, BlockTags,
          ItemTags, Models, Lang pt_br/en_us, WorldGen, BiomeModifiers, GameTestInstances)
  gametest/ModGameTests.java + um arquivo por área (NiobiumTests, EquipmentTests, MacheteTests,
          SaciTests, SieveTests, HatTests, DashTests)
src/main/resources/assets/terrabrasilis/ textures/, geo/, animations/, sounds.json
src/main/resources/data/terrabrasilis/structure/empty_8x8.nbt    (plataforma de GameTest)
art/*.bbmodel                                            fontes Blockbench (Tasks 12–15)
tools/make_placeholder_textures.py, tools/make_empty_structure.py
```

---

### Task 1: Ambiente + esqueleto do mod + harness de GameTest

**Files:**
- Create: tudo do MDK `NeoForgeMDKs/MDK-26.3-ModDevGradle` (sem `.github/`, sem `ExampleMod*`/`Config.java`, sem `en_us.json` de exemplo)
- Create: `src/main/java/com/terrabrasilis/TerraBrasilis.java`, `TerraBrasilisClient.java`
- Create: `tools/make_empty_structure.py`, `src/main/resources/data/terrabrasilis/structure/empty_8x8.nbt`
- Create: `src/main/java/com/terrabrasilis/gametest/ModGameTests.java`, `SmokeTests.java`
- Modify: `.gitignore` (do MDK + `run/`, `.gradle/`, `build/`)

**Interfaces:**
- Produces: `TerraBrasilis.MOD_ID = "terrabrasilis"`; `TerraBrasilis.id(String path): Identifier` (o tipo de ResourceLocation/Identifier de 26.3); `ModGameTests.register(IEventBus)`; convenção: cada teste é registrado como test function `terrabrasilis:<nome>` com instância usando a estrutura `terrabrasilis:empty_8x8` (8×8×8, piso de pedra na camada y=0, resto ar).
- Produces (comandos): `./gradlew build`, `./gradlew runData`, `./gradlew runGameTestServer`, `./gradlew runClient`.

- [ ] **Step 1: Instalar JDK 25 sem sudo**

Baixar Eclipse Temurin 25 (Linux x64, tar.gz) da API Adoptium para `~/.local/share/jdks/`, e exportar `JAVA_HOME`/`PATH` em `~/.bashrc`.
Run: `java -version`
Expected: `openjdk version "25...`

- [ ] **Step 2: Copiar MDK e configurar propriedades**

Clonar o MDK para o scratchpad, copiar para o repo. Em `gradle.properties`: `mod_id=terrabrasilis`, `mod_name=Terra Brasilis`, `mod_group_id=com.terrabrasilis`, `neo_version=` mais recente 26.3.0.x, `mod_authors=` (perguntar ao usuário se quer nome/apelido; vazio por padrão), `mod_description=Folclore brasileiro e minerais brasileiros no Minecraft.`

- [ ] **Step 3: Adicionar dependências**

`build.gradle`: repositórios `https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/` e `https://maven.theillusivec4.top/`; `implementation "software.bernie.geckolib:geckolib-neoforge-26.3:5.5.7"`, `implementation "top.theillusivec4.curios:curios-neoforge:17.0.1+26.3"` (conferir coordenadas exatas nos READMEs das libs). Run configs `gameTestServer` com `systemProperty 'neoforge.enabledGameTestNamespaces', 'terrabrasilis'`. `neoforge.mods.toml`: `[[dependencies.terrabrasilis]]` para `geckolib` e `curios`, `type="required"`, `side="BOTH"`.

- [ ] **Step 4: Gerar a estrutura de teste**

`tools/make_empty_structure.py`: escreve NBT gzip (formato structure: `DataVersion` de 26.3, `size [8,8,8]`, `palette [{Name:"minecraft:stone"}]`, `blocks` = 64 entradas no y=0, `entities []`). Python stdlib apenas (`gzip`, `struct`).
Run: `python3 tools/make_empty_structure.py src/main/resources/data/terrabrasilis/structure/empty_8x8.nbt`
Expected: arquivo criado, `gzip -t` sem erro.

- [ ] **Step 5: Escrever o smoke test**

`SmokeTests.modIsLoaded(GameTestHelper)`: `assertTrue(ModList.get().isLoaded("terrabrasilis") && isLoaded("geckolib") && isLoaded("curios"))`, depois `succeed()`.

- [ ] **Step 6: Rodar GameTests**

Run: `./gradlew runData && ./gradlew runGameTestServer`
Expected: `All 1 required tests passed` (ou equivalente de 26.3) e saída com código 0.

- [ ] **Step 7: Verificar cliente**

Run: `./gradlew runClient` → menu Mods lista Terra Brasilis, GeckoLib, Curios. Fechar.

- [ ] **Step 8: Commit**

```bash
git add -A && git commit -m "build: esqueleto NeoForge 26.3 com GeckoLib, Curios e GameTest"
```

---

### Task 2: Blocos e itens básicos do Nióbio

**Files:**
- Create: `registry/ModBlocks.java`, `registry/ModItems.java`, `registry/ModCreativeTabs.java`, `registry/ModTags.java`
- Create: `datagen/DataGenerators.java`, `ModBlockStateAndModelProvider.java`, `ModBlockLootProvider.java`, `ModBlockTagsProvider.java`, `ModItemTagsProvider.java`, `ModLangProviders.java` (pt_br + en_us)
- Create: `tools/make_placeholder_textures.py` → PNGs 16×16 em `assets/terrabrasilis/textures/{block,item}/`
- Test: `gametest/NiobiumTests.java`

**Interfaces:**
- Produces: `ModBlocks.NIOBIUM_ORE, DEEPSLATE_NIOBIUM_ORE, RAW_NIOBIUM_BLOCK, NIOBIUM_BLOCK, NIOBIUM_STEEL_BLOCK` (DeferredBlock); `ModItems.RAW_NIOBIUM, NIOBIUM_INGOT, NIOBIUM_STEEL_INGOT` (DeferredItem); aba criativa `terrabrasilis:main` com todos os itens do mod (tasks seguintes adicionam a ela); `ModTags.Items.NIOBIUM_STEEL_REPAIR` (`terrabrasilis:niobium_steel_repair`, contém o lingote de aço).
- Produces (script): `python3 tools/make_placeholder_textures.py <nome> <cor_hex> <padrão>` com padrões `ore|ingot|raw|block|tool|armor_icon|armor_layer|item`.

Valores do spec: minérios exigem ferro (`minecraft:needs_iron_tool`, `minecraft:mineable/pickaxe`), dropam 1 `raw_niobium` com Fortuna (silk touch dropa o bloco); `niobium_steel_block` em `minecraft:beacon_base_blocks`; tags comuns `c:ores/niobium`, `c:raw_materials/niobium`, `c:ingots/niobium`, `c:ingots/niobium_steel`, `c:storage_blocks/*`. Dureza: minério 3.0/3.0, deepslate 4.5/3.0, blocos metálicos 5.0/6.0.

- [ ] **Step 1: Escrever os testes (falham)**

```java
oreNeedsIronPickaxe: coloca niobium_ore; helper.getLevel().destroyBlock com mock player segurando stone_pickaxe → nenhuma ItemEntity raw_niobium;
                     com iron_pickaxe → exatamente 1 ItemEntity raw_niobium.
deepslateOreDropsRaw: idem para deepslate_niobium_ore com iron_pickaxe → raw_niobium.
steelBlockIsBeaconBase: assertTrue(NIOBIUM_STEEL_BLOCK.get().defaultBlockState().is(BlockTags.BEACON_BASE_BLOCKS)).
```

- [ ] **Step 2: Rodar e ver falhar** — `./gradlew runGameTestServer` → falha de compilação/registro ausente.
- [ ] **Step 3: Registrar blocos, itens, aba criativa e tags; criar providers de datagen e texturas provisórias** (paleta: cinza-chumbo `#5a5f66`, detalhe anodizado `#4b6bd6`/`#8a4fd1`).
- [ ] **Step 4: `./gradlew runData && ./gradlew runGameTestServer`** → todos passam.
- [ ] **Step 5: Commit** `feat: blocos e itens básicos do nióbio`

---

### Task 3: Receitas de processamento

**Files:**
- Create: `datagen/ModRecipeProvider.java`
- Test: `gametest/NiobiumTests.java` (adicionar)

**Interfaces:**
- Consumes: itens/blocos da Task 2.
- Produces: `ModRecipeProvider` com método auxiliar reutilizável `storage(output, block, item)` e `blastOnly(input, output, xp, ticks)` usados por fatias futuras.

Valores: alto-forno `raw_niobium` e os dois minérios → `niobium_ingot` (0.7 xp, 100 ticks); **nenhuma** receita de fornalha comum; shapeless `niobium_ingot` + 3 `iron_ingot` → 4 `niobium_steel_ingot`; 9↔1 para os 3 blocos.

- [ ] **Step 1: Testes (falham)**

```java
alloyRecipeGivesFour: RecipeManager lookup CRAFTING com grade {niobium_ingot, iron, iron, iron} → resultado niobium_steel_ingot x4.
blastFurnaceSmeltsRaw: lookup BLASTING com raw_niobium → niobium_ingot.
furnaceDoesNotSmeltRaw: lookup SMELTING com raw_niobium → Optional.empty().
```

- [ ] **Step 2: Rodar e ver falhar.**
- [ ] **Step 3: Implementar `ModRecipeProvider`.**
- [ ] **Step 4: `runData` + `runGameTestServer`** → passam.
- [ ] **Step 5: Commit** `feat: receitas de processamento e liga de aço de nióbio`

---

### Task 4: Geração do minério

**Files:**
- Create: `datagen/ModWorldGenProvider.java` (configured features, placed features, biome modifiers via `DatapackBuiltinEntriesProvider`)
- Test: `gametest/NiobiumTests.java` (adicionar)

**Interfaces:**
- Produces: placed features `terrabrasilis:niobium_ore` e `terrabrasilis:niobium_ore_savanna`; biome modifiers `terrabrasilis:add_niobium_ore` (`#minecraft:is_overworld`) e `terrabrasilis:add_niobium_ore_savanna` (`#minecraft:is_savanna`), ambos step `UNDERGROUND_ORES`.

Valores iniciais (ajustados na Task 16): global — veio tamanho 7, 6 por chunk, triangular Y −48..32; savana — veio tamanho 7, 6 por chunk, uniforme Y −16..64. Alvos de substituição: `stone_ore_replaceables` → `niobium_ore`, `deepslate_ore_replaceables` → `deepslate_niobium_ore`. (Ferro de referência: 10 veios/chunk tamanho 9 na faixa triangular −24..56; o nosso global fica abaixo.)

- [ ] **Step 1: Teste (falha)** — `worldgenRegistered`: registryAccess contém as 2 placed features e os 2 biome modifiers pelos IDs acima.
- [ ] **Step 2: Rodar e ver falhar.**
- [ ] **Step 3: Implementar provider.**
- [ ] **Step 4: `runData` + `runGameTestServer`** → passa.
- [ ] **Step 5: Verificação manual** — `runClient`, mundo novo criativo, `/locate biome minecraft:savanna`, cavar/usar espectador abaixo de Y 0 em savana e fora dela: minério visível nos dois, mais denso na savana. Screenshot.
- [ ] **Step 6: Commit** `feat: geração de minério de nióbio com bônus na savana`

---

### Task 5: Equipamento de Aço de Nióbio (9 itens vanilla-like)

**Files:**
- Create: `niobio/NiobiumMaterials.java`
- Modify: `registry/ModItems.java`, `registry/ModTags.java`, providers de modelos/lang/tags/receitas
- Create: equipment asset `terrabrasilis:niobium_steel` (datagen) + texturas provisórias de camada de armadura
- Test: `gametest/EquipmentTests.java`

**Interfaces:**
- Produces: `NiobiumMaterials.TOOL` (ToolMaterial: incorrect blocks `#minecraft:incorrect_for_iron_tool`, durabilidade 750, velocidade 7.0, bônus de dano 2.5, encantabilidade 16, reparo `#terrabrasilis:niobium_steel_repair`); `NiobiumMaterials.ARMOR` (ArmorMaterial: multiplicador 24, defesa BOOTS 2 / LEGGINGS 6 / CHESTPLATE 7 / HELMET 2 / BODY 7, encantabilidade 12, som de equipar de ferro, toughness 1.0, knockback 0.0, reparo idem, asset `terrabrasilis:niobium_steel`).
- Produces: `ModItems.NIOBIUM_STEEL_{SWORD,AXE,PICKAXE,SHOVEL,HOE,HELMET,CHESTPLATE,LEGGINGS,BOOTS}`; tag `ModTags.Items.UPGRADEABLE_NIOBIUM_STEEL` = `terrabrasilis:upgradeable/niobium_steel` (os 10 itens, inclusive o Facão da Task 6); itens nas tags vanilla de ferramentas/armaduras/encantáveis correspondentes.

Modificadores por tipo = os de ferro/diamante vanilla (espada 3.0/−2.4, machado 6.0/−3.1 como o ferro, picareta 1.0/−2.8, pá 1.5/−3.0, enxada −2.5/−1.0 aproximando o ferro). Receitas no formato vanilla com `niobium_steel_ingot`.

- [ ] **Step 1: Testes (falham)**

```java
swordDamageIs6_5:      ATTACK_DAMAGE total da espada (1.0 base + modificadores) == 6.5 (tolerância 1e-6).
toolDurabilityIs750:   new ItemStack(PICKAXE).getMaxDamage() == 750.
pickaxeCannotMineObsidian: !PICKAXE stack.isCorrectToolForDrops(obsidian); isCorrectToolForDrops(diamond_ore) == true.
armorTotals17:         soma de ARMOR dos 4 itens == 17; cada peça == 2/7/6/2; ARMOR_TOUGHNESS por peça == 1.0.
armorDurability:       HELMET maxDamage == 11*24, CHESTPLATE == 16*24, LEGGINGS == 15*24, BOOTS == 13*24.
allTaggedUpgradeable:  os 9 itens estão em UPGRADEABLE_NIOBIUM_STEEL.
repairsWithSteelIngot: stack.isValidRepairItem(niobium_steel_ingot) para espada e capacete.
```

- [ ] **Step 2: Rodar e ver falhar.**
- [ ] **Step 3: Implementar materiais, itens, tags, receitas, modelos (`handheld`), lang, equipment asset e texturas provisórias.**
- [ ] **Step 4: `runData` + `runGameTestServer`** → passam.
- [ ] **Step 5: Verificação manual** — `runClient`: crafting de cada peça na bancada, armadura visível vestida (textura provisória).
- [ ] **Step 6: Commit** `feat: equipamento de aço de nióbio`

---

### Task 6: Facão de Aço de Nióbio

**Files:**
- Create: `niobio/MacheteItem.java`, `niobio/MacheteAreaBreaker.java`
- Modify: `ModItems`, `ModTags` (`terrabrasilis:machete_cuttable` bloco), providers
- Test: `gametest/MacheteTests.java`

**Interfaces:**
- Produces: `ModItems.NIOBIUM_STEEL_MACHETE`; `ModTags.Blocks.MACHETE_CUTTABLE` contendo `#minecraft:leaves`, `#minecraft:replaceable_by_trees`, `minecraft:vine`, `minecraft:cobweb`, `minecraft:short_grass`, `minecraft:tall_grass`, `minecraft:fern`, `minecraft:large_fern`, `minecraft:cave_vines`, `minecraft:cave_vines_plant`, `minecraft:weeping_vines`, `minecraft:twisting_vines`, `minecraft:glow_lichen`.
- Produces: `MacheteAreaBreaker.breakAround(ServerLevel level, BlockPos origin, ServerPlayer player, ItemStack machete): int` — retorna quantos blocos extras quebrou.

Valores: dano total 5.5 (bônus de tier 2.5 + modificador 2.0 + 1 base), velocidade de ataque 2.0 (modificador −2.0); velocidade de destruição muito alta (instantânea) em `MACHETE_CUTTABLE`; correto para drops de teia (como espada); área = cubo 3×3×3 ao redor da origem, só blocos da tag, 1 de durabilidade por bloco extra, desativado se `player.isShiftKeyDown()`; encantável com encantamentos de espada (tag `minecraft:enchantable/sword`, `enchantable/weapon`, `enchantable/durability`, `enchantable/sharp_weapon`). Receita: diagonal `niobium_steel_ingot` (topo-direita), `niobium_steel_ingot` (centro), `stick` (baixo-esquerda). Gatilho: `BlockEvent.BreakEvent` (servidor) ou `mineBlock` do item; não recursivo (os blocos extras não disparam nova área).

- [ ] **Step 1: Testes (falham)**

```java
macheteStats:               ATTACK_DAMAGE total 5.5; ATTACK_SPEED total 2.0 (4.0 base − 2.0).
macheteBreaksLeavesArea:    3×3×3 de oak_leaves; mock player quebra o centro → 27 folhas viram ar; dano no item == 1 + 26.
macheteIgnoresNonTagBlocks: centro folha, vizinhos stone → stone intacta; retorno de breakAround == 0.
macheteShiftBreaksOne:      player agachado → só o centro quebra.
macheteStopsWhenToolBreaks: machete com durabilidade restante 3 → no máximo 3 blocos quebrados no total, item quebra, nenhuma exceção.
```

- [ ] **Step 2: Rodar e ver falhar.**
- [ ] **Step 3: Implementar.**
- [ ] **Step 4: `runData` + `runGameTestServer`** → passam.
- [ ] **Step 5: Commit** `feat: facão de aço de nióbio com corte em área`

---

### Task 7: Entidade Saci (registro, atributos, spawn, render provisório)

**Files:**
- Create: `saci/SaciEntity.java`, `saci/SaciState.java`, `registry/ModEntities.java`, `registry/ModSounds.java`, `registry/ModEntityDataSerializers.java`
- Create: `client/SaciRenderer.java`, `client/SaciModel.java` (GeckoLib `DefaultedEntityGeoModel`)
- Create: `assets/terrabrasilis/geo/entity/saci.geo.json`, `animations/entity/saci.animation.json` (provisórios: caixas simples, animações `idle`, `hop`, `steal`, `laugh`, `vanish` com 1 keyframe cada), textura provisória, `sounds.json`
- Modify: datagen (lang, spawn egg, biome modifier de spawn `terrabrasilis:spawn_saci`, spawn placement)
- Test: `gametest/SaciTests.java`

**Interfaces:**
- Produces: `ModEntities.SACI: DeferredHolder<EntityType<?>, EntityType<SaciEntity>>` (categoria CREATURE, hitbox 0.6×1.4); `SaciEntity extends PathfinderMob implements GeoEntity`; `enum SaciState { APPROACH, STEAL, FLEE, VANISH }`; `SaciEntity#getState(): SaciState`, `setState(SaciState)` sincronizado via `EntityDataAccessor`; constantes de animação `SaciEntity.ANIM_IDLE/HOP/STEAL/LAUGH/VANISH: RawAnimation`.
- Produces: `ModSounds.SACI_WHISTLE`, `SACI_LAUGH`, `SACI_VANISH` (sounds.json apontando para sons vanilla: `minecraft:entity/parrot/idle*` com pitch 1.6 para assobio, `minecraft:entity/witch/celebrate*` pitch 1.5 para risada, `minecraft:entity/breeze/whirl*` para vanish — conferir nomes de arquivo em 26.3).
- Produces: `ModItems.SACI_SPAWN_EGG`.

Valores: `MAX_HEALTH 16`, `MOVEMENT_SPEED 0.4`, `FOLLOW_RANGE 24`, sem `ATTACK_DAMAGE`; não abre portas; spawn em `#minecraft:is_savanna`, `minecraft:plains`, `minecraft:sunflower_plains`, `#minecraft:is_forest`, peso 2, grupo 1–1, regra de spawn em superfície (`ON_GROUND`, `MOTION_BLOCKING_NO_LEAVES`), sem restrição de luz; ao entrar no mundo (spawn natural) toca `SACI_WHISTLE` e emite partículas de redemoinho (folhas + `minecraft:poof`) por 20 ticks.

- [ ] **Step 1: Testes (falham)**

```java
saciAttributes: spawnEntity SACI → getMaxHealth() == 16; getAttribute(ATTACK_DAMAGE) == null.
saciDefaultState: estado inicial == APPROACH.
saciSpawnModifierRegistered: biome modifier terrabrasilis:spawn_saci presente.
```

- [ ] **Step 2: Rodar e ver falhar.**
- [ ] **Step 3: Implementar entidade, renderer GeckoLib, assets provisórios, sons, ovo, spawn.**
- [ ] **Step 4: `runData` + `runGameTestServer`** → passam.
- [ ] **Step 5: Verificação manual** — `runClient`, ovo gera Saci visível e animado (`idle`/`hop`). Screenshot.
- [ ] **Step 6: Commit** `feat: entidade saci com render geckolib provisório`

---

### Task 8: Comportamento do Saci (aproximar, roubar, fugir, sumir, drops)

**Files:**
- Create: `saci/StealLogic.java`, `saci/SaciTargeting.java`, `saci/goal/SaciApproachGoal.java`, `saci/goal/SaciFleeGoal.java`
- Modify: `saci/SaciEntity.java` (goals, tick de estado, save/load, drops, `hurt`)
- Create: `datagen` entity loot table `terrabrasilis:entities/saci` (vazia de itens fixos — drops são código; ver abaixo)
- Test: `gametest/SaciTests.java` (adicionar)

**Interfaces:**
- Consumes: `SaciEntity`, `SaciState`, `ModSounds` (Task 7); `SaciHat.isWearing` (Task 10 — até lá `SaciTargeting` usa um `Predicate<Player>` para o gorro com default `p -> false`, trocado na Task 10).
- Produces: `StealLogic.pickSlot(Inventory inv, RandomSource rng): OptionalInt` — slots elegíveis: índices 0..35 do inventário principal, não vazios, exceto `inv.getSelectedSlot()`; armadura, mão secundária e Curios nunca. `StealLogic.steal(Player p, RandomSource rng): ItemStack` — remove e retorna o stack inteiro (ou `ItemStack.EMPTY`).
- Produces: `SaciTargeting.isValidTarget(Player p): boolean` (false para criativo, espectador, morto, ou usando o gorro).
- Produces: `SaciEntity#getStolenItem(): ItemStack`, `SaciEntity#releaseLoot()` (dropa item roubado + 1 `ModItems.SACI_HAT`, usado por morte e captura), `SaciEntity#startVanish()`. Constantes: `FLEE_TICKS = 200`, `VANISH_TICKS = 20`, `STEAL_REACH = 1.5`.

Regras (spec §5.2): APPROACH persegue alvo válido mais próximo ≤ 24 blocos; encostou (≤ `STEAL_REACH`) → STEAL: `StealLogic.steal`; se EMPTY → toca `SACI_LAUGH`, anima `laugh`, vai a VANISH sem item; senão guarda item, toca `steal` e vai a FLEE. Dano recebido em APPROACH → FLEE. FLEE: foge do jogador (`AvoidEntityGoal`-like, velocidade 1.4×) por `FLEE_TICKS`, depois VANISH. VANISH: anima `vanish` por `VANISH_TICKS`, toca `SACI_VANISH`, `discard()` (item perdido). Morte por qualquer causa (`die` / `dropCustomDeathLoot`) → `releaseLoot()`. Estado e item roubado salvos no NBT (`State`, `StolenItem`). `ModItems.SACI_HAT` é registrado nesta task como `Item` simples (stack 1, lang + textura provisória); a Task 10 troca a classe para `SaciHatItem`.

- [ ] **Step 1: Testes (falham)**

```java
stealNeverTakesSelected: inventário só com item no slot selecionado → pickSlot vazio.
stealNeverTakesArmorOrOffhand: armadura + offhand preenchidos, inventário principal vazio → pickSlot vazio.
stealTakesWholeStack: 64 cobblestone no slot 9 (selecionado = 0 vazio) → steal retorna 64 cobblestone; slot 9 vazio.
saciIgnoresCreative: isValidTarget(criativo) == false; sobrevivência == true.
saciStealsAndFlees: mock player com 16 dirt no slot 5 ao lado do Saci → em até 40 ticks: state == FLEE, getStolenItem == 16 dirt, player sem dirt.
saciLaughsWhenNothingStealable: player com item só no slot selecionado → state vai a VANISH, stolen vazio.
saciVanishesWithItem: forçar FLEE com item, avançar FLEE_TICKS+VANISH_TICKS+5 → entidade removida, nenhuma ItemEntity no mundo.
saciDropsOnPlayerKill: Saci com 16 dirt, kill() por dano de jogador → ItemEntity 16 dirt + 1 saci_hat.
saciDropsOnNonPlayerDeath: mesmo com dano genérico (fall/lava source) → mesmos drops.
saciStolenItemSurvivesSaveLoad: salvar Saci com 16 dirt em NBT, criar novo SaciEntity e carregar → getStolenItem == 16 dirt, state == FLEE.
saciFleesWhenHurtBeforeSteal: dano em APPROACH → state == FLEE, sem item.
```

- [ ] **Step 2: Rodar e ver falhar.**
- [ ] **Step 3: Implementar lógica, goals, máquina de estados, persistência e drops.**
- [ ] **Step 4: `runGameTestServer`** → passam.
- [ ] **Step 5: Verificação manual** — sobrevivência, ovo, Saci rouba, foge, some; repetir matando-o. Gravar observações.
- [ ] **Step 6: Commit** `feat: comportamento do saci (roubo, fuga, sumiço, drops)`

---

### Task 9: Peneira

**Files:**
- Create: `saci/SieveItem.java`, `saci/SieveProjectile.java`
- Modify: `ModItems`, `ModEntities` (`terrabrasilis:sieve` projétil), renderer de projétil (`ThrownItemRenderer`), datagen (receita, modelo, lang)
- Test: `gametest/SieveTests.java`

**Interfaces:**
- Consumes: `SaciEntity#releaseLoot()`, `#startVanish()` (Task 8).
- Produces: `ModItems.SIEVE` (stack 16); `SieveProjectile extends ThrowableItemProjectile`; `SaciEntity#capture()` = `releaseLoot()` + `startVanish()` + marca como capturado (não dropa de novo ao sumir).

Regras: uso = arremesso (como bola de neve, som de arremesso vanilla), consome 1 (exceto criativo). Acertou Saci → `capture()`, projétil some. Acertou outra coisa/bloco → dropa 1 `SIEVE` no local. Receita: `S T S / T T T / S T S` (S = stick, T = string).

- [ ] **Step 1: Testes (falham)**

```java
sieveCapturesSaci: Saci com 16 dirt; spawnar SieveProjectile vindo em direção a ele → drops 16 dirt + 1 saci_hat; Saci removido em ≤ VANISH_TICKS+5; nenhum drop duplicado.
sieveMissDropsItself: projétil contra bloco de pedra → 1 ItemEntity sieve.
sieveRecipe: lookup CRAFTING do padrão → sieve.
```

- [ ] **Step 2: Rodar e ver falhar.**
- [ ] **Step 3: Implementar.**
- [ ] **Step 4: `runData` + `runGameTestServer`** → passam.
- [ ] **Step 5: Commit** `feat: peneira captura o saci`

---

### Task 10: Gorro do Saci (Curios) + proteção

**Files:**
- Create: `saci/SaciHatItem.java`, `saci/SaciHat.java`
- Modify: `ModItems.SACI_HAT` → `SaciHatItem` (stack 1), `SaciTargeting` (usar `SaciHat::isWearing`), datagen (tag de item `curios:head`, lang)
- Create: `data/terrabrasilis/curios/entities/terrabrasilis.json` (atribui slot `head` a `minecraft:player`) se Curios 17 exigir
- Test: `gametest/HatTests.java`

**Interfaces:**
- Produces: `SaciHat.isWearing(LivingEntity e): boolean` via `CuriosApi` (procura `SACI_HAT` em qualquer slot curio); `SaciHatItem implements ICurioItem` (sem atributos de armadura).

- [ ] **Step 1: Testes (falham)**

```java
hatInHeadSlot: SACI_HAT está na tag curios:head.
wearerIsNotTarget: mock player com o gorro equipado via CuriosApi → SaciTargeting.isValidTarget == false; sem gorro == true.
saciIgnoresWearer: Saci ao lado de player com gorro e itens elegíveis por 60 ticks → inventário intacto, state != FLEE.
```

- [ ] **Step 2: Rodar e ver falhar.**
- [ ] **Step 3: Implementar.**
- [ ] **Step 4: `runData` + `runGameTestServer`** → passam.
- [ ] **Step 5: Commit** `feat: gorro do saci como acessório curios`

---

### Task 11: Dash do redemoinho

**Files:**
- Create: `saci/DashLogic.java`, `network/DashPayload.java`, `network/ModNetwork.java`, `registry/ModAttachments.java`
- Create: `client/ModKeyMappings.java`, `client/ClientDashHandler.java`
- Modify: lang (nome da tecla e categoria `key.categories.terrabrasilis`)
- Test: `gametest/DashTests.java`

**Interfaces:**
- Consumes: `SaciHat.isWearing` (Task 10).
- Produces: `DashLogic.tryDash(ServerPlayer p): boolean`; `DashLogic.COOLDOWN_TICKS = 100`; `DashLogic.DASH_SPEED` (velocidade horizontal inicial calibrada para ~5 blocos de deslocamento no chão plano; começar em 2.2 e ajustar na verificação manual); `ModAttachments.DASH_READY_AT: long` (game time, persistente no jogador); `DashPayload` (record vazio, cliente→servidor, handler chama `tryDash` no thread principal).

Regras: falha (retorna false, nada muda) se sem gorro, se `gameTime < DASH_READY_AT`, se espectador, ou se a caixa de colisão do jogador já intersecta bloco sólido. Sucesso: velocidade = direção horizontal do olhar × `DASH_SPEED`, Y mantido, `hurtMarked = true`, partículas de redemoinho no servidor, `DASH_READY_AT = gameTime + COOLDOWN_TICKS`. Tecla padrão `V` (`GLFW_KEY_V`).

- [ ] **Step 1: Testes (falham)**

```java
dashRequiresHat: player sem gorro → tryDash false, velocidade inalterada.
dashAppliesImpulse: com gorro, olhando +X → true; deltaMovement.x ≈ DASH_SPEED (tol 1e-3); z ≈ 0.
dashRespectsCooldown: dois tryDash seguidos → true, false; após 100 ticks → true.
dashBlockedInsideBlock: player dentro de stone → false.
```

- [ ] **Step 2: Rodar e ver falhar.**
- [ ] **Step 3: Implementar lógica, attachment, payload, keybind.**
- [ ] **Step 4: `runGameTestServer`** → passam.
- [ ] **Step 5: Verificação manual** — `runClient`: gorro no slot Curios, `V` lança ~5 blocos; spam de `V` não acumula. Ajustar `DASH_SPEED` se preciso e reexecutar testes.
- [ ] **Step 6: Commit** `feat: dash do redemoinho com o gorro do saci`

---

### Task 12: Setup Blockbench MCP + arte dos blocos e itens básicos

**Pré-requisito (usuário):** instalar Blockbench ≥ 5.2; baixar `blockbench_mcp.js` e `mcp-server.js` da release mais recente de RenasDemirbas/BlockBenchMCP (ler o código antes de instalar); carregar o plugin em File → Plugins; `claude mcp add --scope user blockbench -- node /caminho/mcp-server.js`; reiniciar a sessão do Claude Code; confirmar status conectado.

**Files:**
- Create: `art/textures_niobium.bbmodel` (ou um projeto por grupo), substituir PNGs em `textures/block/` e `textures/item/` com os mesmos nomes.

Direção de arte: base cinza-chumbo metálico; nióbio bruto com cristais escuros; lingote de nióbio cinza claro; aço de nióbio cinza-azulado com reflexo anodizado azul→roxo; minério com pontos azul-roxos iridescentes; paleta máxima ~8 tons por textura, estilo vanilla.

- [ ] **Step 1:** Confirmar conexão MCP (status).
- [ ] **Step 2:** Pintar e exportar 5 texturas de bloco + 3 de item. Revisar via screenshots do MCP.
- [ ] **Step 3:** `runClient`, conferir blocos colocados e itens no inventário. Screenshot para o usuário aprovar.
- [ ] **Step 4: Commit** `art: texturas do nióbio`

---

### Task 13: Arte das ferramentas, armas e itens do Saci

**Files:** `art/tools_niobium.bbmodel`; PNGs em `textures/item/` para 5 ferramentas, espada, Facão, peneira, gorro (ícone), ovo usa cores definidas no datagen.

Direção: silhuetas que **não** copiam o vanilla — picareta com cabeça em gancho assimétrica, machado de lâmina dupla, pá com ponta triangular, enxada com lâmina larga em L, espada com guarda angular e veio anodizado na lâmina, Facão curvo e largo com cabo enrolado. Modelo de mão continua `handheld` (pixel art com espessura).

- [ ] **Step 1:** Pintar e exportar os ícones; revisar screenshots.
- [ ] **Step 2:** `runClient`, conferir em mão (1ª e 3ª pessoa) e inventário; aprovação do usuário.
- [ ] **Step 3: Commit** `art: silhuetas próprias das ferramentas e armas`

---

### Task 14: Armadura 3D (GeckoLib)

**Files:**
- Create: `art/niobium_steel_armor.bbmodel`, `assets/terrabrasilis/geo/item/niobium_steel_armor.geo.json`, `textures/armor/niobium_steel_armor.png`
- Create: `niobio/NiobiumArmorItem.java` (implementa `GeoItem`), `client/NiobiumArmorRenderer.java` (`GeoArmorRenderer`)
- Modify: `ModItems` (as 4 peças passam a `NiobiumArmorItem`), registro de client extensions/renderer conforme GeckoLib 5.5 para 26.3

Direção: ombreiras em placas sobrepostas, elmo com viseira em fenda e crista baixa, peitoral com placa central anodizada, joelheiras e botas com biqueira. Bones seguindo o template de armadura GeckoLib (`armorHead`, `armorBody`, `armorRightArm`, `armorLeftArm`, `armorRightLeg`, `armorLeftLeg`, `armorRightBoot`, `armorLeftBoot`).

- [ ] **Step 1:** Modelar e texturizar no Blockbench via MCP (formato GeckoLib armor), exportar geo + textura.
- [ ] **Step 2:** Trocar itens para `NiobiumArmorItem` e registrar renderer.
- [ ] **Step 3:** `runGameTestServer` → todos os testes de equipamento continuam passando (valores inalterados).
- [ ] **Step 4:** `runClient`: vestir peças avulsas e set completo, 3ª pessoa (F5), andar/agachar; aprovação do usuário.
- [ ] **Step 5: Commit** `art: armadura 3d de aço de nióbio`

---

### Task 15: Saci e gorro finais

**Files:**
- Replace: `geo/entity/saci.geo.json`, `animations/entity/saci.animation.json`, `textures/entity/saci.png`; Create: `art/saci.bbmodel`
- Create: `art/saci_hat.bbmodel`, `geo/item/saci_hat.geo.json`, `textures/curio/saci_hat.png`, `client/SaciHatCurioRenderer.java` (registrado via `CuriosRendererRegistry`, desenha sobre a cabeça, acima do capacete)
- Modify: `SaciEntity` — partícula de fumaça do cachimbo (`minecraft:smoke` a cada ~10 ticks na posição do bone `pipe`, cliente)

Direção: menino negro de uma perna só, bermuda, gorro vermelho pontudo, cachimbo de barro. Animações: `idle` (equilíbrio oscilando), `hop` (pulo numa perna, loop), `steal` (bote rápido, 0.4s), `laugh` (corpo balançando, 1s), `vanish` (rodopio acelerando + encolhendo, 1s = `VANISH_TICKS`). O modelo mantém os nomes de animação da Task 7.

- [ ] **Step 1:** Modelar, rigar, texturizar e animar o Saci via MCP; revisar multi-view.
- [ ] **Step 2:** Modelar o gorro; implementar e registrar o renderer Curios.
- [ ] **Step 3:** `runGameTestServer` → todos passam.
- [ ] **Step 4:** `runClient`: Saci em todos os estados, fumaça do cachimbo, gorro sobre o capacete de nióbio; aprovação do usuário.
- [ ] **Step 5: Commit** `art: saci e gorro finais`

---

### Task 16: Ajuste fino e verificação final

**Files:** `datagen/ModWorldGenProvider.java`, spawn do Saci (peso), `DashLogic.DASH_SPEED` — só valores.

- [ ] **Step 1:** Mundo novo de sobrevivência: medir em 5 chunks fora da savana e 5 na savana (espectador abaixo de Y 0) quantos minérios aparecem; meta: achável numa sessão curta de mineração, claramente mais fácil na savana, abaixo do ferro fora dela. Ajustar contagens e regenerar (`runData`).
- [ ] **Step 2:** Peso de spawn do Saci: meta de cerca de 1 encontro a cada ~10 min explorando os biomas válidos. Ajustar.
- [ ] **Step 3:** Percorrer o critério de pronto do spec §9 de ponta a ponta em sobrevivência; registrar cada item como ok/falhou.
- [ ] **Step 4:** `./gradlew build && ./gradlew runGameTestServer` → build ok, todos passam; log do cliente sem erros/warnings do `terrabrasilis`.
- [ ] **Step 5: Commit** `chore: balanceamento da fatia 1`
