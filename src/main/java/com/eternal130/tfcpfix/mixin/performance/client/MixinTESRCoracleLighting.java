package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.Render.TESR.TESRCoracle;
import com.eternal130.tfcpfix.client.RenderThreads;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The coracle disables lighting while it draws its wicker model. Lighting is
 * restored before the matrix pop so later terrain and TESRs are lit again.
 */
@Mixin(value = TESRCoracle.class, remap = false)
public class MixinTESRCoracleLighting {
    @Inject(
            method = "renderAt(Lcom/dunk/tfc/TileEntities/TECoracle;DDDF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glPopMatrix()V",
                    ordinal = 0,
                    shift = At.Shift.BEFORE,
                    remap = false),
            require = 1,
            expect = 1,
            remap = false)
    private void tfcpfix$restoreLighting(CallbackInfo ci) {
        if (RenderThreads.isClientThread()) {
            GL11.glEnable(GL11.GL_LIGHTING);
        }
    }
}
