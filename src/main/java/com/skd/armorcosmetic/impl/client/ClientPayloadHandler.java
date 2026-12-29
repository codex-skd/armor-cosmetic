package com.skd.armorcosmetic.impl.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

public class ClientPayloadHandler {

    private static float mouseX;
    private static float mouseY;

    private ClientPayloadHandler() {
    }

    public static void setMouse(float x, float y) {
        mouseX = x;
        mouseY = y;
    }

    public static void openNormalInventory() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        // The server already closed the cosmetic menu; without this the client ignores every click in the inventory.
        mc.player.containerMenu = mc.player.inventoryMenu;
        InventoryScreen gui = new InventoryScreen(mc.player);
        InventoryScreenAccess.setXMouse(gui, mouseX);
        InventoryScreenAccess.setYMouse(gui, mouseY);
        mc.setScreenAndShow(gui);
    }
}
