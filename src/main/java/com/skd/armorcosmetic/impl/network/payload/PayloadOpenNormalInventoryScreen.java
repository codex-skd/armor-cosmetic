package com.skd.armorcosmetic.impl.network.payload;

import net.minecraft.network.FriendlyByteBuf;

public record PayloadOpenNormalInventoryScreen() {

    public static PayloadOpenNormalInventoryScreen decode(FriendlyByteBuf buffer) {
        return new PayloadOpenNormalInventoryScreen();
    }

    public static void encode(PayloadOpenNormalInventoryScreen payload, FriendlyByteBuf buffer) {
    }

}
