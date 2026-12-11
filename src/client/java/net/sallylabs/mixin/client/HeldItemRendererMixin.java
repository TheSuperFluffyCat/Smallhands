package net.sallylabs.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.sallylabs.SmallhandsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class HeldItemRendererMixin {

    @Unique
    private static void smallhands$apply(PoseStack poseStack) {
        SmallhandsConfig.Data cfg = SmallhandsConfig.get();
        if (cfg.scale != 1.0f) poseStack.scale(cfg.scale, cfg.scale, cfg.scale);
        if (cfg.xOffset != 0.0f || cfg.yOffset != 0.0f || cfg.zOffset != 0.0f) {
            poseStack.translate(cfg.xOffset, cfg.yOffset, cfg.zOffset);
        }
    }

    // The caller pops the pose right after submitting the item, so changing it here is safe.
    @ModifyArg(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"
            ),
            index = 0
    )
    private PoseStack smallhands$transformItemPose(PoseStack poseStack) {
        if (SmallhandsConfig.get().affectItem) smallhands$apply(poseStack);
        return poseStack;
    }

    // Scale after vanilla positions the arm, before the translations that place the hand model.
    @Inject(
            method = "submitPlayerArm",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V",
                    ordinal = 0
            )
    )
    private void smallhands$transformArm(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack) {
        if (SmallhandsConfig.get().affectArm) smallhands$apply(poseStack);
    }
}
