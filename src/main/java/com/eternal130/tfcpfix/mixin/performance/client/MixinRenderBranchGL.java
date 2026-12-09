package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.Render.Blocks.RenderBranch;
import com.eternal130.tfcpfix.client.RenderThreads;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Branch rendering runs on Angelica chunk-builder workers, which have no GL
 * context. Culling and the Joshua nub matrix only exist on the client thread;
 * the worker skips them and only writes vertices.
 */
@Mixin(value = RenderBranch.class, remap = false)
public class MixinRenderBranchGL {
    @Redirect(method = "renderWorldBlock",
            at = @At(value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glEnable(I)V",
                    remap = false),
            remap = false)
    private static void tfcpfix$glEnable(int capability) {
        if (RenderThreads.isClientThread()) {
            GL11.glEnable(capability);
        }
    }

    @Redirect(method = "renderWorldBlock",
            at = @At(value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glPushMatrix()V",
                    remap = false),
            remap = false)
    private static void tfcpfix$glPushMatrix() {
        if (RenderThreads.isClientThread()) {
            GL11.glPushMatrix();
        }
    }

    @Redirect(method = "renderWorldBlock",
            at = @At(value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glPopMatrix()V",
                    remap = false),
            remap = false)
    private static void tfcpfix$glPopMatrix() {
        if (RenderThreads.isClientThread()) {
            GL11.glPopMatrix();
        }
    }
}
