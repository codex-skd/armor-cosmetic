package com.skd.armorcosmetic.mixins;

import com.skd.armorcosmetic.impl.client.PlayerRenderHandler;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Dragon Survival reads armor outside the vanilla render swap window, so resolve cosmetics here.
 */
@Pseudo
@Mixin(targets = "by.dragonsurvivalteam.dragonsurvival.compat.car.CosmeticArmorReworkedHelper", remap = false)
public abstract class MixinDragonSurvivalArmor {

    @Inject(method = "getItemVisibleInSlot(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void CosArmor_getItemVisibleInSlot(Player player, EquipmentSlot slot, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack result = PlayerRenderHandler.getVisibleOverride(player, slot);
        if (result != null) {
            cir.setReturnValue(result);
        }
    }
}
