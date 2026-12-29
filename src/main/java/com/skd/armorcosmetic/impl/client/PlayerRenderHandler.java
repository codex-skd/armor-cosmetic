package com.skd.armorcosmetic.impl.client;

import java.util.ArrayDeque;
import java.util.Deque;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.skd.armorcosmetic.impl.ModObjects;
import com.skd.armorcosmetic.impl.inventory.InventoryCosArmor;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public enum PlayerRenderHandler {
    INSTANCE;

    private static final EquipmentSlot[] SLOTS = new EquipmentSlot[]{
            EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD
    };
    public static boolean Disabled = false;

    public static boolean isDisabledFor(Player player) {
        return Disabled && Minecraft.getInstance().player != null
                && Minecraft.getInstance().player.getUUID().equals(player.getUUID());
    }

    private final LoadingCache<Object, Deque<Runnable>> cache = CacheBuilder.newBuilder()
            .weakKeys()
            .build(new CacheLoader<>() {
                @Override
                public Deque<Runnable> load(Object key) {
                    return new ArrayDeque<>();
                }
            });

    public void onExtractPlayerRenderState(AbstractClientPlayer player) {
        Deque<Runnable> restores = cache.getUnchecked(player);
        restoreItems(restores);

        Inventory playerInventory = PlayerInventoryHelper.getPlayerInventory(player);

        for (EquipmentSlot slot : SLOTS) {
            PlayerInventoryHelper.getPlayerEquipmentSlotIndex(slot).ifPresent(slotIndex -> {
                ItemStack original = playerInventory.getItem(slotIndex).copy();
                restores.add(() -> playerInventory.setItem(slotIndex, original));
            });
        }

        if (isDisabledFor(player)) return;

        InventoryCosArmor cosInventory = (InventoryCosArmor) ((com.skd.armorcosmetic.impl.InventoryManager) ModObjects.invMan)
                .getCosArmorInventoryClient(player.getUUID());

        for (int i = 0; i < SLOTS.length; i++) {
            final int slot = i;
            PlayerInventoryHelper.getPlayerEquipmentSlotIndex(SLOTS[slot]).ifPresent(slotIndex -> {
                if (cosInventory.isSkinArmor(slot)) {
                    playerInventory.setItem(slotIndex, ItemStack.EMPTY);
                } else {
                    ItemStack stack = cosInventory.getStackInSlot(slot).copy();
                    if (!stack.isEmpty()) {
                        playerInventory.setItem(slotIndex, stack);
                    }
                }
            });
        }
    }

    public void onFinishPlayerRenderState(AbstractClientPlayer player) {
        restoreItems(cache.getUnchecked(player));
    }

    private void handleLoggedOut(ClientPacketListener listener, Minecraft client) {
        Disabled = false;
    }

    public void registerEvents() {
        ClientPlayConnectionEvents.DISCONNECT.register(this::handleLoggedOut);
    }

    private void restoreItems(Deque<Runnable> restores) {
        Runnable r;
        while ((r = restores.poll()) != null) {
            try {
                r.run();
            } catch (Throwable t) {
                ModObjects.logger.error("Failed in restoring client player items", t);
            }
        }
    }
}
