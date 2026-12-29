package com.skd.armorcosmetic;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.skd.armorcosmetic.impl.InventoryManager;
import com.skd.armorcosmetic.impl.ModConfigs;
import com.skd.armorcosmetic.impl.ModObjects;
import com.skd.armorcosmetic.impl.inventory.ContainerCosArmor;
import com.skd.armorcosmetic.impl.network.ModPayloads;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public class ArmorCosmetic implements ModInitializer {

    public static final String MODID = "armor_cosmetic";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static MenuType<ContainerCosArmor> typeContainerCosArmor;

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }

    @Override
    public void onInitialize() {
        ModConfigs.load();

        typeContainerCosArmor = Registry.register(BuiltInRegistries.MENU, id("inventorycosarmor"),
                new MenuType<>((id, inv) -> ((InventoryManager) ModObjects.invMan).createContainerClient(id, inv),
                        FeatureFlags.VANILLA_SET));

        ModPayloads.setupPayloads();

        ((InventoryManager) ModObjects.invMan).registerEvents();
    }
}
