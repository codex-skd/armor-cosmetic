package com.skd.armorcosmetic.impl.network;

import com.skd.armorcosmetic.impl.ModObjects;
import com.skd.armorcosmetic.impl.client.ClientPayloadHandler;
import com.skd.armorcosmetic.impl.client.RenderDebugLog;
import com.skd.armorcosmetic.impl.inventory.InventoryCosArmor;
import com.skd.armorcosmetic.impl.network.payload.*;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class ModPayloads {

    public static final String VERSION = "5";

    private static final int MAX_IDENTIFIER_LENGTH = 256;
    private static final int MAX_HIDDEN_FLAGS = 256;

    public static void setupPayloads(PayloadRegistrar registrar) {
        registrar.playToClient(PayloadSyncCosArmor.TYPE, PayloadSyncCosArmor.STREAM_CODEC, (payload, context) -> {
            context.enqueueWork(() -> {
                RenderDebugLog.onServerSync(payload.uuid(), payload.slot(), payload.isSkinArmor(), payload.itemCosArmor());
                InventoryCosArmor inventory = ModObjects.invMan instanceof com.skd.armorcosmetic.impl.InventoryManager
                        ? ((com.skd.armorcosmetic.impl.InventoryManager) ModObjects.invMan).getCosArmorInventoryClient(payload.uuid())
                        : null;
                if (inventory != null) {
                    inventory.setStackInSlot(payload.slot(), payload.itemCosArmor());
                    inventory.setSkinArmor(payload.slot(), payload.isSkinArmor());
                }
            });
        });

        registrar.playToClient(PayloadSyncHiddenFlags.TYPE, PayloadSyncHiddenFlags.STREAM_CODEC, (payload, context) -> {
            context.enqueueWork(() -> {
                InventoryCosArmor inventory = ModObjects.invMan instanceof com.skd.armorcosmetic.impl.InventoryManager
                        ? ((com.skd.armorcosmetic.impl.InventoryManager) ModObjects.invMan).getCosArmorInventoryClient(payload.uuid())
                        : null;
                if (inventory != null) {
                    inventory.setHidden(payload.modid(), payload.identifier(), payload.hidden());
                }
            });
        });

        registrar.playToClient(PayloadOpenNormalInventoryScreen.TYPE, PayloadOpenNormalInventoryScreen.STREAM_CODEC, (payload, context) -> {
            context.enqueueWork(() -> ClientPayloadHandler.openNormalInventory());
        });

        registrar.playToServer(PayloadOpenCosArmorInventory.TYPE, PayloadOpenCosArmorInventory.STREAM_CODEC, (payload, context) -> {
            context.enqueueWork(() -> {
                if (context.player() instanceof ServerPlayer serverPlayer) {
                    InventoryCosArmor inventory = (InventoryCosArmor) ((com.skd.armorcosmetic.impl.InventoryManager) ModObjects.invMan).getCosArmorInventory(serverPlayer.getUUID());
                    serverPlayer.openMenu(inventory, buf -> buf.writeUUID(serverPlayer.getUUID()));
                }
            });
        });

        registrar.playToServer(PayloadOpenNormalInventory.TYPE, PayloadOpenNormalInventory.STREAM_CODEC, (payload, context) -> {
            context.enqueueWork(() -> {
                if (context.player() instanceof ServerPlayer serverPlayer) {
                    serverPlayer.doCloseContainer();
                    PacketDistributor.sendToPlayer(serverPlayer, new PayloadOpenNormalInventoryScreen());
                }
            });
        });

        registrar.playToServer(PayloadSetSkinArmor.TYPE, PayloadSetSkinArmor.STREAM_CODEC, (payload, context) -> {
            context.enqueueWork(() -> {
                if (context.player() instanceof ServerPlayer serverPlayer) {
                    InventoryCosArmor inventory = (InventoryCosArmor) ((com.skd.armorcosmetic.impl.InventoryManager) ModObjects.invMan).getCosArmorInventory(serverPlayer.getUUID());
                    int slot = payload.slot();
                    if (slot >= 0 && slot < inventory.getSlots()) {
                        inventory.setSkinArmor(slot, payload.isSkinArmor());
                    }
                }
            });
        });

        registrar.playToServer(PayloadSetHiddenFlags.TYPE, PayloadSetHiddenFlags.STREAM_CODEC, (payload, context) -> {
            context.enqueueWork(() -> {
                if (context.player() instanceof ServerPlayer serverPlayer) {
                    InventoryCosArmor inventory = (InventoryCosArmor) ((com.skd.armorcosmetic.impl.InventoryManager) ModObjects.invMan).getCosArmorInventory(serverPlayer.getUUID());
                    if (isAllowed(payload, inventory)) {
                        inventory.setHidden(payload.modid(), payload.identifier(), payload.hidden());
                    }
                }
            });
        });
    }

    /**
     * Hidden flags are stored, saved and broadcast to every player, so a client may only add a bounded number of them.
     * Removing a flag is allowed even at the limit. The null character separates flags in the save file.
     */
    private static boolean isAllowed(PayloadSetHiddenFlags payload, InventoryCosArmor inventory) {
        String identifier = payload.identifier();
        if (identifier.length() > MAX_IDENTIFIER_LENGTH || identifier.indexOf('\0') >= 0
                || !com.skd.armorcosmetic.impl.InventoryManager.checkIdentifier(payload.modid(), identifier)) {
            return false;
        }
        if (!payload.hidden()) {
            return true;
        }
        int[] count = {0};
        inventory.forEachHidden((modid, id) -> count[0]++);
        return count[0] < MAX_HIDDEN_FLAGS;
    }
}
