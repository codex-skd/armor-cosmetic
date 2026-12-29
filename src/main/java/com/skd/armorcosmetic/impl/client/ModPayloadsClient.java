package com.skd.armorcosmetic.impl.client;

import com.skd.armorcosmetic.impl.InventoryManager;
import com.skd.armorcosmetic.impl.ModObjects;
import com.skd.armorcosmetic.impl.network.ModPayloads;
import com.skd.armorcosmetic.impl.network.payload.PayloadOpenNormalInventoryScreen;
import com.skd.armorcosmetic.impl.network.payload.PayloadSyncCosArmor;
import com.skd.armorcosmetic.impl.network.payload.PayloadSyncHiddenFlags;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class ModPayloadsClient {

    public static void registerClientReceivers() {
        ClientPlayNetworking.registerGlobalReceiver(ModPayloads.CHANNEL_SYNC_SLOT, (client, handler, buffer, responseSender) -> {
            PayloadSyncCosArmor payload = PayloadSyncCosArmor.decode(buffer);
            client.execute(() -> {
                ((InventoryManager) ModObjects.invMan).getCosArmorInventoryClient(payload.uuid()).setStackInSlot(payload.slot(), payload.itemCosArmor());
                ((InventoryManager) ModObjects.invMan).getCosArmorInventoryClient(payload.uuid()).setSkinArmor(payload.slot(), payload.isSkinArmor());
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(ModPayloads.CHANNEL_SYNC_FLAG, (client, handler, buffer, responseSender) -> {
            PayloadSyncHiddenFlags payload = PayloadSyncHiddenFlags.decode(buffer);
            client.execute(() -> {
                if (InventoryManager.checkIdentifier(payload.modid(), payload.identifier()))
                    ((InventoryManager) ModObjects.invMan).getCosArmorInventoryClient(payload.uuid()).setHidden(payload.modid(), payload.identifier(), payload.hidden());
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(ModPayloads.CHANNEL_OPEN_NORMAL_INVENTORY_SCREEN, (client, handler, buffer, responseSender) -> {
            PayloadOpenNormalInventoryScreen.decode(buffer);
            client.execute(ClientPayloadHandler::openNormalInventory);
        });
    }

}
