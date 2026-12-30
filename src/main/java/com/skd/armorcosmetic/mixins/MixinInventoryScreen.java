package com.skd.armorcosmetic.mixins;

import com.skd.armorcosmetic.impl.client.PlayerRenderHandler;
import com.skd.armorcosmetic.impl.client.RenderDebugLog;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InventoryScreen.class)
public abstract class MixinInventoryScreen {

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;",
            at = @At("HEAD"))
    private static void CosArmor_onExtractRenderState(LivingEntity entity, CallbackInfoReturnable<EntityRenderState> cir) {
        if (entity instanceof AbstractClientPlayer player) {
            PlayerRenderHandler.INSTANCE.onExtractPlayerRenderState(player);
        }
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;",
            at = @At("RETURN"))
    private static void CosArmor_onFinishExtractRenderState(LivingEntity entity, CallbackInfoReturnable<EntityRenderState> cir) {
        if (entity instanceof AbstractClientPlayer player) {
            PlayerRenderHandler.INSTANCE.onFinishPlayerRenderState(player);
            RenderDebugLog.afterExtract(player, cir.getReturnValue(), true);
        }
    }
}
