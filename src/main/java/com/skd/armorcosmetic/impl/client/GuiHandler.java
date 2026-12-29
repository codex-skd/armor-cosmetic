package com.skd.armorcosmetic.impl.client;

import com.google.common.collect.ImmutableSet;
import com.skd.armorcosmetic.impl.ModConfigs;
import com.skd.armorcosmetic.impl.client.gui.*;
import com.skd.armorcosmetic.impl.network.ModPayloads;
import com.skd.armorcosmetic.init.fabric.mixins.AccessorAbstractContainerScreen;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;

import java.util.Set;

public enum GuiHandler {

    INSTANCE;

    public static final Set<Integer> ButtonIds = ImmutableSet.of(76, 77);

    private int lastLeft;
    private boolean lastInventoryOpen;

    private void handleGuiDrawPre(Screen eventScreen, GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        if (eventScreen instanceof AbstractContainerScreen) {
            AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) eventScreen;
            AccessorAbstractContainerScreen accessor = (AccessorAbstractContainerScreen) screen;

            if (lastLeft != accessor.armorcosmetic$getLeftPos()) {
                int diffLeft = accessor.armorcosmetic$getLeftPos() - lastLeft;
                lastLeft = accessor.armorcosmetic$getLeftPos();
                screen.children().stream().filter(IShiftingWidget.class::isInstance).map(IShiftingWidget.class::cast).forEach(b -> b.shiftLeft(diffLeft));
            }
            if (eventScreen instanceof CreativeModeInventoryScreen) {
                boolean isInventoryOpen = ((CreativeModeInventoryScreen) eventScreen).isInventoryOpen();
                if (lastInventoryOpen != isInventoryOpen) {
                    lastInventoryOpen = isInventoryOpen;
                    screen.children().stream().filter(ICreativeInvWidget.class::isInstance).map(ICreativeInvWidget.class::cast).forEach(b -> b.onSelectedTabChanged(isInventoryOpen));
                }
            }
        }
    }

    private void handleGuiInitPost(Screen screen, int scaledWidth, int scaledHeight) {
        if (screen instanceof AbstractContainerScreen) {
            AbstractContainerScreen<?> containerScreen = (AbstractContainerScreen<?>) screen;
            AccessorAbstractContainerScreen accessor = (AccessorAbstractContainerScreen) containerScreen;

            lastLeft = screen instanceof CreativeModeInventoryScreen ? 0 : accessor.armorcosmetic$getLeftPos();
            lastInventoryOpen = true;

            ScreenEvents.beforeRender(screen).register(this::handleGuiDrawPre);
        }

        if (screen instanceof InventoryScreen || screen instanceof GuiCosArmorInventory) {
            AbstractContainerScreen<?> containerScreen = (AbstractContainerScreen<?>) screen;
            AccessorAbstractContainerScreen accessor = (AccessorAbstractContainerScreen) containerScreen;

            if (!ModConfigs.CosArmorGuiButton_Hidden.get()) {
                Screens.getButtons(screen).add(new GuiCosArmorButton(
                        accessor.armorcosmetic$getLeftPos() + ModConfigs.CosArmorGuiButton_Left.get(),
                        accessor.armorcosmetic$getTopPos() + ModConfigs.CosArmorGuiButton_Top.get(),
                        10, 10,
                        screen instanceof GuiCosArmorInventory ?
                                Component.translatable("cos.gui.buttonnormal") :
                                Component.translatable("cos.gui.buttoncos"),
                        screen instanceof GuiCosArmorInventory ?
                                Component.translatable("cos.gui.tooltip.buttonnormal") :
                                Component.translatable("cos.gui.tooltip.buttoncos"),
                        button -> {
                            if (screen instanceof GuiCosArmorInventory) {
                                ClientPayloadHandler.setMouse(((GuiCosArmorInventory) screen).oldMouseX, ((GuiCosArmorInventory) screen).oldMouseY);
                                ClientPlayNetworking.send(ModPayloads.CHANNEL_OPEN_NORMAL_INV, PacketByteBufs.empty());
                            } else {
                                ClientPlayNetworking.send(ModPayloads.CHANNEL_OPEN_COSARMOR_INV, PacketByteBufs.empty());
                            }
                        },
                        null));
            }
            if (!ModConfigs.CosArmorToggleButton_Hidden.get()) {
                Screens.getButtons(screen).add(new GuiCosArmorToggleButton(
                        accessor.armorcosmetic$getLeftPos() + ModConfigs.CosArmorToggleButton_Left.get(),
                        accessor.armorcosmetic$getTopPos() + ModConfigs.CosArmorToggleButton_Top.get(),
                        5, 5,
                        Component.empty(),
                        PlayerRenderHandler.Disabled ? 1 : 0,
                        button -> {
                            PlayerRenderHandler.Disabled = !PlayerRenderHandler.Disabled;
                            ((GuiCosArmorToggleButton) button).setState(PlayerRenderHandler.Disabled ? 1 : 0);
                        }, "cos.gui.tooltip.toggle.on", "cos.gui.tooltip.toggle.off"));
            }
        } else if (screen instanceof CreativeModeInventoryScreen) {
            AbstractContainerScreen<?> containerScreen = (AbstractContainerScreen<?>) screen;
            AccessorAbstractContainerScreen accessor = (AccessorAbstractContainerScreen) containerScreen;

            if (!ModConfigs.CosArmorCreativeGuiButton_Hidden.get()) {
                Screens.getButtons(screen).add(new GuiCosArmorButton(
                        /*screen.leftPos + */ModConfigs.CosArmorCreativeGuiButton_Left.get(),
                        accessor.armorcosmetic$getTopPos() + ModConfigs.CosArmorCreativeGuiButton_Top.get(),
                        10, 10,
                        Component.translatable("cos.gui.buttoncos"),
                        Component.translatable("cos.gui.tooltip.buttoncos"),
                        button -> {
                            ClientPlayNetworking.send(ModPayloads.CHANNEL_OPEN_COSARMOR_INV, PacketByteBufs.empty());
                        },
                        (button, isInventoryOpen) -> {
                            button.visible = isInventoryOpen;
                        }));
            }
        }
    }

    public void registerEvents() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> handleGuiInitPost(screen, scaledWidth, scaledHeight));
    }

}
