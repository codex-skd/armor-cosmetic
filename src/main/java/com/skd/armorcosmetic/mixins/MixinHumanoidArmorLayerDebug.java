package com.skd.armorcosmetic.mixins;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.armorcosmetic.impl.client.RenderDebugLog;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
public abstract class MixinHumanoidArmorLayerDebug {

    private static final String SUBMIT = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V";

    @Inject(method = SUBMIT, at = @At("HEAD"), require = 0)
    private void CosArmor_debugBeginSubmit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords,
            HumanoidRenderState state, float yRot, float xRot, CallbackInfo ci) {
        RenderDebugLog.beginArmorLayer(state);
    }

    @Inject(method = SUBMIT, at = @At("RETURN"), require = 0)
    private void CosArmor_debugEndSubmit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords,
            HumanoidRenderState state, float yRot, float xRot, CallbackInfo ci) {
        RenderDebugLog.endArmorLayer(state);
    }
}
