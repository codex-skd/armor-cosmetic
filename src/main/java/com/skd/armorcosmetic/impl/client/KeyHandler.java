package com.skd.armorcosmetic.impl.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.skd.armorcosmetic.impl.client.gui.GuiCosArmorInventory;
import com.skd.armorcosmetic.impl.network.ModPayloads;
import com.skd.armorcosmetic.impl.network.payload.PayloadOpenCosArmorInventory;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

import java.util.function.Consumer;

public enum KeyHandler {

    INSTANCE;

    public KeyMapping keyOpenCosArmorInventory = new KeyMapping("cos.key.opencosarmorinventory", InputConstants.UNKNOWN.getValue(), "key.categories.inventory");

    private void handleClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START)
            return;
        Minecraft mc = Minecraft.getInstance();
        if (!mc.isWindowActive())
            return;
        if (keyOpenCosArmorInventory.consumeClick() && !(mc.screen instanceof GuiCosArmorInventory))
            ModPayloads.sendToServer(new PayloadOpenCosArmorInventory());
    }

    public void registerEvents() {
        MinecraftForge.EVENT_BUS.addListener(this::handleClientTick);
    }

    public void registerKeyMappings(Consumer<KeyMapping> register) {
        register.accept(keyOpenCosArmorInventory);
    }

}
