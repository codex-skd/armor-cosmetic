package com.skd.armorcosmetic.impl.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

public class GuiCosArmorToggleButton extends Button implements IShiftingWidget {

    private final String state0Key;
    private final String state1Key;
    private int state;

    public GuiCosArmorToggleButton(int x, int y, int width, int height, Component message, int initialState,
            String state0Key, String state1Key, Button.OnPress onPress) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        this.state0Key = state0Key;
        this.state1Key = state1Key;
        this.setState(initialState);
    }

    public void setState(int state) {
        this.state = state;
        this.setTooltip(Tooltip.create(Component.translatable(state == 0 ? state0Key : state1Key)));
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
