package com.skd.armorcosmetic.impl.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.skd.armorcosmetic.impl.network.payload.PayloadOpenCosArmorInventory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public enum KeyHandler {
    INSTANCE;

    public KeyMapping keyOpenCosArmorInventory;

    private void handleClientTick(Minecraft client) {
        if (keyOpenCosArmorInventory.consumeClick()) {
            if (client.gui.screen() == null && client.player != null) {
                ClientPlayNetworking.send(new PayloadOpenCosArmorInventory());
            }
        }
    }

    public void registerEvents() {
        if (keyOpenCosArmorInventory == null) {
            keyOpenCosArmorInventory = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                    "cos.key.opencosarmorinventory",
                    InputConstants.UNKNOWN.getValue(),
                    KeyMapping.Category.INVENTORY));
        }
        ClientTickEvents.START_CLIENT_TICK.register(this::handleClientTick);
    }
}
