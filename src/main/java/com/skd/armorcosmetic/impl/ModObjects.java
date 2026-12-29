package com.skd.armorcosmetic.impl;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.skd.armorcosmetic.ArmorCosmetic;
import com.skd.armorcosmetic.impl.inventory.ContainerCosArmor;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.inventory.MenuType;

public class ModObjects {

    public static final Logger logger = LogUtils.getLogger();
    public static final Object invMan;

    static {
        Object manager;
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            try {
                Class<?> clientClass = Class.forName("com.skd.armorcosmetic.impl.client.InventoryManagerClient");
                manager = clientClass.getDeclaredConstructor().newInstance();
            } catch (Throwable e) {
                manager = new com.skd.armorcosmetic.impl.InventoryManager();
            }
        } else {
            manager = new com.skd.armorcosmetic.impl.InventoryManager();
        }
        invMan = manager;
        logger.debug("CosmeticArmor inventory manager initialized");
    }

    public static MenuType<ContainerCosArmor> getTypeContainerCosArmor() {
        return ArmorCosmetic.typeContainerCosArmor;
    }
}
