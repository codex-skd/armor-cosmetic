package com.skd.armorcosmetic.mixins;

import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(InventoryScreen.class)
public interface AccessorInventoryScreen {

    @Accessor(value = "xMouse", remap = false)
    float getXMouse();

    @Accessor(value = "xMouse", remap = false)
    void setXMouse(float xMouse);

    @Accessor(value = "yMouse", remap = false)
    float getYMouse();

    @Accessor(value = "yMouse", remap = false)
    void setYMouse(float yMouse);
}
