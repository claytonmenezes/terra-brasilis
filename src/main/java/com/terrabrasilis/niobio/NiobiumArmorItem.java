package com.terrabrasilis.niobio;

import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.client.GeoRenderProvider;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.renderer.GeoArmorRenderer;
import com.geckolib.util.GeckoLibUtil;
import com.terrabrasilis.client.NiobiumArmorRenderer;
import java.util.function.Consumer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Peça da armadura de Aço de Nióbio com modelo 3D (GeckoLib). Os números (defesa, durabilidade...)
 * continuam vindo de {@code Item.Properties#humanoidArmor}; esta classe só troca o visual.
 */
public class NiobiumArmorItem extends Item implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public NiobiumArmorItem(Properties properties) {
        super(properties);
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        // Só é chamado no cliente; o renderer é criado sob demanda e compartilhado pelas 4 peças.
        consumer.accept(new GeoRenderProvider() {
            private GeoArmorRenderer<?, ?> renderer;

            @Override
            public GeoArmorRenderer<?, ?> getGeoArmorRenderer(ItemStack stack, EquipmentSlot slot) {
                if (renderer == null) {
                    renderer = NiobiumArmorItem.this instanceof com.terrabrasilis.suprema.SupremeArmorItem
                            ? new com.terrabrasilis.client.SupremeArmorRenderer() : new NiobiumArmorRenderer();
                }
                return renderer;
            }
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // armadura estática: sem animações
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
