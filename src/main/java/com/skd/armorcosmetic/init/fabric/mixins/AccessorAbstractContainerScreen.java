package com.skd.armorcosmetic.init.fabric.mixins;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface AccessorAbstractContainerScreen {

    @Accessor("leftPos")
    int armorcosmetic$getLeftPos();

    @Accessor("topPos")
    int armorcosmetic$getTopPos();

}
