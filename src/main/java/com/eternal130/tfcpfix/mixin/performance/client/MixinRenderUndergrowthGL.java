package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.Render.Blocks.RenderUndergrowth;
import com.eternal130.tfcpfix.client.RenderThreads;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The undergrowth world renderer halves and restores its scale with GL. A
 * worker thread has no GL context, so both calls are skipped there and the
 * matrix stays untouched.
 */
@Mixin(value = RenderUndergrowth.class, remap = false)
public class MixinRenderUndergrowthGL {
    @Redirect(method = "renderWorldBlock",
            at = @At(value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glScaled(DDD)V",
                    remap = false),
            remap = false)
    private static void tfcpfix$glScaled(double x, double y, double z) {
        if (RenderThreads.isClientThread()) {
            GL11.glScaled(x, y, z);
        }
    }
}
