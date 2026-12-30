package com.skd.armorcosmetic.impl.client;

import java.util.function.Consumer;

import com.mojang.blaze3d.platform.InputConstants;
import com.skd.armorcosmetic.impl.network.ModPayloads;
import com.skd.armorcosmetic.impl.network.payload.PayloadOpenCosArmorInventory;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.event.TickEvent;

public enum KeyHandler {
    INSTANCE;

    public KeyMapping keyOpenCosArmorInventory = new KeyMapping(
            "cos.key.opencosarmorinventory",
            InputConstants.UNKNOWN.getValue(),
            KeyMapping.Category.INVENTORY);

    private void handleClientTick(TickEvent.ClientTickEvent.Pre event) {
        if (keyOpenCosArmorInventory.consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.gui.screen() == null && mc.player != null) {
                ModPayloads.sendToServer(new PayloadOpenCosArmorInventory());
            }
        }
    }

    public void registerEvents() {
        TickEvent.ClientTickEvent.Pre.BUS.addListener(this::handleClientTick);
    }

    public void registerKeyMappings(Consumer<KeyMapping> consumer) {
        consumer.accept(keyOpenCosArmorInventory);
    }
}
