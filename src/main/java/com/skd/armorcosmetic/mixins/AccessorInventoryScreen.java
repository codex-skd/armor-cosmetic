package com.skd.armorcosmetic.mixins;

import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(InventoryScreen.class)
public interface AccessorInventoryScreen {

    @Accessor("xMouse")
    float armorcosmetic$getXMouse();

    @Accessor("xMouse")
    @Mutable
    void armorcosmetic$setXMouse(float xMouse);

    @Accessor("yMouse")
    float armorcosmetic$getYMouse();

    @Accessor("yMouse")
    @Mutable
    void armorcosmetic$setYMouse(float yMouse);
}
