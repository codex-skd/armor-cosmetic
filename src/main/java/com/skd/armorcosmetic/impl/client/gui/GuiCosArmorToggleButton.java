package com.skd.armorcosmetic.impl.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

public class GuiCosArmorToggleButton extends Button implements IShiftingWidget {

    private final Component state0Tooltip;
    private final Component state1Tooltip;
    private int state;

    public GuiCosArmorToggleButton(int x, int y, int width, int height, Component message, int initialState,
            String state0Key, String state1Key, Button.OnPress onPress) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        this.state0Tooltip = Component.translatable(state0Key);
        this.state1Tooltip = Component.translatable(state1Key);
        setState(initialState);
    }

    public void setState(int state) {
        this.state = state;
        setTooltip(Tooltip.create(state == 0 ? state0Tooltip : state1Tooltip));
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
