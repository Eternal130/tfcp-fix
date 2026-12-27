package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.Render.RenderBlocksFixUV;

import net.minecraft.client.renderer.RenderBlocks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * TFC's UV/light wrapper copies only the block access from the caller's
 * renderer. Keep the caller's all-faces request too, covering the light-cache
 * subclass as well.
 */
@Mixin(value = RenderBlocksFixUV.class, remap = false)
public abstract class MixinRenderBlocksFixUVAllFaces {
    @Inject(
            method = "<init>(Lnet/minecraft/client/renderer/RenderBlocks;)V",
            at = @At("RETURN"),
            remap = false,
            require = 1)
    private void tfcpfix$preserveRenderAllFaces(RenderBlocks old, CallbackInfo ci) {
        tfcpfix$copyRenderAllFaces(old);
    }

    @Inject(
            method = "update(Lnet/minecraft/client/renderer/RenderBlocks;)V",
            at = @At("RETURN"),
            remap = false,
            require = 1)
    private void tfcpfix$preserveRenderAllFacesOnUpdate(RenderBlocks old, CallbackInfo ci) {
        tfcpfix$copyRenderAllFaces(old);
    }

    private void tfcpfix$copyRenderAllFaces(RenderBlocks old) {
        if (old != null) {
            ((RenderBlocks) (Object) this).renderAllFaces = old.renderAllFaces;
        }
    }
}
