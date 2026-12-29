package com.skd.armorcosmetic.init.fabric;

import com.skd.armorcosmetic.ArmorCosmetic;
import com.skd.armorcosmetic.impl.InventoryManager;
import com.skd.armorcosmetic.impl.ModConfigs;
import com.skd.armorcosmetic.impl.ModObjects;
import com.skd.armorcosmetic.impl.inventory.ContainerCosArmor;
import com.skd.armorcosmetic.impl.network.ModPayloads;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public class FabricArmorCosmetic implements ModInitializer {

    public static MenuType<ContainerCosArmor> typeContainerCosArmor;

    @Override
    public void onInitialize() {
        ModConfigs.load();

        typeContainerCosArmor = Registry.register(BuiltInRegistries.MENU, ResourceLocation.fromNamespaceAndPath(ArmorCosmetic.MODID, "inventorycosarmor"),
                new MenuType<>((id, inv) -> ((InventoryManager) ModObjects.invMan).createContainerClient(id, inv), FeatureFlags.VANILLA_SET));

        ModPayloads.setupPayloads();

        ((InventoryManager) ModObjects.invMan).registerEvents();
    }

}
