package com.skd.armorcosmetic.impl;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.skd.armorcosmetic.ArmorCosmetic;
import com.skd.armorcosmetic.impl.inventory.ContainerCosArmor;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.RegistryObject;

public class ModObjects {

    public static final Logger logger = LogUtils.getLogger();
    public static final Object invMan;

    static {
        Object manager;
        if (FMLEnvironment.dist == Dist.CLIENT) {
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
        return ArmorCosmetic.typeContainerCosArmor.get();
    }
}
