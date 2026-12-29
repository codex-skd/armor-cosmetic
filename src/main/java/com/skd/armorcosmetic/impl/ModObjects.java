package com.skd.armorcosmetic.impl;

import com.skd.armorcosmetic.ArmorCosmetic;
import com.skd.armorcosmetic.impl.inventory.ContainerCosArmor;
import net.minecraft.world.inventory.MenuType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ModObjects {

    public static final Logger logger = LogManager.getLogger(ArmorCosmetic.class);

    // On a dedicated server the client-only manager must never be loaded, so it is resolved reflectively.
    public static final InventoryManager invMan = createInventoryManager();

    private static InventoryManager createInventoryManager() {
        if (!net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient())
            return new InventoryManager();
        try {
            Class<?> clientClass = Class.forName("com.skd.armorcosmetic.impl.client.InventoryManagerClient");
            return (InventoryManager) clientClass.getDeclaredConstructor().newInstance();
        } catch (Throwable t) {
            logger.debug("CosmeticArmor client inventory manager unavailable, using common manager", t);
            return new InventoryManager();
        }
    }

    public static MenuType<ContainerCosArmor> getTypeContainerCosArmor() {
        return ArmorCosmetic.typeContainerCosArmor.get();
    }

}
