package com.skd.armorcosmetic.impl.client;

import com.skd.armorcosmetic.mixins.AccessorInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

public class InventoryScreenAccess {

    public static float getXMouse(InventoryScreen screen) {
        return ((AccessorInventoryScreen) screen).armorcosmetic$getXMouse();
    }

    public static float getYMouse(InventoryScreen screen) {
        return ((AccessorInventoryScreen) screen).armorcosmetic$getYMouse();
    }

    public static void setXMouse(InventoryScreen screen, float value) {
        ((AccessorInventoryScreen) screen).armorcosmetic$setXMouse(value);
    }

    public static void setYMouse(InventoryScreen screen, float value) {
        ((AccessorInventoryScreen) screen).armorcosmetic$setYMouse(value);
    }
}
