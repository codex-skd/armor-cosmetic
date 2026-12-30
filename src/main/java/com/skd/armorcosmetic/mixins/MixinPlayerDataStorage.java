package com.skd.armorcosmetic.mixins;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class MixinPlayerDataStorage {

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"), remap = false)
    private void onReadAdditionalSaveData(net.minecraft.nbt.CompoundTag tag, CallbackInfo ci) {
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"), remap = false)
    private void onAddAdditionalSaveData(net.minecraft.nbt.CompoundTag tag, CallbackInfo ci) {
    }
}
