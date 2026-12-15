package com.terrabrasilis.datagen;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

/** Traduções. pt_br é o idioma principal; en_us mantém as mesmas chaves. */
public final class ModLangProviders {
    private ModLangProviders() {}

    public static final class PtBr extends LanguageProvider {
        public PtBr(PackOutput output) {
            super(output, TerraBrasilis.MOD_ID, "pt_br");
        }

        @Override
        protected void addTranslations() {
            add("itemGroup.terrabrasilis.main", "Terra Brasilis");
            // Almanaque (GuideME) e descrições dos itens (chaves lidas pelo mod Item Descriptions)
            add("item.terrabrasilis.guide", "Almanaque de Terra Brasilis");
            add("item.terrabrasilis.guide.tooltip", "Tudo sobre o mod, criatura por criatura");
            add("lore.terrabrasilis.raw_niobium", "Sai do minério de nióbio. Só derrete no alto-forno.");
            add("lore.terrabrasilis.niobium_ingot", "Junte com 3 lingotes de ferro para fazer 4 lingotes de Aço de Nióbio.");
            add("lore.terrabrasilis.niobium_steel_ingot", "Liga entre o ferro e o diamante. O único metal que aceita a infusão de um elemento.");
            add("lore.terrabrasilis.topaz", "Gema do Fogo, das montanhas. Com o Olho do Boitatá, infunde o Aço de Nióbio na mesa de ferraria.");
            add("lore.terrabrasilis.tourmaline", "Gema da Água, do leito dos rios e do garimpo. Com o Pente da Iara, infunde o Aço de Nióbio.");
            add("lore.terrabrasilis.alexandrite", "Gema da Mata, das cavernas verdejantes. Verde de dia, vermelha à noite. Com a Semente do Curupira, infunde o Aço de Nióbio.");
            add("lore.terrabrasilis.boitata_eye", "Molde da infusão do Fogo. Cai do Boitatá e pode ser copiado com topázios.");
            add("lore.terrabrasilis.iara_comb", "Molde da infusão da Água. Cai da Iara e pode ser copiado com turmalinas.");
            add("lore.terrabrasilis.heart_of_the_four", "O catalisador da Armadura Suprema: os quatro moldes e as quatro gemas num só. Um para cada peça, na Forja dos Quatro. Usado no Caldeirão da Cuca, acorda a dona.");
            add("lore.terrabrasilis.supreme_helmet", "Forjada dos quatro sets elementais na Forja dos Quatro. Não quebra. Com as quatro peças: voo, os poderes máximos dos quatro elementos e golpes que queimam, retardam e enraízam.");
            add("lore.terrabrasilis.supreme_chestplate", "Forjada dos quatro sets elementais na Forja dos Quatro. Não quebra. Com as quatro peças: voo, os poderes máximos dos quatro elementos e golpes que queimam, retardam e enraízam.");
            add("lore.terrabrasilis.supreme_leggings", "Forjada dos quatro sets elementais na Forja dos Quatro. Não quebra. Com as quatro peças: voo, os poderes máximos dos quatro elementos e golpes que queimam, retardam e enraízam.");
            add("lore.terrabrasilis.supreme_boots", "Forjada dos quatro sets elementais na Forja dos Quatro. Não quebra. Com as quatro peças: voo, os poderes máximos dos quatro elementos e golpes que queimam, retardam e enraízam.");
            add("lore.terrabrasilis.matinta_feather", "Molde da infusão do Ar. Dada pela Matinta Pereira; com uma opala, infunde o Aço de Nióbio com o Ar.");
            add("lore.terrabrasilis.curupira_seed", "Molde da infusão da Mata. O Curupira dá em troca de uma oferenda e pode ser copiada com alexandritas.");
            add("lore.terrabrasilis.rope_tobacco", "Folhas torcidas sobre uma linha: a oferenda que a Matinta Pereira cobra. Entregue à velha quando ela vier buscar.");
            add("lore.terrabrasilis.offering_basket", "Entregue ao Curupira para ganhar uma semente em paz. Também é comida, mas aí não sobra oferenda.");
            add("lore.terrabrasilis.niobium_steel_sword", "Espada entre o ferro e o diamante. Aceita a infusão de um elemento.");
            add("lore.terrabrasilis.niobium_steel_shovel", "Pá entre o ferro e o diamante. Aceita a infusão de um elemento.");
            add("lore.terrabrasilis.niobium_steel_pickaxe", "Picareta que minera o que o ferro minera, com o triplo da durabilidade. Aceita a infusão de um elemento.");
            add("lore.terrabrasilis.niobium_steel_axe", "Machado entre o ferro e o diamante. Conta como arma e como ferramenta para os poderes dos elementos.");
            add("lore.terrabrasilis.niobium_steel_hoe", "Enxada entre o ferro e o diamante. Aceita a infusão de um elemento.");
            add("lore.terrabrasilis.niobium_steel_machete", "Lâmina rápida que abre caminho no mato: cada corte leva o cubo de 3×3×3 em volta. Agachado, corta um bloco só.");
            add("lore.terrabrasilis.niobium_steel_helmet", "Capacete entre o ferro e o diamante. Aceita a infusão de um elemento.");
            add("lore.terrabrasilis.niobium_steel_chestplate", "Peitoral entre o ferro e o diamante. Aceita a infusão de um elemento.");
            add("lore.terrabrasilis.niobium_steel_leggings", "Calças entre o ferro e o diamante. Aceitam a infusão de um elemento.");
            add("lore.terrabrasilis.niobium_steel_boots", "Botas entre o ferro e o diamante. Com a infusão da Água, endurecem a lava sob os pés.");
            add("lore.terrabrasilis.saci_hat", "Na cabeça, os Sacis deixam você em paz e você ganha o dash do redemoinho. Ligado a um Saci, faz dele seu servo.");
            add("lore.terrabrasilis.sieve", "Arremesse num Saci para capturá-lo. Na mão secundária, dentro da água, garimpa cascalho.");
            add("lore.terrabrasilis.saci_bottle", "Carrega o seu Saci servo. Use num bloco para soltá-lo.");
            add("lore.terrabrasilis.niobium_ore", "Em todo o Mundo Superior, mais comum perto do Y −8. Picareta de ferro ou melhor.");
            add("lore.terrabrasilis.deepslate_niobium_ore", "Nióbio na ardósia profunda. Picareta de ferro ou melhor.");
            add("lore.terrabrasilis.raw_niobium_block", "Nove nióbios brutos guardados num bloco.");
            add("lore.terrabrasilis.niobium_block", "Nove lingotes de nióbio guardados num bloco.");
            add("lore.terrabrasilis.niobium_steel_block", "Nove lingotes de Aço de Nióbio guardados num bloco. Serve de base de sinalizador.");
            add("lore.terrabrasilis.topaz_ore", "Rocha das montanhas com topázio. Picareta de ferro ou melhor.");
            add("lore.terrabrasilis.topaz_cluster", "Cresce em paredões e geodos das montanhas. Dá 2–4 topázios com picareta.");
            add("lore.terrabrasilis.topaz_block", "Nove topázios guardados num bloco.");
            add("lore.terrabrasilis.tourmaline_cluster", "Cresce debaixo d'água no leito dos rios. Dá 2–4 turmalinas com picareta.");
            add("lore.terrabrasilis.tourmaline_gravel", "Cascalho do leito dos rios. Cai como cascalho e dá 1 turmalina.");
            add("lore.terrabrasilis.tourmaline_block", "Nove turmalinas guardadas num bloco.");
            add("lore.terrabrasilis.alexandrite_ore", "Só nas cavernas verdejantes. Picareta de ferro ou melhor.");
            add("lore.terrabrasilis.deepslate_alexandrite_ore", "Alexandrita na ardósia profunda das cavernas verdejantes.");
            add("lore.terrabrasilis.alexandrite_block", "Nove alexandritas guardadas num bloco. No inventário, muda de cor com a hora.");
            add("lore.terrabrasilis.opal", "Gema do Ar, das savanas e dos badlands. Com a Pena da Matinta, infunde o Aço de Nióbio.");
            add("lore.terrabrasilis.opal_ore", "Só nas savanas e nos badlands. Picareta de ferro ou melhor.");
            add("lore.terrabrasilis.deepslate_opal_ore", "Opala na ardósia profunda das savanas e dos badlands.");
            add("lore.terrabrasilis.opal_block", "Nove opalas guardadas num bloco.");
            add("lore.terrabrasilis.curupira_footprint", "Aponta para longe da Árvore Oca. Ande contra as pegadas para achar o Curupira.");
            add("lore.terrabrasilis.curupira_root", "O lar do Curupira, dentro da Árvore Oca. Não quebra.");
            add("lore.terrabrasilis.cuca_cauldron", "O caldeirão no fundo do covil da Cuca. Ela dorme ao lado dele. Não quebra.");
            add("lore.terrabrasilis.lava_crust", "Lava endurecida pelas botas da Água. Racha e volta a ser lava em poucos segundos.");
            add("key.category.terrabrasilis.main", "Terra Brasilis");
            add("key.terrabrasilis.dash", "Dash do redemoinho (Gorro do Saci)");
            add("key.terrabrasilis.saci_commands", "Comandos do Saci");
            addItem(ModItems.NIOBIUM_ORE, "Minério de Nióbio");
            addItem(ModItems.DEEPSLATE_NIOBIUM_ORE, "Minério de Nióbio de Ardósia");
            addItem(ModItems.RAW_NIOBIUM_BLOCK, "Bloco de Nióbio Bruto");
            addItem(ModItems.NIOBIUM_BLOCK, "Bloco de Nióbio");
            addItem(ModItems.NIOBIUM_STEEL_BLOCK, "Bloco de Aço de Nióbio");
            addItem(ModItems.ALEXANDRITE, "Alexandrita");
            addItem(ModItems.ALEXANDRITE_ORE, "Minério de Alexandrita");
            addItem(ModItems.DEEPSLATE_ALEXANDRITE_ORE, "Minério de Alexandrita de Ardósia Profunda");
            addItem(ModItems.ALEXANDRITE_BLOCK, "Bloco de Alexandrita");
            addItem(ModItems.OPAL, "Opala");
            addItem(ModItems.OPAL_ORE, "Minério de Opala");
            addItem(ModItems.DEEPSLATE_OPAL_ORE, "Minério de Opala de Ardósia");
            addItem(ModItems.OPAL_BLOCK, "Bloco de Opala");
            addItem(ModItems.FOUR_FORGE, "Forja dos Quatro");
            addItem(ModItems.CUCA_COMPASS, "Bússola da Cuca");
            addItem(ModItems.CUCA_SCALE, "Escama da Cuca");
            addBlock(com.terrabrasilis.registry.ModBlocks.CUCA_HEAD, "Cabeça da Cuca");
            add("lore.terrabrasilis.cuca_scale", "O couro da Cuca: nem o fogo dela o queima. Guarde: é o que falta para forjar o que vem depois da Armadura Suprema.");
            add("lore.terrabrasilis.cuca_head", "O troféu de quem venceu a Cuca. Pendure onde todos vejam.");
            add("message.terrabrasilis.cuca.defeated", "%s venceu a Cuca!");
            add("advancement.terrabrasilis.cuca_defeated.title", "Nana, neném");
            add("advancement.terrabrasilis.cuca_defeated.description", "Vença a Cuca no covil dela");
            addEntityType(com.terrabrasilis.registry.ModEntities.CUCA, "Cuca");
            add("message.terrabrasilis.cuca.awakened", "A Cuca acordou. A entrada se fechou.");
            add("message.terrabrasilis.cuca.wont_wake", "A Cuca não acorda: entre no salão pronto para lutar");
            add("message.terrabrasilis.cuca.gone", "Este covil não tem mais Cuca");
            add("lore.terrabrasilis.cuca_compass", "Aponta para o covil da Cuca mais próximo. Use para procurar de novo.");
            add("item.terrabrasilis.cuca_compass.found", "A agulha aponta para o covil da Cuca, a %s blocos");
            add("item.terrabrasilis.cuca_compass.lost", "A agulha gira à toa: nenhum covil ao alcance");
            add("container.terrabrasilis.four_forge", "Forja dos Quatro");
            add("lore.terrabrasilis.four_forge", "Funde as quatro versões elementais da mesma peça de armadura, mais um Coração dos Quatro, na peça suprema.");
            addItem(ModItems.TOPAZ, "Topázio");
            addItem(ModItems.TOPAZ_ORE, "Rocha com Topázio");
            addItem(ModItems.TOPAZ_CLUSTER, "Cristal de Topázio");
            addItem(ModItems.TOPAZ_BLOCK, "Bloco de Topázio");
            add("jade.terrabrasilis.iara.singing", "Cantando");
            add("jade.terrabrasilis.iara.combing", "Penteando os cabelos");
            add("jade.terrabrasilis.iara.fighting", "Lutando");
            add("jade.terrabrasilis.iara.grabbing", "Agarrando");
            add("jade.terrabrasilis.iara.returning", "Voltando para a pedra");
            add("jade.terrabrasilis.iara.leaving", "Indo embora");
            add("jade.terrabrasilis.iara.charm", "Seu encantamento: %s%%");
            add("jade.terrabrasilis.boitata.leaving", "Voltando para a terra");
            add("jade.terrabrasilis.crust.stage", "Esfriada — estágio %s/4");
            add("jade.terrabrasilis.crust.melting", "Volta a ser lava em breve");
            add("jade.terrabrasilis.armor.pieces", "%s %s/4");
            add("jade.terrabrasilis.armor.full", "%s 4/4 (set completo)");
            add("jade.terrabrasilis.armor.supreme", "Armadura Suprema completa");
            add("jei.terrabrasilis.info.supreme", "Forjada na Forja dos Quatro: as quatro versões elementais da mesma peça (fogo, água, mata e ar) mais um Coração dos Quatro. Herda os encantamentos das quatro.");
            add("jei.terrabrasilis.info.four_forge", "Ponha a peça de fogo, a de água, a da mata e a do ar nas quatro entradas e um Coração dos Quatro no meio. Nada é gasto até você retirar a peça suprema.");
            add("jade.terrabrasilis.element.fire", "Fogo");
            add("jade.terrabrasilis.element.water", "Água");
            add("jade.terrabrasilis.element.mata", "Mata");
            add("jade.terrabrasilis.element.air", "Ar");
            addItem(ModItems.OFFERING_BASKET, "Cesta de Oferenda");
            addItem(ModItems.ROPE_TOBACCO, "Fumo de Corda");
            addItem(ModItems.CURUPIRA_SPAWN_EGG, "Ovo Gerador do Curupira");
            addEntityType(com.terrabrasilis.registry.ModEntities.CURUPIRA, "Curupira");
            addBlock(com.terrabrasilis.registry.ModBlocks.CURUPIRA_FOOTPRINT, "Pegada do Curupira");
            addBlock(com.terrabrasilis.registry.ModBlocks.CURUPIRA_ROOT, "Raiz do Curupira");
            addBlock(com.terrabrasilis.registry.ModBlocks.CUCA_CAULDRON, "Caldeirão da Cuca");
            add("effect.terrabrasilis.rooted", "Enraizado");
            add("effect.terrabrasilis.spellbound", "Enfeitiçado");
            add("effect.terrabrasilis.grounded", "Sem Voo");
            add("death.attack.cuca_magic", "%1$s foi levado pela magia da Cuca");
            add("death.attack.cuca_magic.player", "%1$s foi levado pela magia da Cuca fugindo de %2$s");
            add("message.terrabrasilis.cuca.phase.fire", "A Cuca chama o fogo");
            add("message.terrabrasilis.cuca.phase.water", "A Cuca chama a água");
            add("message.terrabrasilis.cuca.phase.mata", "A Cuca chama a mata");
            add("message.terrabrasilis.cuca.phase.air", "A Cuca chama o vento");
            add("message.terrabrasilis.cuca.lethal.title", "CUIDADO!");
            add("message.terrabrasilis.cuca.lethal.demo", "Aprenda!");
            add("message.terrabrasilis.cuca.lethal.fire.do", "Voe ou suba 3 blocos!");
            add("message.terrabrasilis.cuca.lethal.water.do", "Vá para o nicho que brilha!");
            add("message.terrabrasilis.cuca.lethal.mata.do", "Saia de onde está!");
            add("message.terrabrasilis.cuca.lethal.air.do", "Cole no caldeirão!");
            add("message.terrabrasilis.cuca.lethal.safe", "A salvo: fique aí!");
            add("message.terrabrasilis.cuca.lethal.fire", "O caldeirão vai transbordar: voe ou suba 3 blocos!");
            add("message.terrabrasilis.cuca.lethal.water", "Maré cheia: corra para a bolha de ar no nicho que brilha!");
            add("message.terrabrasilis.cuca.lethal.mata", "Abraço da mata: saia de onde está!");
            add("message.terrabrasilis.cuca.lethal.air", "Olho do furacão: corra para junto do caldeirão!");
            add("message.terrabrasilis.cuca.lullaby", "A Cuca vai cantar: pouse e se esconda atrás de um pilar!");
            add("message.terrabrasilis.cuca.lullaby.fell", "A cantiga derrubou você: sem voo por alguns segundos");
            add("message.terrabrasilis.cuca.lullaby.slept", "A cantiga adormeceu você");
            addItem(ModItems.CURUPIRA_SEED, "Semente do Curupira");
            addItem(ModItems.MATINTA_FEATHER, "Pena da Matinta");
            addItem(ModItems.HEART_OF_THE_FOUR, "Coração dos Quatro");
            addItem(ModItems.SUPREME_HELMET, "Elmo Supremo");
            addItem(ModItems.SUPREME_CHESTPLATE, "Peitoral Supremo");
            addItem(ModItems.SUPREME_LEGGINGS, "Calças Supremas");
            addItem(ModItems.SUPREME_BOOTS, "Botas Supremas");
            addItem(ModItems.MATINTA_SPAWN_EGG, "Ovo Gerador da Matinta");
            addEntityType(com.terrabrasilis.registry.ModEntities.MATINTA, "Matinta Pereira");
            add("element.terrabrasilis.mata", "da Mata");
            add("item.terrabrasilis.niobium_steel_sword.mata", "Espada de Aço de Nióbio da Mata");
            add("item.terrabrasilis.niobium_steel_pickaxe.mata", "Picareta de Aço de Nióbio da Mata");
            add("item.terrabrasilis.niobium_steel_axe.mata", "Machado de Aço de Nióbio da Mata");
            add("item.terrabrasilis.niobium_steel_shovel.mata", "Pá de Aço de Nióbio da Mata");
            add("item.terrabrasilis.niobium_steel_hoe.mata", "Enxada de Aço de Nióbio da Mata");
            add("item.terrabrasilis.niobium_steel_machete.mata", "Facão de Aço de Nióbio da Mata");
            add("item.terrabrasilis.niobium_steel_helmet.mata", "Capacete de Aço de Nióbio da Mata");
            add("item.terrabrasilis.niobium_steel_chestplate.mata", "Peitoral de Aço de Nióbio da Mata");
            add("item.terrabrasilis.niobium_steel_leggings.mata", "Calças de Aço de Nióbio da Mata");
            add("item.terrabrasilis.niobium_steel_boots.mata", "Botas de Aço de Nióbio da Mata");
            add("element.terrabrasilis.air", "do Ar");
            add("item.terrabrasilis.niobium_steel_sword.air", "Espada de Aço de Nióbio do Ar");
            add("item.terrabrasilis.niobium_steel_pickaxe.air", "Picareta de Aço de Nióbio do Ar");
            add("item.terrabrasilis.niobium_steel_axe.air", "Machado de Aço de Nióbio do Ar");
            add("item.terrabrasilis.niobium_steel_shovel.air", "Pá de Aço de Nióbio do Ar");
            add("item.terrabrasilis.niobium_steel_hoe.air", "Enxada de Aço de Nióbio do Ar");
            add("item.terrabrasilis.niobium_steel_machete.air", "Facão de Aço de Nióbio do Ar");
            add("item.terrabrasilis.niobium_steel_helmet.air", "Capacete de Aço de Nióbio do Ar");
            add("item.terrabrasilis.niobium_steel_chestplate.air", "Peitoral de Aço de Nióbio do Ar");
            add("item.terrabrasilis.niobium_steel_leggings.air", "Calças de Aço de Nióbio do Ar");
            add("item.terrabrasilis.niobium_steel_boots.air", "Botas de Aço de Nióbio do Ar");
            add("jei.terrabrasilis.info.curupira_seed", "Dada pelo Curupira em troca de uma Cesta de Oferenda, ou dropada quando ele é derrotado. "
                    + "Ele mora numa Árvore Oca nas selvas e florestas escuras: as pegadas dele apontam para longe da árvore, então ande "
                    + "contra elas. É o molde da infusão da mata.");
            add("jei.terrabrasilis.info.alexandrite", "Minério raro das cavernas verdejantes. Verde de dia e vermelha à noite. "
                    + "É a gema da infusão da mata.");
            add("config.jade.plugin_terrabrasilis.saci", "Saci: dono, comando e item roubado");
            add("config.jade.plugin_terrabrasilis.iara", "Iara: estado e encantamento");
            add("config.jade.plugin_terrabrasilis.boitata", "Boitatá: voltando para a terra");
            add("config.jade.plugin_terrabrasilis.lava_crust", "Crosta de Lava: estágio");
            add("config.jade.plugin_terrabrasilis.element_armor", "Armadura infusionada: elemento");
            add("jade.terrabrasilis.curupira.watching", "Observando você");
            add("jade.terrabrasilis.curupira.wary", "Desconfiado (%s%%)");
            add("jade.terrabrasilis.curupira.fighting", "Lutando");
            add("jade.terrabrasilis.curupira.leaving", "Indo embora");
            add("jade.terrabrasilis.curupira.accepts_offering", "Aceita oferenda hoje");
            add("jade.terrabrasilis.curupira.offered_today", "Já recebeu oferenda hoje");
            add("jade.terrabrasilis.footprint", "Aponta para longe do Curupira");
            add("config.jade.plugin_terrabrasilis.curupira", "Curupira: estado e oferenda");
            add("jade.terrabrasilis.matinta.perched", "Assobiando — prometa fumo (clique com a mão vazia)");
            add("jade.terrabrasilis.matinta.collecting", "Veio buscar o fumo prometido");
            add("jade.terrabrasilis.matinta.fighting", "Lutando");
            add("jade.terrabrasilis.matinta.winding_up", "Preparando o assobio!");
            add("jade.terrabrasilis.matinta.leaving", "Indo embora");
            add("config.jade.plugin_terrabrasilis.matinta", "Matinta: estado");
            add("jade.terrabrasilis.cuca.sleeping", "Dormindo — use um Coração dos Quatro no caldeirão");
            add("jade.terrabrasilis.cuca.phase.fire", "Fase do fogo");
            add("jade.terrabrasilis.cuca.phase.water", "Fase da água");
            add("jade.terrabrasilis.cuca.phase.mata", "Fase da mata");
            add("jade.terrabrasilis.cuca.phase.air", "Fase do ar");
            add("jade.terrabrasilis.cuca.singing", "Cantando: pouse e se esconda!");
            add("config.jade.plugin_terrabrasilis.cuca", "Cuca: estado e fase");
            add("jei.terrabrasilis.info.cuca_compass", "Na bancada: bússola comum + uma gema de cada elemento (topázio, turmalina, alexandrita e opala). Aponta para o covil da Cuca mais próximo; use-a para procurar de novo. Não se gasta: quem acorda a Cuca é o Coração dos Quatro, usado no caldeirão dela.");
            add("jei.terrabrasilis.info.cuca_scale", "Só a Cuca dá: 6 a 8 Escamas e uma Cabeça saltam do caldeirão quando ela é vencida. Ela dorme no covil do Pântano da Cuca; a Bússola da Cuca aponta o caminho e um Coração dos Quatro no caldeirão a acorda.");
            add("config.jade.plugin_terrabrasilis.footprint", "Pegada do Curupira");
            add("jade.terrabrasilis.saci.owner", "Dono: %s");
            add("jade.terrabrasilis.saci.owner_offline", "Dono: (fora do jogo)");
            add("jade.terrabrasilis.saci.command", "Comando: %s");
            add("jade.terrabrasilis.saci.stolen", "Roubou: %s× %s");
            addBlock(com.terrabrasilis.registry.ModBlocks.LAVA_CRUST, "Crosta de Lava");
            addItem(ModItems.TOURMALINE, "Turmalina");
            addItem(ModItems.TOURMALINE_CLUSTER, "Cristal de Turmalina");
            addItem(ModItems.TOURMALINE_GRAVEL, "Cascalho com Turmalina");
            addItem(ModItems.TOURMALINE_BLOCK, "Bloco de Turmalina");
            addItem(ModItems.BOITATA_EYE, "Olho do Boitatá");
            add("element.terrabrasilis.fire", "Ígneo");
            add("message.terrabrasilis.forest_wrath", "A mata está furiosa…");
            add("entity.terrabrasilis.boitata", "Boitatá");
            addItem(ModItems.BOITATA_SPAWN_EGG, "Ovo Gerador de Boitatá");
            add("item.terrabrasilis.niobium_steel_sword.fire", "Espada de Aço de Nióbio Ígnea");
            add("item.terrabrasilis.niobium_steel_pickaxe.fire", "Picareta de Aço de Nióbio Ígnea");
            add("item.terrabrasilis.niobium_steel_axe.fire", "Machado de Aço de Nióbio Ígneo");
            add("item.terrabrasilis.niobium_steel_shovel.fire", "Pá de Aço de Nióbio Ígnea");
            add("item.terrabrasilis.niobium_steel_hoe.fire", "Enxada de Aço de Nióbio Ígnea");
            add("item.terrabrasilis.niobium_steel_machete.fire", "Facão de Aço de Nióbio Ígneo");
            add("item.terrabrasilis.niobium_steel_helmet.fire", "Capacete de Aço de Nióbio Ígneo");
            add("item.terrabrasilis.niobium_steel_chestplate.fire", "Peitoral de Aço de Nióbio Ígneo");
            add("item.terrabrasilis.niobium_steel_leggings.fire", "Calças de Aço de Nióbio Ígneas");
            add("item.terrabrasilis.niobium_steel_boots.fire", "Botas de Aço de Nióbio Ígneas");
            addItem(ModItems.IARA_COMB, "Pente da Iara");
            add("entity.terrabrasilis.iara", "Iara");
            addItem(ModItems.IARA_SPAWN_EGG, "Ovo Gerador da Iara");
            add("element.terrabrasilis.water", "Aquático");
            add("item.terrabrasilis.niobium_steel_sword.water", "Espada de Aço de Nióbio Aquática");
            add("item.terrabrasilis.niobium_steel_pickaxe.water", "Picareta de Aço de Nióbio Aquática");
            add("item.terrabrasilis.niobium_steel_axe.water", "Machado de Aço de Nióbio Aquático");
            add("item.terrabrasilis.niobium_steel_shovel.water", "Pá de Aço de Nióbio Aquática");
            add("item.terrabrasilis.niobium_steel_hoe.water", "Enxada de Aço de Nióbio Aquática");
            add("item.terrabrasilis.niobium_steel_machete.water", "Facão de Aço de Nióbio Aquático");
            add("item.terrabrasilis.niobium_steel_helmet.water", "Capacete de Aço de Nióbio Aquático");
            add("item.terrabrasilis.niobium_steel_chestplate.water", "Peitoral de Aço de Nióbio Aquático");
            add("item.terrabrasilis.niobium_steel_leggings.water", "Calças de Aço de Nióbio Aquáticas");
            add("item.terrabrasilis.niobium_steel_boots.water", "Botas de Aço de Nióbio Aquáticas");
            addItem(ModItems.RAW_NIOBIUM, "Nióbio Bruto");
            addItem(ModItems.NIOBIUM_INGOT, "Lingote de Nióbio");
            addItem(ModItems.NIOBIUM_STEEL_INGOT, "Lingote de Aço de Nióbio");
            addItem(ModItems.NIOBIUM_STEEL_SWORD, "Espada de Aço de Nióbio");
            addItem(ModItems.NIOBIUM_STEEL_SHOVEL, "Pá de Aço de Nióbio");
            addItem(ModItems.NIOBIUM_STEEL_PICKAXE, "Picareta de Aço de Nióbio");
            addItem(ModItems.NIOBIUM_STEEL_AXE, "Machado de Aço de Nióbio");
            addItem(ModItems.NIOBIUM_STEEL_HOE, "Enxada de Aço de Nióbio");
            addItem(ModItems.SACI_SPAWN_EGG, "Ovo Gerador de Saci");
            addItem(ModItems.SACI_HAT, "Gorro do Saci");
            add("item.terrabrasilis.saci_hat.bound", "Ligado a um Saci");
            add("saci.command.terrabrasilis.follow", "Me segue");
            add("saci.command.terrabrasilis.stay", "Fica aqui");
            add("saci.command.terrabrasilis.prank", "Apronta com aquele");
            add("saci.command.terrabrasilis.gather", "Junta as coisas");
            add("saci.command.terrabrasilis.attack", "Atacar");
            add("saci.command.terrabrasilis.bottle", "Pra garrafa");
            add("message.terrabrasilis.saci.attack_refused", "O Saci não machuca ninguém");
            add("message.terrabrasilis.saci.too_far", "Seu Saci está longe demais");
            add("message.terrabrasilis.saci.in_bottle", "Seu Saci está na garrafa");
            add("message.terrabrasilis.saci.away", "Seu Saci volta já");
            add("message.terrabrasilis.saci.no_bottle", "Você precisa de uma garrafa vazia");
            add("message.terrabrasilis.saci.no_target", "Olhe para um bicho");
            add("message.terrabrasilis.saci.prank_ok", "O Saci foi aprontar com %s");
            add("message.terrabrasilis.saci.no_hat", "Você precisa estar com o gorro ligado na cabeça");
            add("message.terrabrasilis.saci.refused", "O Saci não fez isso");
            addItem(ModItems.SIEVE, "Peneira");
            addItem(ModItems.SACI_BOTTLE, "Saci na Garrafa");
            addEntityType(com.terrabrasilis.registry.ModEntities.SIEVE, "Peneira");
            addEntityType(com.terrabrasilis.registry.ModEntities.SACI, "Saci");
            add("subtitles.terrabrasilis.saci.whistle", "Saci assobia");
            add("subtitles.terrabrasilis.cuca.lullaby", "Cuca canta");
            add("subtitles.terrabrasilis.cuca.death", "Cuca se desfaz");
            add("subtitles.terrabrasilis.saci.laugh", "Saci ri");
            add("subtitles.terrabrasilis.saci.vanish", "Saci some num redemoinho");
            addEntityType(com.terrabrasilis.registry.ModEntities.WIND_GUST, "Rajada de Vento");
            add("subtitles.terrabrasilis.matinta.whistle", "Matinta assobia");
            add("subtitles.terrabrasilis.matinta.screech", "Matinta grita");
            add("subtitles.terrabrasilis.matinta.wind", "Rajada de vento da Matinta");
            add("message.terrabrasilis.matinta.cannot_sleep", "O assobio da Matinta não deixa você dormir");
            add("message.terrabrasilis.matinta.promise", "Amanhã venha buscar seu Fumo de Corda");
            add("message.terrabrasilis.matinta.hint", "Dizem que ela só vai embora se alguém prometer fumo: chegue perto e clique nela com a mão vazia");
            // páginas de informação do JEI (como conseguir o que não tem receita)
            add("jei.terrabrasilis.info.boitata_eye", "Cai do Boitatá derrotado (1 a 2 olhos). O Boitatá surge à noite numa floresta "
                    + "quando a ira da mata transborda: derrubar troncos e pôr fogo perto das árvores deixam a mata furiosa. "
                    + "Ao amanhecer ele afunda na terra e não deixa nada. É o molde da infusão de fogo na mesa de ferraria.");
            add("jei.terrabrasilis.info.saci_hat", "Acerte o Saci com uma Peneira arremessada: ele devolve o que "
                    + "roubou, larga o gorro e fica preso a ele. Quem usar esse gorro na cabeça (ou no slot de Curios) vira o dono "
                    + "do Saci e dá ordens na tecla G. Se o gorro sair da cabeça, o Saci vai atrás dele; sem gorro por perto, fica livre. "
                    + "Derrotado, o Saci larga um gorro comum. Ele aparece em florestas, savanas e planícies. Com o gorro na "
                    + "cabeça, o Saci não rouba você e você ganha o dash do redemoinho.");
            add("jei.terrabrasilis.info.sieve", "Arremesse a Peneira no Saci para capturá-lo: ele devolve o item roubado e larga "
                    + "o gorro. Se errar, a peneira cai no chão e dá para pegar de volta. Garimpo: com a Peneira na mão esquerda (slot do "
                    + "escudo), cascalho na direita e os pés na água, segure o botão de usar para chacoalhar — cada cascalho pode dar pederneira, pepitas de ferro "
                    + "e de ouro, areia, argila, nióbio bruto e, nos rios, turmalina.");
            add("jei.terrabrasilis.info.saci_bottle", "Clique no seu Saci com uma garrafa de vidro vazia (com o gorro dele na "
                    + "cabeça) ou use o comando Pra garrafa para guardá-lo. Use a garrafa num bloco para soltá-lo: é o mesmo Saci, "
                    + "e o gorro continua ligado a ele. Dentro da garrafa ele não faz nada.");
            add("jei.terrabrasilis.info.topaz", "Encontrado nas montanhas: cristais de topázio nas encostas de pedra e geodos de "
                    + "rocha com topázio um pouco abaixo da superfície. É a gema da infusão de fogo.");
            add("jei.terrabrasilis.info.iara_comb", "Cai da Iara derrotada. A Iara aparece ao entardecer na beira dos rios, "
                    + "sentada numa pedra, e canta até a meia-noite: quem escuta é encantado e levado para o fundo. "
                    + "Acerte-a 3 vezes para se soltar. É o molde da infusão de água.");
            add("jei.terrabrasilis.info.tourmaline", "Encontrada no fundo dos rios: cascalho com turmalina e cristais submersos. "
                    + "Também dá para garimpar: num rio, com a Peneira na mão esquerda e cascalho na direita, segure o botão de usar "
                    + "com os pés na água. É a gema da infusão de água.");
            addItem(ModItems.NIOBIUM_STEEL_MACHETE, "Facão de Aço de Nióbio");
            addItem(ModItems.NIOBIUM_STEEL_HELMET, "Capacete de Aço de Nióbio");
            addItem(ModItems.NIOBIUM_STEEL_CHESTPLATE, "Peitoral de Aço de Nióbio");
            addItem(ModItems.NIOBIUM_STEEL_LEGGINGS, "Calças de Aço de Nióbio");
            addItem(ModItems.NIOBIUM_STEEL_BOOTS, "Botas de Aço de Nióbio");
        }
    }

    public static final class EnUs extends LanguageProvider {
        public EnUs(PackOutput output) {
            super(output, TerraBrasilis.MOD_ID, "en_us");
        }

        @Override
        protected void addTranslations() {
            add("itemGroup.terrabrasilis.main", "Terra Brasilis");
            // Almanaque (GuideME) e descrições dos itens (chaves lidas pelo mod Item Descriptions)
            add("item.terrabrasilis.guide", "Terra Brasilis Almanac");
            add("item.terrabrasilis.guide.tooltip", "Everything about the mod, creature by creature");
            add("lore.terrabrasilis.raw_niobium", "Drops from niobium ore. Only melts in a blast furnace.");
            add("lore.terrabrasilis.niobium_ingot", "Combine with 3 iron ingots to make 4 Niobium Steel ingots.");
            add("lore.terrabrasilis.niobium_steel_ingot", "An alloy between iron and diamond. The only metal that accepts an elemental infusion.");
            add("lore.terrabrasilis.topaz", "Gem of Fire, from the mountains. With a Boitatá Eye, infuses Niobium Steel at a smithing table.");
            add("lore.terrabrasilis.tourmaline", "Gem of Water, from riverbeds and panning. With Iara's Comb, infuses Niobium Steel.");
            add("lore.terrabrasilis.alexandrite", "Gem of the Forest, from lush caves. Green by day, red by night. With Curupira's Seed, infuses Niobium Steel.");
            add("lore.terrabrasilis.boitata_eye", "Template for the Fire infusion. Dropped by the Boitatá; can be copied with topaz.");
            add("lore.terrabrasilis.iara_comb", "Template for the Water infusion. Dropped by the Iara; can be copied with tourmaline.");
            add("lore.terrabrasilis.heart_of_the_four", "The catalyst of the Supreme Armor: the four templates and the four gems in one. One for each piece, at the Forge of the Four. Used on the Cuca's Cauldron, it wakes her.");
            add("lore.terrabrasilis.supreme_helmet", "Forged from the four elemental sets at the Forge of the Four. Never breaks. With all four pieces: flight, the full power of the four elements, and blows that burn, slow and root.");
            add("lore.terrabrasilis.supreme_chestplate", "Forged from the four elemental sets at the Forge of the Four. Never breaks. With all four pieces: flight, the full power of the four elements, and blows that burn, slow and root.");
            add("lore.terrabrasilis.supreme_leggings", "Forged from the four elemental sets at the Forge of the Four. Never breaks. With all four pieces: flight, the full power of the four elements, and blows that burn, slow and root.");
            add("lore.terrabrasilis.supreme_boots", "Forged from the four elemental sets at the Forge of the Four. Never breaks. With all four pieces: flight, the full power of the four elements, and blows that burn, slow and root.");
            add("lore.terrabrasilis.matinta_feather", "Template for the Air infusion. Given by the Matinta Pereira; with an opal, infuses Niobium Steel with Air.");
            add("lore.terrabrasilis.curupira_seed", "Template for the Forest infusion. The Curupira gives it for an offering; can be copied with alexandrite.");
            add("lore.terrabrasilis.rope_tobacco", "Leaves twisted over a string: the offering the Matinta Pereira asks for. Give it to the old woman when she comes to collect.");
            add("lore.terrabrasilis.offering_basket", "Give it to the Curupira to earn a seed in peace. It is also food, but then there is no offering left.");
            add("lore.terrabrasilis.niobium_steel_sword", "A sword between iron and diamond. Accepts an elemental infusion.");
            add("lore.terrabrasilis.niobium_steel_shovel", "A shovel between iron and diamond. Accepts an elemental infusion.");
            add("lore.terrabrasilis.niobium_steel_pickaxe", "A pickaxe that mines what iron mines, with three times the durability. Accepts an elemental infusion.");
            add("lore.terrabrasilis.niobium_steel_axe", "An axe between iron and diamond. Counts as both weapon and tool for elemental powers.");
            add("lore.terrabrasilis.niobium_steel_hoe", "A hoe between iron and diamond. Accepts an elemental infusion.");
            add("lore.terrabrasilis.niobium_steel_machete", "A fast blade that clears vegetation: each cut takes the 3×3×3 cube around it. Sneak to cut a single block.");
            add("lore.terrabrasilis.niobium_steel_helmet", "A helmet between iron and diamond. Accepts an elemental infusion.");
            add("lore.terrabrasilis.niobium_steel_chestplate", "A chestplate between iron and diamond. Accepts an elemental infusion.");
            add("lore.terrabrasilis.niobium_steel_leggings", "Leggings between iron and diamond. Accept an elemental infusion.");
            add("lore.terrabrasilis.niobium_steel_boots", "Boots between iron and diamond. Infused with Water, they harden lava under your feet.");
            add("lore.terrabrasilis.saci_hat", "Worn, Sacis leave you alone and you gain the whirlwind dash. Bound to a Saci, it makes him your servant.");
            add("lore.terrabrasilis.sieve", "Throw it at a Saci to capture him. In the off hand, standing in water, it pans gravel.");
            add("lore.terrabrasilis.saci_bottle", "Carries your servant Saci. Use it on a block to let him out.");
            add("lore.terrabrasilis.niobium_ore", "Found across the Overworld, most common near Y −8. Iron pickaxe or better.");
            add("lore.terrabrasilis.deepslate_niobium_ore", "Niobium in deepslate. Iron pickaxe or better.");
            add("lore.terrabrasilis.raw_niobium_block", "Nine raw niobium stored as a block.");
            add("lore.terrabrasilis.niobium_block", "Nine niobium ingots stored as a block.");
            add("lore.terrabrasilis.niobium_steel_block", "Nine Niobium Steel ingots stored as a block. Works as a beacon base.");
            add("lore.terrabrasilis.topaz_ore", "Mountain rock holding topaz. Iron pickaxe or better.");
            add("lore.terrabrasilis.topaz_cluster", "Grows on mountain cliffs and in geodes. Gives 2–4 topaz with a pickaxe.");
            add("lore.terrabrasilis.topaz_block", "Nine topaz stored as a block.");
            add("lore.terrabrasilis.tourmaline_cluster", "Grows underwater on riverbeds. Gives 2–4 tourmaline with a pickaxe.");
            add("lore.terrabrasilis.tourmaline_gravel", "Riverbed gravel. Falls like gravel and gives 1 tourmaline.");
            add("lore.terrabrasilis.tourmaline_block", "Nine tourmaline stored as a block.");
            add("lore.terrabrasilis.alexandrite_ore", "Only in lush caves. Iron pickaxe or better.");
            add("lore.terrabrasilis.deepslate_alexandrite_ore", "Alexandrite in the deepslate of lush caves.");
            add("lore.terrabrasilis.alexandrite_block", "Nine alexandrite stored as a block. In the inventory it changes color with the time of day.");
            add("lore.terrabrasilis.opal", "Gem of Air, from savannas and badlands. With the Matinta's Feather, infuses Niobium Steel.");
            add("lore.terrabrasilis.opal_ore", "Only in savannas and badlands. Iron pickaxe or better.");
            add("lore.terrabrasilis.deepslate_opal_ore", "Opal in the deepslate of savannas and badlands.");
            add("lore.terrabrasilis.opal_block", "Nine opals stored as a block.");
            add("lore.terrabrasilis.curupira_footprint", "Points away from the Hollow Tree. Walk against the footprints to find the Curupira.");
            add("lore.terrabrasilis.curupira_root", "The Curupira's home, inside the Hollow Tree. Cannot be broken.");
            add("lore.terrabrasilis.cuca_cauldron", "The cauldron at the bottom of the Cuca's lair. She sleeps beside it. Cannot be broken.");
            add("lore.terrabrasilis.lava_crust", "Lava hardened by Water boots. It cracks and turns back into lava within seconds.");
            add("key.category.terrabrasilis.main", "Terra Brasilis");
            add("key.terrabrasilis.dash", "Whirlwind Dash (Saci's Cap)");
            add("key.terrabrasilis.saci_commands", "Saci Commands");
            addItem(ModItems.NIOBIUM_ORE, "Niobium Ore");
            addItem(ModItems.DEEPSLATE_NIOBIUM_ORE, "Deepslate Niobium Ore");
            addItem(ModItems.RAW_NIOBIUM_BLOCK, "Block of Raw Niobium");
            addItem(ModItems.NIOBIUM_BLOCK, "Block of Niobium");
            addItem(ModItems.NIOBIUM_STEEL_BLOCK, "Block of Niobium Steel");
            addItem(ModItems.ALEXANDRITE, "Alexandrite");
            addItem(ModItems.ALEXANDRITE_ORE, "Alexandrite Ore");
            addItem(ModItems.DEEPSLATE_ALEXANDRITE_ORE, "Deepslate Alexandrite Ore");
            addItem(ModItems.ALEXANDRITE_BLOCK, "Block of Alexandrite");
            addItem(ModItems.OPAL, "Opal");
            addItem(ModItems.OPAL_ORE, "Opal Ore");
            addItem(ModItems.DEEPSLATE_OPAL_ORE, "Deepslate Opal Ore");
            addItem(ModItems.OPAL_BLOCK, "Block of Opal");
            addItem(ModItems.FOUR_FORGE, "Forge of the Four");
            addItem(ModItems.CUCA_COMPASS, "Cuca's Compass");
            addItem(ModItems.CUCA_SCALE, "Cuca's Scale");
            addBlock(com.terrabrasilis.registry.ModBlocks.CUCA_HEAD, "Cuca's Head");
            add("lore.terrabrasilis.cuca_scale", "The Cuca's hide: not even her own fire burns it. Keep it: it is what is missing to forge what comes after the Supreme Armor.");
            add("lore.terrabrasilis.cuca_head", "The trophy of whoever defeated the Cuca. Hang it where everyone can see.");
            add("message.terrabrasilis.cuca.defeated", "%s defeated the Cuca!");
            add("advancement.terrabrasilis.cuca_defeated.title", "Hush, Little Baby");
            add("advancement.terrabrasilis.cuca_defeated.description", "Defeat the Cuca in her lair");
            addEntityType(com.terrabrasilis.registry.ModEntities.CUCA, "Cuca");
            add("message.terrabrasilis.cuca.awakened", "The Cuca is awake. The entrance has closed.");
            add("message.terrabrasilis.cuca.wont_wake", "The Cuca will not wake: step into the hall ready to fight");
            add("message.terrabrasilis.cuca.gone", "This lair has no Cuca anymore");
            add("lore.terrabrasilis.cuca_compass", "Points to the nearest Cuca's lair. Use it to search again.");
            add("item.terrabrasilis.cuca_compass.found", "The needle points to the Cuca's lair, %s blocks away");
            add("item.terrabrasilis.cuca_compass.lost", "The needle spins idly: no lair within reach");
            add("container.terrabrasilis.four_forge", "Forge of the Four");
            add("lore.terrabrasilis.four_forge", "Fuses the four elemental versions of the same armor piece, plus a Heart of the Four, into the supreme piece.");
            addItem(ModItems.TOPAZ, "Topaz");
            addItem(ModItems.TOPAZ_ORE, "Topaz Ore");
            addItem(ModItems.TOPAZ_CLUSTER, "Topaz Cluster");
            addItem(ModItems.TOPAZ_BLOCK, "Block of Topaz");
            add("jade.terrabrasilis.iara.singing", "Singing");
            add("jade.terrabrasilis.iara.combing", "Combing her hair");
            add("jade.terrabrasilis.iara.fighting", "Fighting");
            add("jade.terrabrasilis.iara.grabbing", "Grabbing");
            add("jade.terrabrasilis.iara.returning", "Returning to her rock");
            add("jade.terrabrasilis.iara.leaving", "Leaving");
            add("jade.terrabrasilis.iara.charm", "Your charm: %s%%");
            add("jade.terrabrasilis.boitata.leaving", "Returning to the earth");
            add("jade.terrabrasilis.crust.stage", "Cooled — stage %s/4");
            add("jade.terrabrasilis.crust.melting", "Turning back into lava soon");
            add("jade.terrabrasilis.armor.pieces", "%s %s/4");
            add("jade.terrabrasilis.armor.full", "%s 4/4 (full set)");
            add("jade.terrabrasilis.armor.supreme", "Full Supreme Armor");
            add("jei.terrabrasilis.info.supreme", "Forged at the Forge of the Four: the four elemental versions of the same piece (fire, water, forest and air) plus a Heart of the Four. Inherits the enchantments of the four.");
            add("jei.terrabrasilis.info.four_forge", "Put the fire, water, forest and air pieces in the four inputs and a Heart of the Four in the middle. Nothing is spent until you take the supreme piece.");
            add("jade.terrabrasilis.element.fire", "Fire");
            add("jade.terrabrasilis.element.water", "Water");
            add("jade.terrabrasilis.element.mata", "Verdant");
            add("jade.terrabrasilis.element.air", "Air");
            addItem(ModItems.OFFERING_BASKET, "Offering Basket");
            addItem(ModItems.ROPE_TOBACCO, "Rope Tobacco");
            addItem(ModItems.CURUPIRA_SPAWN_EGG, "Curupira Spawn Egg");
            addEntityType(com.terrabrasilis.registry.ModEntities.CURUPIRA, "Curupira");
            addBlock(com.terrabrasilis.registry.ModBlocks.CURUPIRA_FOOTPRINT, "Curupira's Footprint");
            addBlock(com.terrabrasilis.registry.ModBlocks.CURUPIRA_ROOT, "Curupira's Root");
            addBlock(com.terrabrasilis.registry.ModBlocks.CUCA_CAULDRON, "Cuca's Cauldron");
            add("effect.terrabrasilis.rooted", "Rooted");
            add("effect.terrabrasilis.spellbound", "Spellbound");
            add("effect.terrabrasilis.grounded", "Grounded");
            add("death.attack.cuca_magic", "%1$s was taken by the Cuca's magic");
            add("death.attack.cuca_magic.player", "%1$s was taken by the Cuca's magic while fleeing %2$s");
            add("message.terrabrasilis.cuca.phase.fire", "The Cuca calls the fire");
            add("message.terrabrasilis.cuca.phase.water", "The Cuca calls the water");
            add("message.terrabrasilis.cuca.phase.mata", "The Cuca calls the forest");
            add("message.terrabrasilis.cuca.phase.air", "The Cuca calls the wind");
            add("message.terrabrasilis.cuca.lethal.title", "WATCH OUT!");
            add("message.terrabrasilis.cuca.lethal.demo", "Learn this!");
            add("message.terrabrasilis.cuca.lethal.fire.do", "Fly or climb 3 blocks!");
            add("message.terrabrasilis.cuca.lethal.water.do", "Get to the glowing niche!");
            add("message.terrabrasilis.cuca.lethal.mata.do", "Move away from where you are!");
            add("message.terrabrasilis.cuca.lethal.air.do", "Stick to the cauldron!");
            add("message.terrabrasilis.cuca.lethal.safe", "Safe: stay there!");
            add("message.terrabrasilis.cuca.lethal.fire", "The cauldron is about to boil over: fly or climb 3 blocks!");
            add("message.terrabrasilis.cuca.lethal.water", "High tide: run to the air bubble in the glowing niche!");
            add("message.terrabrasilis.cuca.lethal.mata", "Forest's embrace: get away from where you stand!");
            add("message.terrabrasilis.cuca.lethal.air", "Eye of the storm: run to the cauldron!");
            add("message.terrabrasilis.cuca.lullaby", "The Cuca is about to sing: land and hide behind a pillar!");
            add("message.terrabrasilis.cuca.lullaby.fell", "The lullaby brought you down: no flight for a few seconds");
            add("message.terrabrasilis.cuca.lullaby.slept", "The lullaby put you to sleep");
            addItem(ModItems.CURUPIRA_SEED, "Curupira's Seed");
            addItem(ModItems.MATINTA_FEATHER, "Matinta's Feather");
            addItem(ModItems.HEART_OF_THE_FOUR, "Heart of the Four");
            addItem(ModItems.SUPREME_HELMET, "Supreme Helmet");
            addItem(ModItems.SUPREME_CHESTPLATE, "Supreme Chestplate");
            addItem(ModItems.SUPREME_LEGGINGS, "Supreme Leggings");
            addItem(ModItems.SUPREME_BOOTS, "Supreme Boots");
            addItem(ModItems.MATINTA_SPAWN_EGG, "Matinta Pereira Spawn Egg");
            addEntityType(com.terrabrasilis.registry.ModEntities.MATINTA, "Matinta Pereira");
            add("element.terrabrasilis.mata", "Verdant");
            add("item.terrabrasilis.niobium_steel_sword.mata", "Verdant Niobium Steel Sword");
            add("item.terrabrasilis.niobium_steel_pickaxe.mata", "Verdant Niobium Steel Pickaxe");
            add("item.terrabrasilis.niobium_steel_axe.mata", "Verdant Niobium Steel Axe");
            add("item.terrabrasilis.niobium_steel_shovel.mata", "Verdant Niobium Steel Shovel");
            add("item.terrabrasilis.niobium_steel_hoe.mata", "Verdant Niobium Steel Hoe");
            add("item.terrabrasilis.niobium_steel_machete.mata", "Verdant Niobium Steel Machete");
            add("item.terrabrasilis.niobium_steel_helmet.mata", "Verdant Niobium Steel Helmet");
            add("item.terrabrasilis.niobium_steel_chestplate.mata", "Verdant Niobium Steel Chestplate");
            add("item.terrabrasilis.niobium_steel_leggings.mata", "Verdant Niobium Steel Leggings");
            add("item.terrabrasilis.niobium_steel_boots.mata", "Verdant Niobium Steel Boots");
            add("element.terrabrasilis.air", "Aerial");
            add("item.terrabrasilis.niobium_steel_sword.air", "Aerial Niobium Steel Sword");
            add("item.terrabrasilis.niobium_steel_pickaxe.air", "Aerial Niobium Steel Pickaxe");
            add("item.terrabrasilis.niobium_steel_axe.air", "Aerial Niobium Steel Axe");
            add("item.terrabrasilis.niobium_steel_shovel.air", "Aerial Niobium Steel Shovel");
            add("item.terrabrasilis.niobium_steel_hoe.air", "Aerial Niobium Steel Hoe");
            add("item.terrabrasilis.niobium_steel_machete.air", "Aerial Niobium Steel Machete");
            add("item.terrabrasilis.niobium_steel_helmet.air", "Aerial Niobium Steel Helmet");
            add("item.terrabrasilis.niobium_steel_chestplate.air", "Aerial Niobium Steel Chestplate");
            add("item.terrabrasilis.niobium_steel_leggings.air", "Aerial Niobium Steel Leggings");
            add("item.terrabrasilis.niobium_steel_boots.air", "Aerial Niobium Steel Boots");
            add("jei.terrabrasilis.info.curupira_seed", "Given by the Curupira in exchange for an Offering Basket, or dropped when he is defeated. "
                    + "He lives in a Hollow Tree in jungles and dark forests: his footprints point away from the tree, so walk "
                    + "against them. It is the template for the verdant infusion.");
            add("jei.terrabrasilis.info.alexandrite", "A rare ore of lush caves. Green by day and red by night. "
                    + "It is the gem for the verdant infusion.");
            add("config.jade.plugin_terrabrasilis.saci", "Saci: owner, command and stolen item");
            add("config.jade.plugin_terrabrasilis.iara", "Iara: state and charm");
            add("config.jade.plugin_terrabrasilis.boitata", "Boitatá: returning to the earth");
            add("config.jade.plugin_terrabrasilis.lava_crust", "Lava Crust: stage");
            add("config.jade.plugin_terrabrasilis.element_armor", "Infused armor: element");
            add("jade.terrabrasilis.curupira.watching", "Watching you");
            add("jade.terrabrasilis.curupira.wary", "Wary (%s%%)");
            add("jade.terrabrasilis.curupira.fighting", "Fighting");
            add("jade.terrabrasilis.curupira.leaving", "Leaving");
            add("jade.terrabrasilis.curupira.accepts_offering", "Accepts an offering today");
            add("jade.terrabrasilis.curupira.offered_today", "Already got an offering today");
            add("jade.terrabrasilis.footprint", "Points away from the Curupira");
            add("config.jade.plugin_terrabrasilis.curupira", "Curupira: state and offering");
            add("jade.terrabrasilis.matinta.perched", "Whistling — promise tobacco (click with an empty hand)");
            add("jade.terrabrasilis.matinta.collecting", "Came for the promised tobacco");
            add("jade.terrabrasilis.matinta.fighting", "Fighting");
            add("jade.terrabrasilis.matinta.winding_up", "Winding up her whistle!");
            add("jade.terrabrasilis.matinta.leaving", "Leaving");
            add("config.jade.plugin_terrabrasilis.matinta", "Matinta: state");
            add("jade.terrabrasilis.cuca.sleeping", "Asleep — use a Heart of the Four on the cauldron");
            add("jade.terrabrasilis.cuca.phase.fire", "Fire phase");
            add("jade.terrabrasilis.cuca.phase.water", "Water phase");
            add("jade.terrabrasilis.cuca.phase.mata", "Forest phase");
            add("jade.terrabrasilis.cuca.phase.air", "Air phase");
            add("jade.terrabrasilis.cuca.singing", "Singing: land and hide!");
            add("config.jade.plugin_terrabrasilis.cuca", "Cuca: state and phase");
            add("jei.terrabrasilis.info.cuca_compass", "At the crafting table: a compass + one gem of each element (topaz, tourmaline, alexandrite and opal). Points to the nearest Cuca's lair; use it to search again. It is not spent: what wakes the Cuca is the Heart of the Four, used on her cauldron.");
            add("jei.terrabrasilis.info.cuca_scale", "Only the Cuca gives these: 6 to 8 Scales and one Head burst out of the cauldron when she is defeated. She sleeps in the lair of the Cuca's Swamp; the Cuca's Compass points the way and a Heart of the Four on the cauldron wakes her.");
            add("config.jade.plugin_terrabrasilis.footprint", "Curupira's footprint");
            add("jade.terrabrasilis.saci.owner", "Owner: %s");
            add("jade.terrabrasilis.saci.owner_offline", "Owner: (offline)");
            add("jade.terrabrasilis.saci.command", "Command: %s");
            add("jade.terrabrasilis.saci.stolen", "Stole: %s× %s");
            addBlock(com.terrabrasilis.registry.ModBlocks.LAVA_CRUST, "Lava Crust");
            addItem(ModItems.TOURMALINE, "Tourmaline");
            addItem(ModItems.TOURMALINE_CLUSTER, "Tourmaline Cluster");
            addItem(ModItems.TOURMALINE_GRAVEL, "Tourmaline Gravel");
            addItem(ModItems.TOURMALINE_BLOCK, "Block of Tourmaline");
            addItem(ModItems.BOITATA_EYE, "Boitatá Eye");
            add("element.terrabrasilis.fire", "Fiery");
            add("message.terrabrasilis.forest_wrath", "The forest is furious…");
            add("entity.terrabrasilis.boitata", "Boitatá");
            addItem(ModItems.BOITATA_SPAWN_EGG, "Boitatá Spawn Egg");
            add("item.terrabrasilis.niobium_steel_sword.fire", "Fiery Niobium Steel Sword");
            add("item.terrabrasilis.niobium_steel_pickaxe.fire", "Fiery Niobium Steel Pickaxe");
            add("item.terrabrasilis.niobium_steel_axe.fire", "Fiery Niobium Steel Axe");
            add("item.terrabrasilis.niobium_steel_shovel.fire", "Fiery Niobium Steel Shovel");
            add("item.terrabrasilis.niobium_steel_hoe.fire", "Fiery Niobium Steel Hoe");
            add("item.terrabrasilis.niobium_steel_machete.fire", "Fiery Niobium Steel Machete");
            add("item.terrabrasilis.niobium_steel_helmet.fire", "Fiery Niobium Steel Helmet");
            add("item.terrabrasilis.niobium_steel_chestplate.fire", "Fiery Niobium Steel Chestplate");
            add("item.terrabrasilis.niobium_steel_leggings.fire", "Fiery Niobium Steel Leggings");
            add("item.terrabrasilis.niobium_steel_boots.fire", "Fiery Niobium Steel Boots");
            addItem(ModItems.IARA_COMB, "Iara's Comb");
            add("entity.terrabrasilis.iara", "Iara");
            addItem(ModItems.IARA_SPAWN_EGG, "Iara Spawn Egg");
            add("element.terrabrasilis.water", "Aquatic");
            add("item.terrabrasilis.niobium_steel_sword.water", "Aquatic Niobium Steel Sword");
            add("item.terrabrasilis.niobium_steel_pickaxe.water", "Aquatic Niobium Steel Pickaxe");
            add("item.terrabrasilis.niobium_steel_axe.water", "Aquatic Niobium Steel Axe");
            add("item.terrabrasilis.niobium_steel_shovel.water", "Aquatic Niobium Steel Shovel");
            add("item.terrabrasilis.niobium_steel_hoe.water", "Aquatic Niobium Steel Hoe");
            add("item.terrabrasilis.niobium_steel_machete.water", "Aquatic Niobium Steel Machete");
            add("item.terrabrasilis.niobium_steel_helmet.water", "Aquatic Niobium Steel Helmet");
            add("item.terrabrasilis.niobium_steel_chestplate.water", "Aquatic Niobium Steel Chestplate");
            add("item.terrabrasilis.niobium_steel_leggings.water", "Aquatic Niobium Steel Leggings");
            add("item.terrabrasilis.niobium_steel_boots.water", "Aquatic Niobium Steel Boots");
            addItem(ModItems.RAW_NIOBIUM, "Raw Niobium");
            addItem(ModItems.NIOBIUM_INGOT, "Niobium Ingot");
            addItem(ModItems.NIOBIUM_STEEL_INGOT, "Niobium Steel Ingot");
            addItem(ModItems.NIOBIUM_STEEL_SWORD, "Niobium Steel Sword");
            addItem(ModItems.NIOBIUM_STEEL_SHOVEL, "Niobium Steel Shovel");
            addItem(ModItems.NIOBIUM_STEEL_PICKAXE, "Niobium Steel Pickaxe");
            addItem(ModItems.NIOBIUM_STEEL_AXE, "Niobium Steel Axe");
            addItem(ModItems.NIOBIUM_STEEL_HOE, "Niobium Steel Hoe");
            addItem(ModItems.SACI_SPAWN_EGG, "Saci Spawn Egg");
            addItem(ModItems.SACI_HAT, "Saci's Cap");
            add("item.terrabrasilis.saci_hat.bound", "Bound to a Saci");
            add("saci.command.terrabrasilis.follow", "Follow me");
            add("saci.command.terrabrasilis.stay", "Stay here");
            add("saci.command.terrabrasilis.prank", "Prank that one");
            add("saci.command.terrabrasilis.gather", "Gather things");
            add("saci.command.terrabrasilis.attack", "Attack");
            add("saci.command.terrabrasilis.bottle", "Into the bottle");
            add("message.terrabrasilis.saci.attack_refused", "The Saci won't hurt anybody");
            add("message.terrabrasilis.saci.too_far", "Your Saci is too far away");
            add("message.terrabrasilis.saci.in_bottle", "Your Saci is in the bottle");
            add("message.terrabrasilis.saci.away", "Your Saci will be right back");
            add("message.terrabrasilis.saci.no_bottle", "You need an empty bottle");
            add("message.terrabrasilis.saci.no_target", "Look at a creature");
            add("message.terrabrasilis.saci.prank_ok", "The Saci went to prank %s");
            add("message.terrabrasilis.saci.no_hat", "Wear your bound cap on your head");
            add("message.terrabrasilis.saci.refused", "The Saci can't do that yet");
            addItem(ModItems.SIEVE, "Sieve");
            addItem(ModItems.SACI_BOTTLE, "Saci in a Bottle");
            addEntityType(com.terrabrasilis.registry.ModEntities.SIEVE, "Sieve");
            addEntityType(com.terrabrasilis.registry.ModEntities.SACI, "Saci");
            add("subtitles.terrabrasilis.saci.whistle", "Saci whistles");
            add("subtitles.terrabrasilis.cuca.lullaby", "Cuca sings");
            add("subtitles.terrabrasilis.cuca.death", "Cuca fades away");
            add("subtitles.terrabrasilis.saci.laugh", "Saci laughs");
            add("subtitles.terrabrasilis.saci.vanish", "Saci vanishes in a whirlwind");
            addEntityType(com.terrabrasilis.registry.ModEntities.WIND_GUST, "Wind Gust");
            add("subtitles.terrabrasilis.matinta.whistle", "Matinta whistles");
            add("subtitles.terrabrasilis.matinta.screech", "Matinta screeches");
            add("subtitles.terrabrasilis.matinta.wind", "Matinta's gust of wind");
            add("message.terrabrasilis.matinta.cannot_sleep", "The Matinta's whistle won't let you sleep");
            add("message.terrabrasilis.matinta.promise", "Tomorrow, come collect your Rope Tobacco");
            add("message.terrabrasilis.matinta.hint", "They say she only leaves if someone promises her tobacco: go up to her and click her with an empty hand");
            // JEI info pages (how to get items that have no recipe)
            add("jei.terrabrasilis.info.boitata_eye", "Dropped by a defeated Boitatá (1 to 2 eyes). The Boitatá rises at night in a "
                    + "forest when the forest's wrath overflows: chopping logs and setting fires near trees make the forest furious. "
                    + "At dawn it burrows away and drops nothing. It is the template for fire infusion at the smithing table.");
            add("jei.terrabrasilis.info.saci_hat", "Hit the Saci with a thrown Sieve: he returns what he stole, "
                    + "drops his cap and stays bound to it. Whoever wears that cap (head or Curios slot) becomes the Saci's master "
                    + "and gives orders with the G key. If the cap leaves your head, the Saci goes after it; with no cap nearby, he "
                    + "is free. A defeated Saci drops a plain cap. He shows up in forests, savannas and plains. Wearing the cap, "
                    + "the Saci won't steal from you and you get the whirlwind dash.");
            add("jei.terrabrasilis.info.sieve", "Throw the Sieve at the Saci to capture him: he returns the stolen item and drops "
                    + "his cap. If you miss, the sieve falls to the ground and can be picked up again. Panning: with the Sieve in "
                    + "your off hand (shield slot), gravel in your main hand and your feet in water, hold use to shake it — each gravel may give flint, iron and gold nuggets, "
                    + "sand, clay, raw niobium and, in rivers, tourmaline.");
            add("jei.terrabrasilis.info.saci_bottle", "Click your Saci with an empty glass bottle (while wearing his bound cap) "
                    + "or use the Into the bottle command to store him. Use the bottle on a block to release him: same Saci, "
                    + "and the cap stays bound to him. He does nothing inside the bottle.");
            add("jei.terrabrasilis.info.topaz", "Found in mountains: topaz crystals on stony slopes and geodes of topaz rock a "
                    + "little below the surface. It is the gem for fire infusion.");
            add("jei.terrabrasilis.info.iara_comb", "Dropped by a defeated Iara. The Iara appears at dusk on river banks, "
                    + "sitting on a rock, and sings until midnight: whoever hears her is charmed and dragged to the bottom. "
                    + "Hit her 3 times to break free. It is the template for water infusion.");
            add("jei.terrabrasilis.info.tourmaline", "Found on river beds: tourmaline gravel and underwater clusters. "
                    + "You can also pan for it: in a river, with the Sieve in your off hand and gravel in your main hand, hold use "
                    + "with your feet in water. It is the gem for water infusion.");
            addItem(ModItems.NIOBIUM_STEEL_MACHETE, "Niobium Steel Machete");
            addItem(ModItems.NIOBIUM_STEEL_HELMET, "Niobium Steel Helmet");
            addItem(ModItems.NIOBIUM_STEEL_CHESTPLATE, "Niobium Steel Chestplate");
            addItem(ModItems.NIOBIUM_STEEL_LEGGINGS, "Niobium Steel Leggings");
            addItem(ModItems.NIOBIUM_STEEL_BOOTS, "Niobium Steel Boots");
        }
    }
}
