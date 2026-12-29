package com.skd.armorcosmetic;

import com.skd.armorcosmetic.impl.InventoryManager;
import com.skd.armorcosmetic.impl.ModObjects;
import com.skd.armorcosmetic.impl.client.GuiHandler;
import com.skd.armorcosmetic.impl.client.KeyHandler;
import com.skd.armorcosmetic.impl.client.ModPayloadsClient;
import com.skd.armorcosmetic.impl.client.PlayerRenderHandler;
import com.skd.armorcosmetic.impl.client.gui.GuiCosArmorInventory;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;

public class ArmorCosmeticClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ModPayloadsClient.registerClientReceivers();

        ((InventoryManager) ModObjects.invMan).registerEventsClient();

        GuiHandler.INSTANCE.registerEvents();
        KeyHandler.INSTANCE.registerEvents();
        PlayerRenderHandler.INSTANCE.registerEvents();

        MenuScreens.register(ArmorCosmetic.typeContainerCosArmor, GuiCosArmorInventory::new);
    }
}
