package com.skd.armorcosmetic.impl.network;

import com.skd.armorcosmetic.ArmorCosmetic;
import com.skd.armorcosmetic.impl.InventoryManager;
import com.skd.armorcosmetic.impl.ModObjects;
import com.skd.armorcosmetic.impl.client.ClientPayloadHandler;
import com.skd.armorcosmetic.impl.inventory.InventoryCosArmor;
import com.skd.armorcosmetic.impl.network.payload.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public class ModPayloads {

    public static final String VERSION = "5";

    private static final int MAX_IDENTIFIER_LENGTH = 256;
    private static final int MAX_HIDDEN_FLAGS = 256;

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ArmorCosmetic.MODID, "main"),
            () -> VERSION,
            VERSION::equals,
            VERSION::equals);

    public static void sendToPlayer(ServerPlayer player, Object payload) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), payload);
    }

    public static void sendToAllPlayers(Object payload) {
        CHANNEL.send(PacketDistributor.ALL.noArg(), payload);
    }

    public static void sendToServer(Object payload) {
        CHANNEL.send(PacketDistributor.SERVER.noArg(), payload);
    }

    public static void setupPayloads() {
        int id = 0;

        CHANNEL.registerMessage(id++, PayloadSyncCosArmor.class, PayloadSyncCosArmor::encode, PayloadSyncCosArmor::decode, (p, ctx) -> {
            ctx.get().enqueueWork(() -> {
                ModObjects.invMan.getCosArmorInventoryClient(p.uuid()).setStackInSlot(p.slot(), p.itemCosArmor());
                ModObjects.invMan.getCosArmorInventoryClient(p.uuid()).setSkinArmor(p.slot(), p.isSkinArmor());
            });
            ctx.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));

        CHANNEL.registerMessage(id++, PayloadSyncHiddenFlags.class, PayloadSyncHiddenFlags::encode, PayloadSyncHiddenFlags::decode, (p, ctx) -> {
            ctx.get().enqueueWork(() -> {
                if (InventoryManager.checkIdentifier(p.modid(), p.identifier()))
                    ModObjects.invMan.getCosArmorInventoryClient(p.uuid()).setHidden(p.modid(), p.identifier(), p.hidden());
            });
            ctx.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));

        CHANNEL.registerMessage(id++, PayloadOpenNormalInventoryScreen.class, PayloadOpenNormalInventoryScreen::encode, PayloadOpenNormalInventoryScreen::decode, (p, ctx) -> {
            ctx.get().enqueueWork(ClientPayloadHandler::openNormalInventory);
            ctx.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));

        CHANNEL.registerMessage(id++, PayloadSetSkinArmor.class, PayloadSetSkinArmor::encode, PayloadSetSkinArmor::decode, (p, ctx) -> {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player == null)
                    return;
                InventoryCosArmor inventory = ModObjects.invMan.getCosArmorInventory(player.getUUID());
                if (p.slot() >= 0 && p.slot() < inventory.getSlots())
                    inventory.setSkinArmor(p.slot(), p.isSkinArmor());
            });
            ctx.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_SERVER));

        CHANNEL.registerMessage(id++, PayloadOpenCosArmorInventory.class, PayloadOpenCosArmorInventory::encode, PayloadOpenCosArmorInventory::decode, (p, ctx) -> {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player != null)
                    player.openMenu(ModObjects.invMan.getCosArmorInventory(player.getUUID()));
            });
            ctx.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_SERVER));

        CHANNEL.registerMessage(id++, PayloadOpenNormalInventory.class, PayloadOpenNormalInventory::encode, PayloadOpenNormalInventory::decode, (p, ctx) -> {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player != null) {
                    player.doCloseContainer();
                    sendToPlayer(player, new PayloadOpenNormalInventoryScreen());
                }
            });
            ctx.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_SERVER));

        CHANNEL.registerMessage(id++, PayloadSetHiddenFlags.class, PayloadSetHiddenFlags::encode, PayloadSetHiddenFlags::decode, (p, ctx) -> {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player == null)
                    return;
                InventoryCosArmor inventory = ModObjects.invMan.getCosArmorInventory(player.getUUID());
                if (isAllowed(p, inventory))
                    inventory.setHidden(p.modid(), p.identifier(), p.hidden());
            });
            ctx.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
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
