package com.skd.armorcosmetic.impl.network.payload;

import com.skd.armorcosmetic.impl.inventory.InventoryCosArmor;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

public record PayloadSyncCosArmor(UUID uuid, int slot, boolean isSkinArmor,
                                  ItemStack itemCosArmor) {

    public PayloadSyncCosArmor(UUID uuid, InventoryCosArmor inventory, int slot) {
        this(
                uuid,
                slot,
                inventory.isSkinArmor(slot),
                inventory.getStackInSlot(slot)
        );
    }

    public static PayloadSyncCosArmor decode(FriendlyByteBuf buffer) {
        return new PayloadSyncCosArmor(
                new UUID(buffer.readLong(), buffer.readLong()),
                buffer.readByte(),
                buffer.readBoolean(),
                buffer.readItem()
        );
    }

    public static void encode(PayloadSyncCosArmor payload, FriendlyByteBuf buffer) {
        buffer.writeLong(payload.uuid().getMostSignificantBits());
        buffer.writeLong(payload.uuid().getLeastSignificantBits());
        buffer.writeByte(payload.slot());
        buffer.writeBoolean(payload.isSkinArmor());
        buffer.writeItem(payload.itemCosArmor());
    }

}
