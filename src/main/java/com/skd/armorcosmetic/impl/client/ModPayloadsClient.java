package com.skd.armorcosmetic.impl.client;

import com.skd.armorcosmetic.impl.InventoryManager;
import com.skd.armorcosmetic.impl.ModObjects;
import com.skd.armorcosmetic.impl.inventory.InventoryCosArmor;
import com.skd.armorcosmetic.impl.network.payload.PayloadOpenNormalInventoryScreen;
import com.skd.armorcosmetic.impl.network.payload.PayloadSyncCosArmor;
import com.skd.armorcosmetic.impl.network.payload.PayloadSyncHiddenFlags;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class ModPayloadsClient {

    public static void registerClientReceivers() {
        ClientPlayNetworking.registerGlobalReceiver(PayloadSyncCosArmor.TYPE, (payload, context) -> {
            InventoryCosArmor inventory = ((InventoryManager) ModObjects.invMan).getCosArmorInventoryClient(payload.uuid());
            if (inventory != null) {
                inventory.setStackInSlot(payload.slot(), payload.itemCosArmor());
                inventory.setSkinArmor(payload.slot(), payload.isSkinArmor());
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(PayloadSyncHiddenFlags.TYPE, (payload, context) -> {
            InventoryCosArmor inventory = ((InventoryManager) ModObjects.invMan).getCosArmorInventoryClient(payload.uuid());
            if (inventory != null) {
                inventory.setHidden(payload.modid(), payload.identifier(), payload.hidden());
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(PayloadOpenNormalInventoryScreen.TYPE, (payload, context) -> ClientPayloadHandler.openNormalInventory());
    }
}
