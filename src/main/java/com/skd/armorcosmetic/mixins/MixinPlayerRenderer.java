package com.skd.armorcosmetic.mixins;

import com.skd.armorcosmetic.impl.client.PlayerRenderHandler;
import com.skd.armorcosmetic.impl.client.RenderDebugLog;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public abstract class MixinPlayerRenderer {

    @Inject(method = "extractEntity(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;",
            at = @At("HEAD"))
    private void CosArmor_onExtractEntity(Entity entity, float partialTick, CallbackInfoReturnable<EntityRenderState> cir) {
        if (entity instanceof AbstractClientPlayer player) {
            PlayerRenderHandler.INSTANCE.onExtractPlayerRenderState(player);
        }
    }

    @Inject(method = "extractEntity(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;",
            at = @At("RETURN"))
    private void CosArmor_onFinishExtractEntity(Entity entity, float partialTick, CallbackInfoReturnable<EntityRenderState> cir) {
        if (entity instanceof AbstractClientPlayer player) {
            PlayerRenderHandler.INSTANCE.onFinishPlayerRenderState(player);
            RenderDebugLog.afterExtract(player, cir.getReturnValue(), false);
        }
    }
}
