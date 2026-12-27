package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.Render.RenderBlocksWithRotation;

import net.minecraft.client.renderer.RenderBlocks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * TFC's rotated renderer wrapper copies only the block access from the caller's
 * renderer. Keep the caller's all-faces request too, so layer-filtered previews
 * such as GuideNH keep every face after a TFC renderer wraps the renderer.
 */
@Mixin(value = RenderBlocksWithRotation.class, remap = false)
public abstract class MixinRenderBlocksWithRotationAllFaces {
    @Inject(
            method = "<init>(Lnet/minecraft/client/renderer/RenderBlocks;)V",
            at = @At("RETURN"),
            remap = false,
            require = 1)
    private void tfcpfix$preserveRenderAllFaces(RenderBlocks old, CallbackInfo ci) {
        if (old != null) {
            ((RenderBlocks) (Object) this).renderAllFaces = old.renderAllFaces;
        }
    }
}
