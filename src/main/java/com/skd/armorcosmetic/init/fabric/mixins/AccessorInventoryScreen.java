package com.skd.armorcosmetic.init.fabric.mixins;

import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(InventoryScreen.class)
public interface AccessorInventoryScreen {

    @Accessor("xMouse")
    float armorcosmetic$getXMouse();

    @Accessor("yMouse")
    float armorcosmetic$getYMouse();

    @Mutable
    @Accessor("xMouse")
    void armorcosmetic$setXMouse(float xMouse);

    @Mutable
    @Accessor("yMouse")
    void armorcosmetic$setYMouse(float yMouse);

}
