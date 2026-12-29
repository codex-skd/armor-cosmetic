package com.skd.armorcosmetic.impl.client;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.skd.armorcosmetic.impl.InventoryManager;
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

import java.util.ArrayDeque;
import java.util.Deque;

public enum PlayerRenderHandler {

    INSTANCE;

    private static final EquipmentSlot[] SLOTS = new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};

    public static boolean Disabled = false;

    public static boolean isDisabledFor(Player player) {
        return Disabled && Minecraft.getInstance().player != null
                && Minecraft.getInstance().player.getUUID().equals(player.getUUID());
    }

    private final LoadingCache<Object, Deque<Runnable>> cache = CacheBuilder.newBuilder().weakKeys().build(new CacheLoader<Object, Deque<Runnable>>() {
        @Override
        public Deque<Runnable> load(Object key) { return new ArrayDeque<>(); }
    });

    public void onPreRender(AbstractClientPlayer player) {
        Deque<Runnable> queue = cache.getUnchecked(player);
        restoreItems(queue);
        Inventory invPlayer = PlayerInventoryHelper.getPlayerInventory(player);
        for (EquipmentSlot slot : SLOTS) {
            PlayerInventoryHelper.getPlayerEquipmentSlotIndex(slot).ifPresent(index -> {
                ItemStack stack = invPlayer.getItem(index);
                queue.add(() -> invPlayer.setItem(index, stack));
            });
        }
        if (isDisabledFor(player)) return;
        InventoryCosArmor invCosArmor = ((InventoryManager) ModObjects.invMan).getCosArmorInventoryClient(player.getUUID());
        for (int i = 0; i < SLOTS.length; i++) {
            if (invCosArmor.isSkinArmor(i))
                PlayerInventoryHelper.getPlayerEquipmentSlotIndex(SLOTS[i]).ifPresent(index -> invPlayer.setItem(index, ItemStack.EMPTY));
            else {
                ItemStack stack = invCosArmor.getStackInSlot(i);
                if (!stack.isEmpty())
                    PlayerInventoryHelper.getPlayerEquipmentSlotIndex(SLOTS[i]).ifPresent(index -> invPlayer.setItem(index, stack));
            }
        }
    }

    public void onPostRender(AbstractClientPlayer player) {
        restoreItems(cache.getUnchecked(player));
    }

    // compatibility shims for old 1.21.5 names
    public void onExtractPlayerRenderState(AbstractClientPlayer player, Object state, float partialTicks) { onPreRender(player); }
    public void onFinishPlayerRenderState(AbstractClientPlayer player, Object state, float partialTicks) { onPostRender(player); }

    private void handleLoggedOut(ClientPacketListener listener, Minecraft client) { Disabled = false; }

    public void registerEvents() { ClientPlayConnectionEvents.DISCONNECT.register(this::handleLoggedOut); }

    private void restoreItems(Deque<Runnable> queue) {
        Runnable r;
        while ((r = queue.poll()) != null) {
            try { r.run(); } catch (Throwable e) { ModObjects.logger.error("Failed in restoring client player items", e); }
        }
    }
}
