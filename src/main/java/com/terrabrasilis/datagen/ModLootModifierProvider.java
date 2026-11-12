package com.terrabrasilis.datagen;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.elemento.AutoSmeltModifier;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;

public class ModLootModifierProvider extends GlobalLootModifierProvider {
    public ModLootModifierProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, TerraBrasilis.MOD_ID);
    }

    @Override
    protected void start() {
        // a condição (ferramenta de fogo, sem Toque Suave) é verificada no próprio modifier
        add("auto_smelt", new AutoSmeltModifier(Optional.empty(), IGlobalLootModifier.DEFAULT_PRIORITY));
    }
}
