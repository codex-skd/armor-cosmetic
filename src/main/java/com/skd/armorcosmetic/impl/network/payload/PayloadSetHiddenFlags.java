package com.skd.armorcosmetic.impl.network.payload;

import net.minecraft.network.FriendlyByteBuf;

public record PayloadSetHiddenFlags(String modid, String identifier, boolean hidden) {

    public static PayloadSetHiddenFlags decode(FriendlyByteBuf buffer) {
        return new PayloadSetHiddenFlags(
                buffer.readUtf(),
                buffer.readUtf(),
                buffer.readBoolean()
        );
    }

    public static void encode(PayloadSetHiddenFlags payload, FriendlyByteBuf buffer) {
        buffer.writeUtf(payload.modid(), Short.MAX_VALUE);
        buffer.writeUtf(payload.identifier(), Short.MAX_VALUE);
        buffer.writeBoolean(payload.hidden());
    }

}
