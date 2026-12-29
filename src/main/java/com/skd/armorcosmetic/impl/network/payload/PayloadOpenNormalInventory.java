package com.skd.armorcosmetic.impl.network.payload;

import net.minecraft.network.FriendlyByteBuf;

public record PayloadOpenNormalInventory() {

    public static PayloadOpenNormalInventory decode(FriendlyByteBuf buffer) {
        return new PayloadOpenNormalInventory();
    }

    public static void encode(PayloadOpenNormalInventory payload, FriendlyByteBuf buffer) {
    }

}
