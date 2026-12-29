package com.skd.armorcosmetic.impl.client;

import com.google.common.collect.ImmutableSet;
import com.skd.armorcosmetic.impl.ModConfigs;
import com.skd.armorcosmetic.impl.ModObjects;
import com.skd.armorcosmetic.impl.client.gui.*;
import com.skd.armorcosmetic.impl.network.ModPayloads;
import com.skd.armorcosmetic.impl.network.payload.PayloadOpenCosArmorInventory;
import com.skd.armorcosmetic.impl.network.payload.PayloadOpenNormalInventory;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;

import java.util.Set;

public enum GuiHandler {

    INSTANCE;

    public static final Set<Integer> ButtonIds = ImmutableSet.of(76, 77);

    private int lastLeft;
    private boolean lastInventoryOpen;

    private void handleGuiDrawPre(ScreenEvent.Render.Pre event) {
        PendingTooltip.clear();

        if (event.getScreen() instanceof AbstractContainerScreen) {
            AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) event.getScreen();

            if (lastLeft != screen.getGuiLeft()) {
                int diffLeft = screen.getGuiLeft() - lastLeft;
                lastLeft = screen.getGuiLeft();
                screen.children().stream().filter(IShiftingWidget.class::isInstance).map(IShiftingWidget.class::cast).forEach(b -> b.shiftLeft(diffLeft));
            }
            if (event.getScreen() instanceof CreativeModeInventoryScreen) {
                boolean isInventoryOpen = ((CreativeModeInventoryScreen) event.getScreen()).getSelectedTab() == CreativeModeTab.TAB_INVENTORY.getId();
                if (lastInventoryOpen != isInventoryOpen) {
                    lastInventoryOpen = isInventoryOpen;
                    screen.children().stream().filter(ICreativeInvWidget.class::isInstance).map(ICreativeInvWidget.class::cast).forEach(b -> b.onSelectedTabChanged(isInventoryOpen));
                }
            }
        }
    }

    private void handleGuiDrawPost(ScreenEvent.Render.Post event) {
        // Forge draws the background layers with the mouse at Integer.MAX_VALUE: no tooltips for those
        if (event.getMouseX() != Integer.MAX_VALUE) {
            PendingTooltip.render(event.getScreen(), event.getPoseStack());
        }
        PendingTooltip.clear();
    }

    private void handleGuiInitPost(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof AbstractContainerScreen) {
            AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) event.getScreen();

            lastLeft = screen instanceof CreativeModeInventoryScreen ? 0 : screen.getGuiLeft();
            lastInventoryOpen = true;
        }

        if (event.getScreen() instanceof InventoryScreen || event.getScreen() instanceof GuiCosArmorInventory) {
            AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) event.getScreen();

            if (!ModConfigs.CosArmorGuiButton_Hidden.get()) {
                event.addListener(new GuiCosArmorButton(
                        screen.getGuiLeft() + ModConfigs.CosArmorGuiButton_Left.get()/* 65 */,
                        screen.getGuiTop() + ModConfigs.CosArmorGuiButton_Top.get()/* 67 */,
                        10, 10,
                        event.getScreen() instanceof GuiCosArmorInventory ?
                                Component.translatable("cos.gui.buttonnormal") :
                                Component.translatable("cos.gui.buttoncos"),
                        event.getScreen() instanceof GuiCosArmorInventory ?
                                Component.translatable("cos.gui.tooltip.buttonnormal") :
                                Component.translatable("cos.gui.tooltip.buttoncos"),
                        button -> {
                            if (screen instanceof GuiCosArmorInventory) {
                                ClientPayloadHandler.setMouse(((GuiCosArmorInventory) screen).oldMouseX, ((GuiCosArmorInventory) screen).oldMouseY);
                                ModPayloads.sendToServer(new PayloadOpenNormalInventory());
                            } else {
                                ModPayloads.sendToServer(new PayloadOpenCosArmorInventory());
                            }
                        },
                        null));
            }
            if (!ModConfigs.CosArmorToggleButton_Hidden.get()) {
                event.addListener(new GuiCosArmorToggleButton(
                        screen.getGuiLeft() + ModConfigs.CosArmorToggleButton_Left.get()/* 59 */,
                        screen.getGuiTop() + ModConfigs.CosArmorToggleButton_Top.get()/* 72 */,
                        5, 5,
                        Component.empty(),
                        PlayerRenderHandler.Disabled ? 1 : 0,
                        button -> {
                            PlayerRenderHandler.Disabled = !PlayerRenderHandler.Disabled;
                            ((GuiCosArmorToggleButton) button).setState(PlayerRenderHandler.Disabled ? 1 : 0);
                        }, "cos.gui.tooltip.toggle.on", "cos.gui.tooltip.toggle.off"));
            }
        } else if (event.getScreen() instanceof CreativeModeInventoryScreen) {
            AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) event.getScreen();

            if (!ModConfigs.CosArmorCreativeGuiButton_Hidden.get()) {
                event.addListener(new GuiCosArmorButton(
                        /*screen.leftPos + */ModConfigs.CosArmorCreativeGuiButton_Left.get()/* 95 */,
                        screen.getGuiTop() + ModConfigs.CosArmorCreativeGuiButton_Top.get()/* 38 */,
                        10, 10,
                        Component.translatable("cos.gui.buttoncos"),
                        Component.translatable("cos.gui.tooltip.buttoncos"),
                        button -> {
                            ModPayloads.sendToServer(new PayloadOpenCosArmorInventory());
                        },
                        (button, isInventoryOpen) -> {
                            button.visible = isInventoryOpen;
                        }));
            }
        }
    }

    public void registerEvents() {
        MinecraftForge.EVENT_BUS.addListener(this::handleGuiDrawPre);
        MinecraftForge.EVENT_BUS.addListener(this::handleGuiDrawPost);
        MinecraftForge.EVENT_BUS.addListener(this::handleGuiInitPost);
    }

    public void registerMenuScreens() {
        MenuScreens.register(ModObjects.getTypeContainerCosArmor(), GuiCosArmorInventory::new);
    }

}
