package com.skd.armorcosmetic.impl.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;

public class GuiCosArmorToggleButton extends Button implements IShiftingWidget {

    private final String tooltipKey0;
    private final String tooltipKey1;
    private int state;

    public GuiCosArmorToggleButton(int x, int y, int width, int height, Component message, int initialState, Button.OnPress onPress, String tooltipKey0, String tooltipKey1) {
        super(x, y, width, height, message, onPress);
        state = initialState;
        this.tooltipKey0 = tooltipKey0;
        this.tooltipKey1 = tooltipKey1;
    }

    public void setState(int state) {
        this.state = state;
    }

    @Override
    public void renderButton(PoseStack poseStack, int mouseX, int mouseY, float partialTicks) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, GuiCosArmorInventory.TEXTURE);
        RenderSystem.enableDepthTest();
        blit(poseStack, x, y, 0 + 5 * state, 176, 5, 5);
        if (isHoveredOrFocused())
            PendingTooltip.set(Component.translatable(state == 0 ? tooltipKey0 : tooltipKey1), isHovered ? mouseX : x + width, isHovered ? mouseY : y + height, isHovered);
    }

    @Override
    public void shiftLeft(int diffLeft) {
        x += diffLeft;
    }

}
