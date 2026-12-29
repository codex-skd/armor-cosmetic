package com.skd.armorcosmetic.impl.network;

import com.skd.armorcosmetic.ArmorCosmetic;
import com.skd.armorcosmetic.impl.InventoryManager;
import com.skd.armorcosmetic.impl.ModObjects;
import com.skd.armorcosmetic.impl.inventory.InventoryCosArmor;
import com.skd.armorcosmetic.impl.network.payload.*;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Consumer;

public class ModPayloads {

    public static final ResourceLocation CHANNEL_SYNC_SLOT = new ResourceLocation(ArmorCosmetic.MODID, "sync_slot");
    public static final ResourceLocation CHANNEL_SYNC_FLAG = new ResourceLocation(ArmorCosmetic.MODID, "sync_flag");
    public static final ResourceLocation CHANNEL_OPEN_NORMAL_INVENTORY_SCREEN = new ResourceLocation(ArmorCosmetic.MODID, "open_normal_inventory_screen");

    public static final ResourceLocation CHANNEL_OPEN_COSARMOR_INV = new ResourceLocation(ArmorCosmetic.MODID, "open_cosarmor_inv");
    public static final ResourceLocation CHANNEL_OPEN_NORMAL_INV = new ResourceLocation(ArmorCosmetic.MODID, "open_normal_inv");
    public static final ResourceLocation CHANNEL_SET_SKIN_TOGGLE = new ResourceLocation(ArmorCosmetic.MODID, "set_skin_toggle");
    public static final ResourceLocation CHANNEL_SET_FLAG = new ResourceLocation(ArmorCosmetic.MODID, "set_flag");

    private static final int MAX_IDENTIFIER_LENGTH = 256;
    private static final int MAX_HIDDEN_FLAGS = 256;

    /**
     * Sends a packet to a single player, encoding it into a fresh buffer.
     */
    public static void sendToPlayer(ServerPlayer player, ResourceLocation channel, Consumer<FriendlyByteBuf> writer) {
        ServerPlayNetworking.send(player, channel, write(writer));
    }

    /**
     * Sends a packet to every player currently connected to the server.
     */
    public static void sendToAllPlayers(ResourceLocation channel, Consumer<FriendlyByteBuf> writer) {
        MinecraftServer server = InventoryManager.getServer();
        if (server == null)
            return;
        for (ServerPlayer player : server.getPlayerList().getPlayers())
            sendToPlayer(player, channel, writer);
    }

    private static FriendlyByteBuf write(Consumer<FriendlyByteBuf> writer) {
        FriendlyByteBuf buffer = PacketByteBufs.create();
        writer.accept(buffer);
        return buffer;
    }

    public static void setupPayloads() {
        ServerPlayNetworking.registerGlobalReceiver(CHANNEL_OPEN_COSARMOR_INV, (server, player, handler, buffer, responseSender) -> {
            PayloadOpenCosArmorInventory.decode(buffer);
            server.execute(() -> player.openMenu(((InventoryManager) ModObjects.invMan).getCosArmorInventory(player.getUUID())));
        });

        ServerPlayNetworking.registerGlobalReceiver(CHANNEL_OPEN_NORMAL_INV, (server, player, handler, buffer, responseSender) -> {
            PayloadOpenNormalInventory.decode(buffer);
            server.execute(() -> {
                player.doCloseContainer();
                sendToPlayer(player, CHANNEL_OPEN_NORMAL_INVENTORY_SCREEN, b -> PayloadOpenNormalInventoryScreen.encode(new PayloadOpenNormalInventoryScreen(), b));
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(CHANNEL_SET_SKIN_TOGGLE, (server, player, handler, buffer, responseSender) -> {
            PayloadSetSkinArmor payload = PayloadSetSkinArmor.decode(buffer);
            server.execute(() -> {
                InventoryCosArmor inventory = ((InventoryManager) ModObjects.invMan).getCosArmorInventory(player.getUUID());
                if (payload.slot() >= 0 && payload.slot() < inventory.getSlots())
                    inventory.setSkinArmor(payload.slot(), payload.isSkinArmor());
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(CHANNEL_SET_FLAG, (server, player, handler, buffer, responseSender) -> {
            PayloadSetHiddenFlags payload = PayloadSetHiddenFlags.decode(buffer);
            server.execute(() -> {
                InventoryCosArmor inventory = ((InventoryManager) ModObjects.invMan).getCosArmorInventory(player.getUUID());
                if (isAllowed(payload, inventory))
                    inventory.setHidden(payload.modid(), payload.identifier(), payload.hidden());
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
