package com.skd.armorcosmetic.mixins;

import com.skd.armorcosmetic.impl.InventoryManager;
import com.skd.armorcosmetic.impl.ModObjects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.PlayerDataStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerDataStorage.class)
public abstract class MixinPlayerDataStorage {

    @Inject(method = "save(Lnet/minecraft/world/entity/player/Player;)V", at = @At("TAIL"))
    private void cosArmor_onSave(Player player, CallbackInfo ci) {
        ((InventoryManager) ModObjects.invMan).onPlayerSaved(player.getUUID());
    }
}
