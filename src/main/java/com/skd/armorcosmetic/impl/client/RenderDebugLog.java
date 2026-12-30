package com.skd.armorcosmetic.impl.client;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.skd.armorcosmetic.impl.InventoryManager;
import com.skd.armorcosmetic.impl.ModConfigs;
import com.skd.armorcosmetic.impl.ModObjects;
import com.skd.armorcosmetic.impl.inventory.InventoryCosArmor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;

/**
 * Opt-in diagnostics for the local player's armor. Follows each slot from the toggle to the armor layer and
 * only writes a line when something changes. Read-only: it never alters what is rendered.
 */
public final class RenderDebugLog {

    private static final String PREFIX = "[Armor debug] ";
    private static final int MAX_LINES = 2000;
    private static final String[] SLOT_NAMES = {"feet", "legs", "chest", "head"};
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD
    };

    private static final Map<String, String> lastLines = new HashMap<>();
    private static WeakReference<EntityRenderState> inventoryState = new WeakReference<>(null);
    private static int lines;
    private static String wornArmor = "";
    private static StringBuilder drawnPieces;
    private static String drawnContext;

    private RenderDebugLog() {
    }

    public static boolean isEnabled() {
        return ModConfigs.CosArmorDebugLog.get();
    }

    private static boolean isLocalPlayer(UUID uuid) {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.player.getUUID().equals(uuid);
    }

    public static void onToggleClicked(int slot, boolean hidden) {
        if (!isEnabled()) return;
        write("dot clicked: " + SLOT_NAMES[slot] + " -> " + (hidden ? "HIDE" : "SHOW") + " (sent to server)");
    }

    public static void onServerSync(UUID uuid, int slot, boolean hidden, ItemStack cosmetic) {
        if (!isEnabled() || !isLocalPlayer(uuid) || slot < 0 || slot >= SLOT_NAMES.length) return;
        write("server says: " + SLOT_NAMES[slot] + "=" + (hidden ? "HIDE" : "SHOW") + " cosmetic=" + describe(cosmetic));
    }

    /** Called before the cosmetic swap, while the player still wears the real armor. */
    public static void beforeSwap(AbstractClientPlayer player) {
        if (!isEnabled() || !isLocalPlayer(player.getUUID())) return;
        StringBuilder real = new StringBuilder();
        for (int i = SLOTS.length - 1; i >= 0; i--) {
            real.append(' ').append(SLOT_NAMES[i]).append('=').append(describe(player.getItemBySlot(SLOTS[i])));
        }
        wornArmor = real.toString();
    }

    /** Called once the render state holds the armor that is about to be drawn. */
    public static void afterExtract(AbstractClientPlayer player, EntityRenderState state, boolean inventory) {
        if (!isEnabled() || !isLocalPlayer(player.getUUID())) return;
        if (inventory) {
            inventoryState = new WeakReference<>(state);
        }
        String context = inventory ? "inventory" : "world";
        InventoryCosArmor cosmetics = ((InventoryManager) ModObjects.invMan).getCosArmorInventoryClient(player.getUUID());
        StringBuilder client = new StringBuilder("global toggle=" + (PlayerRenderHandler.Disabled ? "REAL ARMOR ONLY" : "normal"));
        for (int i = SLOTS.length - 1; i >= 0; i--) {
            client.append(' ').append(SLOT_NAMES[i]).append('=').append(cosmetics.isSkinArmor(i) ? "HIDE" : "SHOW")
                    .append('/').append(describe(cosmetics.getStackInSlot(i)));
        }
        writeIfChanged("client", "client has: " + client);
        writeIfChanged("worn", "real armor:" + wornArmor);
        writeIfChanged("state-" + context, context + " render state: " + describeState(state));
    }

    public static void beginArmorLayer(HumanoidRenderState state) {
        drawnPieces = null;
        if (!isEnabled() || !(state instanceof AvatarRenderState avatar)) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || avatar.id != mc.player.getId()) return;
        drawnContext = inventoryState.get() == state ? "inventory" : "world";
        drawnPieces = new StringBuilder();
    }

    public static void onLayerDrawn(String layerType, String asset, ItemStack stack, int layerCount) {
        if (drawnPieces == null) return;
        drawnPieces.append(' ').append(describe(stack)).append('[').append(layerType).append(", textures=")
                .append(layerCount).append(", asset=").append(asset).append(']');
    }

    public static void endArmorLayer(HumanoidRenderState state) {
        if (drawnPieces == null) return;
        String drawn = drawnPieces.isEmpty() ? " nothing" : drawnPieces.toString();
        drawnPieces = null;
        writeIfChanged("layer-" + drawnContext, drawnContext + " armor layer: received " + describeState(state)
                + " | invisible=" + state.isInvisible + " | drew" + drawn);
    }

    public static void reset() {
        lastLines.clear();
        lines = 0;
        drawnPieces = null;
    }

    private static String describeState(EntityRenderState state) {
        if (!(state instanceof HumanoidRenderState humanoid)) {
            return state.getClass().getName();
        }
        return "head=" + describe(humanoid.headEquipment) + " chest=" + describe(humanoid.chestEquipment)
                + " legs=" + describe(humanoid.legsEquipment) + " feet=" + describe(humanoid.feetEquipment);
    }

    private static String describe(ItemStack stack) {
        if (stack.isEmpty()) return "empty";
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null) return id + "(not equippable)";
        return id + "(" + equippable.slot().getName() + ","
                + equippable.assetId().map(key -> key.identifier().toString()).orElse("no asset") + ")";
    }

    private static void writeIfChanged(String key, String line) {
        if (!line.equals(lastLines.put(key, line))) {
            write(line);
        }
    }

    private static void write(String line) {
        if (lines > MAX_LINES) return;
        ModObjects.logger.info(PREFIX + "{}", lines == MAX_LINES ? "line limit reached, rejoin the world to continue" : line);
        lines++;
    }
}
