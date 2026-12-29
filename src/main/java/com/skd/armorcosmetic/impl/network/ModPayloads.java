package com.skd.armorcosmetic.impl.network;

import com.skd.armorcosmetic.ArmorCosmetic;
import com.skd.armorcosmetic.impl.InventoryManager;
import com.skd.armorcosmetic.impl.ModObjects;
import com.skd.armorcosmetic.impl.client.ClientPayloadHandler;
import com.skd.armorcosmetic.impl.inventory.InventoryCosArmor;
import com.skd.armorcosmetic.impl.network.payload.*;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkProtocol;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

public class ModPayloads {

    public static final String VERSION = "5";

    private static final int MAX_IDENTIFIER_LENGTH = 256;
    private static final int MAX_HIDDEN_FLAGS = 256;

    public static final SimpleChannel CHANNEL = ChannelBuilder
            .named(ArmorCosmetic.MODID + ":main")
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
        CHANNEL.messageBuilder(PayloadSyncCosArmor.class, NetworkProtocol.PLAY)
                .codec(PayloadSyncCosArmor.STREAM_CODEC)
                .direction(PacketFlow.CLIENTBOUND)
                .consumerMainThread((p, ctx) -> {
                    ModObjects.invMan.getCosArmorInventoryClient(p.uuid()).setStackInSlot(p.slot(), p.itemCosArmor());
                    ModObjects.invMan.getCosArmorInventoryClient(p.uuid()).setSkinArmor(p.slot(), p.isSkinArmor());
                })
                .add();

        CHANNEL.messageBuilder(PayloadSyncHiddenFlags.class)
                .codec(PayloadSyncHiddenFlags.STREAM_CODEC)
                .direction(PacketFlow.CLIENTBOUND)
                .consumerMainThread((p, ctx) -> {
                    if (InventoryManager.checkIdentifier(p.modid(), p.identifier()))
                        ModObjects.invMan.getCosArmorInventoryClient(p.uuid()).setHidden(p.modid(), p.identifier(), p.hidden());
                })
                .add();

        CHANNEL.messageBuilder(PayloadOpenNormalInventoryScreen.class)
                .codec(PayloadOpenNormalInventoryScreen.STREAM_CODEC)
                .direction(PacketFlow.CLIENTBOUND)
                .consumerMainThread((p, ctx) -> ClientPayloadHandler.openNormalInventory())
                .add();

        CHANNEL.messageBuilder(PayloadSetSkinArmor.class)
                .codec(PayloadSetSkinArmor.STREAM_CODEC)
                .direction(PacketFlow.SERVERBOUND)
                .consumerMainThread((p, ctx) -> {
                    ServerPlayer player = ctx.getSender();
                    if (player == null)
                        return;
                    InventoryCosArmor inventory = ModObjects.invMan.getCosArmorInventory(player.getUUID());
                    if (p.slot() >= 0 && p.slot() < inventory.getSlots())
                        inventory.setSkinArmor(p.slot(), p.isSkinArmor());
                })
                .add();

        CHANNEL.messageBuilder(PayloadOpenCosArmorInventory.class)
                .codec(PayloadOpenCosArmorInventory.STREAM_CODEC)
                .direction(PacketFlow.SERVERBOUND)
                .consumerMainThread((p, ctx) -> {
                    ServerPlayer player = ctx.getSender();
                    if (player != null)
                        player.openMenu(ModObjects.invMan.getCosArmorInventory(player.getUUID()));
                })
                .add();

        CHANNEL.messageBuilder(PayloadOpenNormalInventory.class)
                .codec(PayloadOpenNormalInventory.STREAM_CODEC)
                .direction(PacketFlow.SERVERBOUND)
                .consumerMainThread((p, ctx) -> {
                    ServerPlayer player = ctx.getSender();
                    if (player != null) {
                        player.doCloseContainer();
                        sendToPlayer(player, new PayloadOpenNormalInventoryScreen());
                    }
                })
                .add();

        CHANNEL.messageBuilder(PayloadSetHiddenFlags.class)
                .codec(PayloadSetHiddenFlags.STREAM_CODEC)
                .direction(PacketFlow.SERVERBOUND)
                .consumerMainThread((p, ctx) -> {
                    ServerPlayer player = ctx.getSender();
                    if (player == null)
                        return;
                    InventoryCosArmor inventory = ModObjects.invMan.getCosArmorInventory(player.getUUID());
                    if (isAllowed(p, inventory))
                        inventory.setHidden(p.modid(), p.identifier(), p.hidden());
                })
                .add();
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

}
