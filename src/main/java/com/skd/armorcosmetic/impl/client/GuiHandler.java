package com.skd.armorcosmetic.impl.client;

import com.skd.armorcosmetic.impl.ModConfigs;
import com.skd.armorcosmetic.impl.client.gui.GuiCosArmorButton;
import com.skd.armorcosmetic.impl.client.gui.GuiCosArmorInventory;
import com.skd.armorcosmetic.impl.client.gui.GuiCosArmorToggleButton;
import com.skd.armorcosmetic.impl.client.gui.ICreativeInvWidget;
import com.skd.armorcosmetic.impl.client.gui.IShiftingWidget;
import com.skd.armorcosmetic.impl.network.payload.PayloadOpenCosArmorInventory;
import com.skd.armorcosmetic.impl.network.payload.PayloadOpenNormalInventory;
import com.skd.armorcosmetic.mixins.AccessorAbstractContainerScreen;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;

public enum GuiHandler {
    INSTANCE;

    private int lastLeft;
    private boolean lastInventoryOpen;

    private void handleGuiDrawPre(Screen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tickProgress) {
        if (!(screen instanceof AbstractContainerScreen<?> containerScreen)) return;

        AccessorAbstractContainerScreen accessor = (AccessorAbstractContainerScreen) containerScreen;

        if (lastLeft != accessor.armorcosmetic$getLeftPos()) {
            int delta = accessor.armorcosmetic$getLeftPos() - lastLeft;
            lastLeft = accessor.armorcosmetic$getLeftPos();
            containerScreen.children().stream()
                    .filter(IShiftingWidget.class::isInstance)
                    .map(IShiftingWidget.class::cast)
                    .forEach(w -> w.shiftLeft(delta));
        }

        if (screen instanceof CreativeModeInventoryScreen creativeScreen) {
            boolean isInventoryOpen = creativeScreen.isInventoryOpen();
            if (lastInventoryOpen != isInventoryOpen) {
                lastInventoryOpen = isInventoryOpen;
                containerScreen.children().stream()
                        .filter(ICreativeInvWidget.class::isInstance)
                        .map(ICreativeInvWidget.class::cast)
                        .forEach(w -> w.onSelectedTabChanged(isInventoryOpen));
            }
        }
    }

    private void handleGuiInitPost(Minecraft client, Screen screen, int scaledWidth, int scaledHeight) {
        if (screen instanceof AbstractContainerScreen<?> containerScreen) {
            AccessorAbstractContainerScreen accessor = (AccessorAbstractContainerScreen) containerScreen;
            lastLeft = screen instanceof CreativeModeInventoryScreen ? 0 : accessor.armorcosmetic$getLeftPos();
            lastInventoryOpen = true;

            ScreenEvents.beforeExtract(screen).register(this::handleGuiDrawPre);
        }

        if (screen instanceof InventoryScreen || screen instanceof GuiCosArmorInventory) {
            AbstractContainerScreen<?> containerScreen = (AbstractContainerScreen<?>) screen;
            AccessorAbstractContainerScreen accessor = (AccessorAbstractContainerScreen) containerScreen;

            if (!ModConfigs.CosArmorGuiButton_Hidden.get()) {
                GuiCosArmorButton button = new GuiCosArmorButton(
                        accessor.armorcosmetic$getLeftPos() + ModConfigs.CosArmorGuiButton_Left.get(),
                        accessor.armorcosmetic$getTopPos() + ModConfigs.CosArmorGuiButton_Top.get(),
                        10, 10,
                        screen instanceof GuiCosArmorInventory ?
                                Component.translatable("cos.gui.buttonnormal") :
                                Component.translatable("cos.gui.buttoncos"),
                        screen instanceof GuiCosArmorInventory ?
                                Component.translatable("cos.gui.tooltip.buttonnormal") :
                                Component.translatable("cos.gui.tooltip.buttoncos"),
                        btn -> {
                            if (containerScreen instanceof GuiCosArmorInventory cosScreen) {
                                ClientPayloadHandler.setMouse(cosScreen.oldMouseX, cosScreen.oldMouseY);
                                ClientPlayNetworking.send(new PayloadOpenNormalInventory());
                            } else {
                                ClientPlayNetworking.send(new PayloadOpenCosArmorInventory());
                            }
                        },
                        null);
                Screens.getWidgets(screen).add(button);
            }
            if (!ModConfigs.CosArmorToggleButton_Hidden.get()) {
                GuiCosArmorToggleButton button = new GuiCosArmorToggleButton(
                        accessor.armorcosmetic$getLeftPos() + ModConfigs.CosArmorToggleButton_Left.get(),
                        accessor.armorcosmetic$getTopPos() + ModConfigs.CosArmorToggleButton_Top.get(),
                        5, 5,
                        Component.empty(),
                        PlayerRenderHandler.Disabled ? 1 : 0,
                        btn -> {
                            PlayerRenderHandler.Disabled = !PlayerRenderHandler.Disabled;
                            ((GuiCosArmorToggleButton) btn).setState(PlayerRenderHandler.Disabled ? 1 : 0);
                        }, "cos.gui.tooltip.toggle.on", "cos.gui.tooltip.toggle.off");
                Screens.getWidgets(screen).add(button);
            }
        } else if (screen instanceof CreativeModeInventoryScreen) {
            AbstractContainerScreen<?> containerScreen = (AbstractContainerScreen<?>) screen;
            AccessorAbstractContainerScreen accessor = (AccessorAbstractContainerScreen) containerScreen;

            if (!ModConfigs.CosArmorCreativeGuiButton_Hidden.get()) {
                Screens.getWidgets(screen).add(new GuiCosArmorButton(
                        ModConfigs.CosArmorCreativeGuiButton_Left.get(),
                        accessor.armorcosmetic$getTopPos() + ModConfigs.CosArmorCreativeGuiButton_Top.get(),
                        10, 10,
                        Component.translatable("cos.gui.buttoncos"),
                        Component.translatable("cos.gui.tooltip.buttoncos"),
                        button -> ClientPlayNetworking.send(new PayloadOpenCosArmorInventory()),
                        (button, isInventoryOpen) -> button.visible = isInventoryOpen));
            }
        }
    }

    public void registerEvents() {
        ScreenEvents.AFTER_INIT.register(this::handleGuiInitPost);
    }
}
