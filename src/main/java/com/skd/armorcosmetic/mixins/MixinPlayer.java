package com.skd.armorcosmetic.mixins;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class MixinPlayer {

    /**
     * Legacy hook from the pre-26.3 code layout, kept only so the class still compiles.
     * The cosmetic armor death drops are added to the Forge {@code LivingDropsEvent} in
     * {@link com.skd.armorcosmetic.impl.InventoryManager}, so nothing is dropped from here.
     */
    @Inject(method = "dropEquipment", at = @At("HEAD"), cancellable = true, remap = false)
    private void onDropEquipment(CallbackInfo ci) {
        Player self = (Player) (Object) this;
        if (self.level().isClientSide()) return;
    }
}
