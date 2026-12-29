package com.skd.armorcosmetic.impl.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.skd.armorcosmetic.impl.client.gui.GuiCosArmorInventory;
import com.skd.armorcosmetic.impl.network.payload.PayloadOpenCosArmorInventory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public enum KeyHandler {

    INSTANCE;

    public KeyMapping keyOpenCosArmorInventory;

    private void handleClientTick(Minecraft mc) {
        if (!mc.isWindowActive())
            return;
        if (keyOpenCosArmorInventory.consumeClick() && !(mc.screen instanceof GuiCosArmorInventory))
            ClientPlayNetworking.send(new PayloadOpenCosArmorInventory());
    }

    public void registerEvents() {
        keyOpenCosArmorInventory = KeyBindingHelper.registerKeyBinding(new KeyMapping("cos.key.opencosarmorinventory", InputConstants.UNKNOWN.getValue(), "key.categories.inventory"));
        ClientTickEvents.START_CLIENT_TICK.register(this::handleClientTick);
    }

}
