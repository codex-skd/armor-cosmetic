package com.skd.armorcosmetic.impl.client.gui;

import com.skd.armorcosmetic.init.fabric.mixins.AccessorInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

public class InventoryScreenAccess {

    public static float getXMouse(InventoryScreen screen) {
        return ((AccessorInventoryScreen) screen).armorcosmetic$getXMouse();
    }

    public static float getYMouse(InventoryScreen screen) {
        return ((AccessorInventoryScreen) screen).armorcosmetic$getYMouse();
    }

    public static void setXMouse(InventoryScreen screen, float xMouse) {
        ((AccessorInventoryScreen) screen).armorcosmetic$setXMouse(xMouse);
    }

    public static void setYMouse(InventoryScreen screen, float yMouse) {
        ((AccessorInventoryScreen) screen).armorcosmetic$setYMouse(yMouse);
    }

}
