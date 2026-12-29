package com.skd.armorcosmetic.impl.network.payload;

import net.minecraft.network.FriendlyByteBuf;

public record PayloadSetSkinArmor(int slot, boolean isSkinArmor) {

    public static PayloadSetSkinArmor decode(FriendlyByteBuf buffer) {
        return new PayloadSetSkinArmor(
                buffer.readByte(),
                buffer.readBoolean()
        );
    }

    public static void encode(PayloadSetSkinArmor payload, FriendlyByteBuf buffer) {
        buffer.writeByte(payload.slot());
        buffer.writeBoolean(payload.isSkinArmor());
    }

}
