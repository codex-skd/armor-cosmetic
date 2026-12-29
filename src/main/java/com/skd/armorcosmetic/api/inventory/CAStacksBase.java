package com.skd.armorcosmetic.api.inventory;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

public class CAStacksBase {

    protected static final Logger LOGGER = LogUtils.getLogger();
    protected final Map<String, Set<String>> hidden = new HashMap<>();
    protected NonNullList<ItemStack> stacks;
    protected boolean[] isSkinArmor;
    protected boolean loadErrors;

    public CAStacksBase() {
        this(4);
    }

    public CAStacksBase(int size) {
        this.stacks = NonNullList.withSize(size, ItemStack.EMPTY);
        this.isSkinArmor = new boolean[size];
    }

    public int getSlots() {
        return stacks.size();
    }

    public ItemStack getStackInSlot(int slot) {
        validateSlotIndex(slot);
        return stacks.get(slot);
    }

    public void setStackInSlot(int slot, ItemStack stack) {
        validateSlotIndex(slot);
        stacks.set(slot, stack);
        onContentsChanged(slot);
    }

    protected void validateSlotIndex(int slot) {
        if (slot < 0 || slot >= stacks.size()) {
            throw new RuntimeException("Slot " + slot + " not in valid range - [0," + stacks.size() + ")");
        }
    }

    protected void onContentsChanged(int slot) {
    }

    protected void onLoad() {
    }

    public boolean isSkinArmor(int slot) {
        validateSlotIndex(slot);
        return isSkinArmor[slot];
    }

    public void setSkinArmor(int slot, boolean value) {
        validateSlotIndex(slot);
        if (isSkinArmor[slot] == value) {
            return;
        }
        isSkinArmor[slot] = value;
        onContentsChanged(slot);
    }

    public boolean isHidden(String modid, String identifier) {
        return hidden.getOrDefault(modid, Collections.emptySet()).contains(identifier);
    }

    public boolean setHidden(String modid, String identifier, boolean hide) {
        if (hide) {
            return hidden.computeIfAbsent(modid, k -> new HashSet<>()).add(identifier);
        } else {
            return hidden.getOrDefault(modid, Collections.emptySet()).remove(identifier);
        }
    }

    public void forEachHidden(BiConsumer<String, String> consumer) {
        for (String modid : hidden.keySet()) {
            for (String identifier : hidden.get(modid)) {
                consumer.accept(modid, identifier);
            }
        }
    }

    public void setSize(int size) {
        this.stacks = NonNullList.withSize(size, ItemStack.EMPTY);
        this.isSkinArmor = new boolean[size];
    }

    public boolean hasLoadErrors() {
        return loadErrors;
    }

    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        ListTag items = new ListTag();
        for (int i = 0; i < stacks.size(); i++) {
            ItemStack stack = stacks.get(i);
            if (!stack.isEmpty() || isSkinArmor[i]) {
                CompoundTag tag = new CompoundTag();
                tag.putInt("Slot", i);
                if (!stack.isEmpty()) {
                    Tag stackTag = ItemStack.CODEC.encodeStart(provider.createSerializationContext(NbtOps.INSTANCE), stack).getOrThrow();
                    tag = (CompoundTag) stackTag;
                    tag.putInt("Slot", i);
                }
                if (isSkinArmor[i]) {
                    tag.putBoolean("isSkinArmor", true);
                }
                items.add(tag);
            }
        }
        CompoundTag result = new CompoundTag();
        result.put("Items", items);
        result.putInt("Size", stacks.size());
        String hiddenStr = hidden.entrySet().stream()
                .map(entry -> entry.getValue().stream()
                        .map(identifier -> entry.getKey() + ":" + identifier)
                        .collect(Collectors.joining("\0")))
                .collect(Collectors.joining("\0"));
        result.putString("Hidden", hiddenStr);
        return result;
    }

    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
        loadErrors = false;
        int size = nbt.getInt("Size").orElse(stacks.size());
        setSize(size);
        nbt.getList("Items").ifPresent(list -> {
            for (int i = 0; i < list.size(); i++) {
                list.getCompound(i).ifPresent(tag -> {
                    int slot = tag.getInt("Slot").orElse(-1);
                    if (slot < 0 || slot >= stacks.size()) {
                        loadErrors = true;
                        return;
                    }
                    if (tag.contains("id")) {
                        DataResult<ItemStack> result = ItemStack.CODEC.parse(provider.createSerializationContext(NbtOps.INSTANCE), tag);
                        if (result.error().isPresent()) {
                            loadErrors = true;
                        }
                        result.resultOrPartial(LOGGER::error).ifPresent(stack -> stacks.set(slot, stack));
                    }
                    tag.getBoolean("isSkinArmor").ifPresent(value -> isSkinArmor[slot] = value);
                });
            }
        });
        hidden.clear();
        nbt.getString("Hidden").ifPresent(str -> {
            Arrays.stream(str.split("\0")).forEach(entry -> {
                int idx = entry.indexOf(':');
                if (idx != -1) {
                    hidden.computeIfAbsent(entry.substring(0, idx), k -> new HashSet<>())
                            .add(entry.substring(idx + 1));
                }
            });
        });
        onLoad();
    }
}
