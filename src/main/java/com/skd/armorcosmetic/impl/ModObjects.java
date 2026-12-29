package com.skd.armorcosmetic.impl;

import com.mojang.logging.LogUtils;
import com.skd.armorcosmetic.init.fabric.FabricArmorCosmetic;
import com.skd.armorcosmetic.impl.inventory.ContainerCosArmor;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.inventory.MenuType;
import org.slf4j.Logger;

public class ModObjects {

    public static final Logger logger = LogUtils.getLogger();
    public static final Object invMan = createInventoryManager();

    private static Object createInventoryManager() {
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            try {
                Class<?> clientClass = Class.forName("com.skd.armorcosmetic.impl.client.InventoryManagerClient");
                return clientClass.getDeclaredConstructor().newInstance();
            } catch (Throwable t) {
                logger.warn("Failed to create the client CosmeticArmor inventory manager, falling back to the common one", t);
            }
        }
        return new InventoryManager();
    }

    public static MenuType<ContainerCosArmor> getTypeContainerCosArmor() {
        return FabricArmorCosmetic.typeContainerCosArmor;
    }

}
