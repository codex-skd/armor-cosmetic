package com.skd.armorcosmetic.impl.network.payload;

import com.skd.armorcosmetic.impl.inventory.InventoryCosArmor;
import net.minecraft.network.FriendlyByteBuf;

import java.util.UUID;

public record PayloadSyncHiddenFlags(UUID uuid, String modid, String identifier,
                                     boolean hidden) {

    public PayloadSyncHiddenFlags(UUID uuid, InventoryCosArmor inventory, String modid, String identifier) {
        this(
                uuid,
                modid,
                identifier,
                inventory.isHidden(modid, identifier)
        );
    }

    public static PayloadSyncHiddenFlags decode(FriendlyByteBuf buffer) {
        return new PayloadSyncHiddenFlags(
                new UUID(buffer.readLong(), buffer.readLong()),
                buffer.readUtf(),
                buffer.readUtf(),
                buffer.readBoolean()
        );
    }

    public static void encode(PayloadSyncHiddenFlags payload, FriendlyByteBuf buffer) {
        buffer.writeLong(payload.uuid().getMostSignificantBits());
        buffer.writeLong(payload.uuid().getLeastSignificantBits());
        buffer.writeUtf(payload.modid());
        buffer.writeUtf(payload.identifier());
        buffer.writeBoolean(payload.hidden());
    }

}
