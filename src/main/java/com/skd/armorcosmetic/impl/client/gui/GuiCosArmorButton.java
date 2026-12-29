package com.skd.armorcosmetic.impl.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;

import java.util.function.BiConsumer;

public class GuiCosArmorButton extends Button implements IShiftingWidget, ICreativeInvWidget {

    private final Component tooltip;
    private final BiConsumer<GuiCosArmorButton, Boolean> onCreativeTabChanged;

    public GuiCosArmorButton(int x, int y, int width, int height, Component message, Component tooltip, Button.OnPress onPress, BiConsumer<GuiCosArmorButton, Boolean> onCreativeTabChanged) {
        super(x, y, width, height, message, onPress);
        this.tooltip = tooltip;
        this.onCreativeTabChanged = onCreativeTabChanged;
    }

    @Override
    public void renderButton(PoseStack poseStack, int mouseX, int mouseY, float partialTicks) {
        boolean state = isHoveredOrFocused();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, GuiCosArmorInventory.TEXTURE);
        RenderSystem.enableDepthTest();
        blit(poseStack, x, y, state ? 10 : 0, 166, 10, 10);
        if (state)
            PendingTooltip.set(tooltip, isHovered ? mouseX : x + width, isHovered ? mouseY : y + height, isHovered);
    }

    @Override
    public void shiftLeft(int diffLeft) {
        x += diffLeft;
    }

    @Override
    public void onSelectedTabChanged(boolean isInventoryOpen) {
        if (onCreativeTabChanged != null)
            onCreativeTabChanged.accept(this, isInventoryOpen);
    }
}
