package com.skd.armorcosmetic.impl.network;

import com.skd.armorcosmetic.ArmorCosmetic;
import com.skd.armorcosmetic.impl.ModObjects;
import com.skd.armorcosmetic.impl.client.ClientPayloadHandler;
import com.skd.armorcosmetic.impl.inventory.InventoryCosArmor;
import com.skd.armorcosmetic.impl.network.payload.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

public class ModPayloads {

    public static final String VERSION = "5";

    private static final int MAX_IDENTIFIER_LENGTH = 256;
    private static final int MAX_HIDDEN_FLAGS = 256;

    public static final SimpleChannel CHANNEL = ChannelBuilder
            .named(ArmorCosmetic.id("main").toString())
            .networkProtocolVersion(Integer.parseInt(VERSION))
            .simpleChannel();

    public static void sendToPlayer(ServerPlayer player, Object payload) {
        CHANNEL.send(payload, PacketDistributor.PLAYER.with(player));
    }

    public static void sendToAllPlayers(Object payload) {
        CHANNEL.send(payload, PacketDistributor.ALL.noArg());
    }

    public static void sendToServer(Object payload) {
        CHANNEL.send(payload, PacketDistributor.SERVER.noArg());
    }

    public static void setupPayloads() {
        CHANNEL.play().clientbound(clientbound -> {
            clientbound.addMain(PayloadSyncCosArmor.class, PayloadSyncCosArmor.STREAM_CODEC, (payload, context) -> {
                InventoryCosArmor inventory = ModObjects.invMan instanceof com.skd.armorcosmetic.impl.InventoryManager
                        ? ((com.skd.armorcosmetic.impl.InventoryManager) ModObjects.invMan).getCosArmorInventoryClient(payload.uuid())
                        : null;
                if (inventory != null) {
                    inventory.setStackInSlot(payload.slot(), payload.itemCosArmor());
                    inventory.setSkinArmor(payload.slot(), payload.isSkinArmor());
                }
            });

            clientbound.addMain(PayloadSyncHiddenFlags.class, PayloadSyncHiddenFlags.STREAM_CODEC, (payload, context) -> {
                InventoryCosArmor inventory = ModObjects.invMan instanceof com.skd.armorcosmetic.impl.InventoryManager
                        ? ((com.skd.armorcosmetic.impl.InventoryManager) ModObjects.invMan).getCosArmorInventoryClient(payload.uuid())
                        : null;
                if (inventory != null) {
                    inventory.setHidden(payload.modid(), payload.identifier(), payload.hidden());
                }
            });

            clientbound.addMain(PayloadOpenNormalInventoryScreen.class, PayloadOpenNormalInventoryScreen.STREAM_CODEC,
                    (payload, context) -> ClientPayloadHandler.openNormalInventory());
        });

        CHANNEL.play().serverbound(serverbound -> {
            serverbound.addMain(PayloadOpenCosArmorInventory.class, PayloadOpenCosArmorInventory.STREAM_CODEC, (payload, context) -> {
                if (context.getSender() instanceof ServerPlayer serverPlayer) {
                    InventoryCosArmor inventory = (InventoryCosArmor) ((com.skd.armorcosmetic.impl.InventoryManager) ModObjects.invMan).getCosArmorInventory(serverPlayer.getUUID());
                    serverPlayer.openMenu(inventory, buf -> buf.writeUUID(serverPlayer.getUUID()));
                }
            });

            serverbound.addMain(PayloadOpenNormalInventory.class, PayloadOpenNormalInventory.STREAM_CODEC, (payload, context) -> {
                if (context.getSender() instanceof ServerPlayer serverPlayer) {
                    serverPlayer.doCloseContainer();
                    CHANNEL.send(new PayloadOpenNormalInventoryScreen(), PacketDistributor.PLAYER.with(serverPlayer));
                }
            });

            serverbound.addMain(PayloadSetSkinArmor.class, PayloadSetSkinArmor.STREAM_CODEC, (payload, context) -> {
                if (context.getSender() instanceof ServerPlayer serverPlayer) {
                    InventoryCosArmor inventory = (InventoryCosArmor) ((com.skd.armorcosmetic.impl.InventoryManager) ModObjects.invMan).getCosArmorInventory(serverPlayer.getUUID());
                    int slot = payload.slot();
                    if (slot >= 0 && slot < inventory.getSlots()) {
                        inventory.setSkinArmor(slot, payload.isSkinArmor());
                    }
                }
            });

            serverbound.addMain(PayloadSetHiddenFlags.class, PayloadSetHiddenFlags.STREAM_CODEC, (payload, context) -> {
                if (context.getSender() instanceof ServerPlayer serverPlayer) {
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
