package com.skd.armorcosmetic.impl.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

public class GuiCosArmorToggleButton extends Button implements IShiftingWidget {

    private final String tooltipKey0;
    private final String tooltipKey1;
    private int state;

    public GuiCosArmorToggleButton(int x, int y, int width, int height, Component message, int initialState,
            Button.OnPress onPress, String tooltipKey0, String tooltipKey1) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        this.tooltipKey0 = tooltipKey0;
        this.tooltipKey1 = tooltipKey1;
        setState(initialState);
    }

    public void setState(int state) {
        this.state = state;
        setTooltip(Tooltip.create(Component.translatable(state == 0 ? tooltipKey0 : tooltipKey1)));
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, GuiCosArmorInventory.TEXTURE, getX(), getY(),
                0 + 5 * state, 176, 5, 5, 256, 256);
    }

    @Override
    public void shiftLeft(int amount) {
        setX(getX() + amount);
    }

}
