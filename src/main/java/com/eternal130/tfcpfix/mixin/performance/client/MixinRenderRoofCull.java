package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.Render.Blocks.RenderRoof;
import com.eternal130.tfcpfix.client.RenderThreads;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Roof geometry disables face culling for recessed faces. Restore it on every
 * return so later blocks are not drawn two-sided.
 */
@Mixin(value = RenderRoof.class, remap = false)
public class MixinRenderRoofCull {
    @Inject(
            method = "renderWorldBlockWithRotation",
            at = @At("RETURN"),
            require = 1,
            expect = 1,
            remap = false)
    private void tfcpfix$restoreCulling(CallbackInfoReturnable<Boolean> cir) {
        if (RenderThreads.isClientThread()) {
            GL11.glEnable(GL11.GL_CULL_FACE);
        }
    }
}
