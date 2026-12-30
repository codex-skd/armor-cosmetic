package com.skd.armorcosmetic.mixins;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface AccessorAbstractContainerScreen {

    @Accessor(value = "leftPos", remap = false)
    int getLeftPos();

    @Accessor(value = "topPos", remap = false)
    int getTopPos();
}
