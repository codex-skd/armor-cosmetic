package com.skd.armorcosmetic.impl.network;

import com.skd.armorcosmetic.impl.InventoryManager;
import com.skd.armorcosmetic.impl.ModObjects;
import com.skd.armorcosmetic.impl.inventory.InventoryCosArmor;
import com.skd.armorcosmetic.impl.network.payload.*;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public class ModPayloads {

    public static final String VERSION = "5";

    private static final int MAX_IDENTIFIER_LENGTH = 256;
    private static final int MAX_HIDDEN_FLAGS = 256;

    public static void setupPayloads() {
        PayloadTypeRegistry.clientboundPlay().register(PayloadSyncCosArmor.TYPE, PayloadSyncCosArmor.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PayloadSyncHiddenFlags.TYPE, PayloadSyncHiddenFlags.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PayloadOpenNormalInventoryScreen.TYPE, PayloadOpenNormalInventoryScreen.STREAM_CODEC);

        PayloadTypeRegistry.serverboundPlay().register(PayloadOpenCosArmorInventory.TYPE, PayloadOpenCosArmorInventory.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(PayloadOpenNormalInventory.TYPE, PayloadOpenNormalInventory.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(PayloadSetSkinArmor.TYPE, PayloadSetSkinArmor.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(PayloadSetHiddenFlags.TYPE, PayloadSetHiddenFlags.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(PayloadOpenCosArmorInventory.TYPE, (payload, context) -> {
            ServerPlayer serverPlayer = context.player();
            InventoryCosArmor inventory = getCosArmorInventory(serverPlayer);
            serverPlayer.openMenu(inventory);
        });

        ServerPlayNetworking.registerGlobalReceiver(PayloadOpenNormalInventory.TYPE, (payload, context) -> {
            ServerPlayer serverPlayer = context.player();
            serverPlayer.doCloseContainer();
            ServerPlayNetworking.send(serverPlayer, new PayloadOpenNormalInventoryScreen());
        });

        ServerPlayNetworking.registerGlobalReceiver(PayloadSetSkinArmor.TYPE, (payload, context) -> {
            ServerPlayer serverPlayer = context.player();
            InventoryCosArmor inventory = getCosArmorInventory(serverPlayer);
            int slot = payload.slot();
            if (slot >= 0 && slot < inventory.getSlots()) {
                inventory.setSkinArmor(slot, payload.isSkinArmor());
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(PayloadSetHiddenFlags.TYPE, (payload, context) -> {
            ServerPlayer serverPlayer = context.player();
            InventoryCosArmor inventory = getCosArmorInventory(serverPlayer);
            if (isAllowed(payload, inventory)) {
                inventory.setHidden(payload.modid(), payload.identifier(), payload.hidden());
            }
        });
    }

    /**
     * Hidden flags are stored, saved and broadcast to every player, so a client may only add a bounded number of them.
     * Removing a flag is allowed even at the limit. The null character separates flags in the save file.
     */
    private static boolean isAllowed(PayloadSetHiddenFlags payload, InventoryCosArmor inventory) {
        String identifier = payload.identifier();
        if (identifier.length() > MAX_IDENTIFIER_LENGTH || identifier.indexOf('\0') >= 0
                || !InventoryManager.checkIdentifier(payload.modid(), identifier)) {
            return false;
        }
        if (!payload.hidden()) {
            return true;
        }
        int[] count = {0};
        inventory.forEachHidden((modid, id) -> count[0]++);
        return count[0] < MAX_HIDDEN_FLAGS;
    }

    private static InventoryCosArmor getCosArmorInventory(ServerPlayer serverPlayer) {
        return (InventoryCosArmor) ((InventoryManager) ModObjects.invMan).getCosArmorInventory(serverPlayer.getUUID());
    }
}
