package com.skd.armorcosmetic.impl.network.payload;

import net.minecraft.network.FriendlyByteBuf;

public record PayloadOpenCosArmorInventory() {

    public static PayloadOpenCosArmorInventory decode(FriendlyByteBuf buffer) {
        return new PayloadOpenCosArmorInventory();
    }

    public static void encode(PayloadOpenCosArmorInventory payload, FriendlyByteBuf buffer) {
    }

}
