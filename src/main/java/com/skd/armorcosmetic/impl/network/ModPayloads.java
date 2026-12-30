package com.skd.armorcosmetic.impl.network;

import com.skd.armorcosmetic.impl.InventoryManager;
import com.skd.armorcosmetic.impl.ModObjects;
import com.skd.armorcosmetic.impl.client.ClientPayloadHandler;
import com.skd.armorcosmetic.impl.inventory.InventoryCosArmor;
import com.skd.armorcosmetic.impl.network.payload.*;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class ModPayloads {

    private static final int MAX_IDENTIFIER_LENGTH = 256;
    private static final int MAX_HIDDEN_FLAGS = 256;

    public static void setupPayloads(PayloadRegistrar registrar) {
        registrar.playToClient(PayloadSyncCosArmor.TYPE, PayloadSyncCosArmor.STREAM_CODEC, (p, c) -> {
            c.enqueueWork(() -> {
                ModObjects.invMan.getCosArmorInventoryClient(p.uuid()).setStackInSlot(p.slot(), p.itemCosArmor());
                ModObjects.invMan.getCosArmorInventoryClient(p.uuid()).setSkinArmor(p.slot(), p.isSkinArmor());
            });
        }).playToServer(PayloadSetSkinArmor.TYPE, PayloadSetSkinArmor.STREAM_CODEC, (p, c) -> {
            c.enqueueWork(() -> {
                InventoryCosArmor inventory = ModObjects.invMan.getCosArmorInventory(c.player().getUUID());
                if (p.slot() >= 0 && p.slot() < inventory.getSlots()) {
                    inventory.setSkinArmor(p.slot(), p.isSkinArmor());
                }
            });
        }).playToServer(PayloadOpenCosArmorInventory.TYPE, PayloadOpenCosArmorInventory.STREAM_CODEC, (p, c) -> {
            c.enqueueWork(() -> {
                c.player().openMenu(ModObjects.invMan.getCosArmorInventory(c.player().getUUID()));
            });
        }).playToServer(PayloadOpenNormalInventory.TYPE, PayloadOpenNormalInventory.STREAM_CODEC, (p, c) -> {
            c.enqueueWork(() -> {
                ServerPlayer player = (ServerPlayer) c.player();
                player.doCloseContainer();
                PacketDistributor.sendToPlayer(player, new PayloadOpenNormalInventoryScreen());
            });
        }).playToClient(PayloadSyncHiddenFlags.TYPE, PayloadSyncHiddenFlags.STREAM_CODEC, (p, c) -> {
            c.enqueueWork(() -> {
                if (InventoryManager.checkIdentifier(p.modid(), p.identifier())) {
                    ModObjects.invMan.getCosArmorInventoryClient(p.uuid()).setHidden(p.modid(), p.identifier(), p.hidden());
                }
            });
        }).playToServer(PayloadSetHiddenFlags.TYPE, PayloadSetHiddenFlags.STREAM_CODEC, (p, c) -> {
            c.enqueueWork(() -> {
                InventoryCosArmor inventory = ModObjects.invMan.getCosArmorInventory(c.player().getUUID());
                if (isAllowed(p, inventory)) {
                    inventory.setHidden(p.modid(), p.identifier(), p.hidden());
                }
            });
        }).playToClient(PayloadOpenNormalInventoryScreen.TYPE, PayloadOpenNormalInventoryScreen.STREAM_CODEC, (p, c) -> {
            c.enqueueWork(ClientPayloadHandler::openNormalInventory);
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
