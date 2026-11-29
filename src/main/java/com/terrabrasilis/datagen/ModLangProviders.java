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
            add("jade.terrabrasilis.element.fire", "Fogo");
            add("jade.terrabrasilis.element.water", "Água");
            add("jade.terrabrasilis.element.mata", "Mata");
            addItem(ModItems.OFFERING_BASKET, "Cesta de Oferenda");
            addItem(ModItems.CURUPIRA_SPAWN_EGG, "Ovo Gerador do Curupira");
            addEntityType(com.terrabrasilis.registry.ModEntities.CURUPIRA, "Curupira");
            addBlock(com.terrabrasilis.registry.ModBlocks.CURUPIRA_FOOTPRINT, "Pegada do Curupira");
            addBlock(com.terrabrasilis.registry.ModBlocks.CURUPIRA_ROOT, "Raiz do Curupira");
            add("effect.terrabrasilis.rooted", "Enraizado");
            addItem(ModItems.CURUPIRA_SEED, "Semente do Curupira");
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
            add("subtitles.terrabrasilis.saci.laugh", "Saci ri");
            add("subtitles.terrabrasilis.saci.vanish", "Saci some num redemoinho");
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
            add("jade.terrabrasilis.element.fire", "Fire");
            add("jade.terrabrasilis.element.water", "Water");
            add("jade.terrabrasilis.element.mata", "Verdant");
            addItem(ModItems.OFFERING_BASKET, "Offering Basket");
            addItem(ModItems.CURUPIRA_SPAWN_EGG, "Curupira Spawn Egg");
            addEntityType(com.terrabrasilis.registry.ModEntities.CURUPIRA, "Curupira");
            addBlock(com.terrabrasilis.registry.ModBlocks.CURUPIRA_FOOTPRINT, "Curupira's Footprint");
            addBlock(com.terrabrasilis.registry.ModBlocks.CURUPIRA_ROOT, "Curupira's Root");
            add("effect.terrabrasilis.rooted", "Rooted");
            addItem(ModItems.CURUPIRA_SEED, "Curupira's Seed");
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
            add("subtitles.terrabrasilis.saci.laugh", "Saci laughs");
            add("subtitles.terrabrasilis.saci.vanish", "Saci vanishes in a whirlwind");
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
