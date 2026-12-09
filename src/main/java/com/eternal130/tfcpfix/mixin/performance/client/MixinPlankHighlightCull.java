package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.Handlers.Client.PlankHighlightHandler;
import com.eternal130.tfcpfix.client.RenderThreads;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Both highlight paths disable face culling. The event handler has one return
 * point, so the restore runs after whichever branch drew.
 */
@Mixin(value = PlankHighlightHandler.class, remap = false)
public class MixinPlankHighlightCull {
    @Inject(
            method = "drawBlockHighlightEvent(Lnet/minecraftforge/client/event/DrawBlockHighlightEvent;)V",
            at = @At("RETURN"),
            require = 1,
            expect = 1,
            remap = false)
    private void tfcpfix$restoreCulling(CallbackInfo ci) {
        if (RenderThreads.isClientThread()) {
            GL11.glEnable(GL11.GL_CULL_FACE);
        }
    }
}
