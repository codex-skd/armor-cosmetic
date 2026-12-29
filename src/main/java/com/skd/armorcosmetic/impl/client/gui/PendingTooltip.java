package com.skd.armorcosmetic.impl.client.gui;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Tooltip of the button rendered in the current frame. The screen draws its slots after its widgets, so the tooltip is
 * only drawn once the whole screen has been rendered.
 */
public final class PendingTooltip {

    private static Component text;
    private static int x;
    private static int y;
    private static boolean fromMouse;

    private PendingTooltip() {
    }

    /** A hovered button takes precedence over a keyboard focused one. */
    static void set(Component text, int x, int y, boolean fromMouse) {
        if (PendingTooltip.text != null && PendingTooltip.fromMouse && !fromMouse)
            return;
        PendingTooltip.text = text;
        PendingTooltip.x = x;
        PendingTooltip.y = y;
        PendingTooltip.fromMouse = fromMouse;
    }

    public static void render(Screen screen, PoseStack poseStack) {
        if (text != null)
            screen.renderTooltip(poseStack, Minecraft.getInstance().font.split(text, 170), x, y);
    }

    public static void clear() {
        text = null;
    }

}
