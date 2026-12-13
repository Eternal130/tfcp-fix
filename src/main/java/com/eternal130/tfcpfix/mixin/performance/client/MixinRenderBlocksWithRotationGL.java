package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.Render.RenderBlocksWithRotation;
import com.eternal130.tfcpfix.client.RenderThreads;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The rotated renderer's crossed-squares, palm-frond and rotated face paths
 * toggle face culling. Angelica builds those meshes on worker threads without
 * a GL context, so the worker sees culling as disabled, never changes it and
 * never reads the real GL state. The client thread forwards every call
 * unchanged.
 */
@Mixin(value = RenderBlocksWithRotation.class, remap = false)
public class MixinRenderBlocksWithRotationGL {
    // drawInterpolatedCrossedSquares only enables/disables state; it never
    // queries GL. Do not add a glIsEnabled redirect here: 0.89.1 has no such
    // call in this method, and defaultRequire=1 turns the miss into a crash.

    @Redirect(method = "drawInterpolatedCrossedSquares",
            at = @At(value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glDisable(I)V",
                    remap = false),
            remap = false)
    private static void tfcpfix$disableInterpolated(int capability) {
        if (RenderThreads.isClientThread()) {
            GL11.glDisable(capability);
        }
    }

    @Redirect(method = "drawInterpolatedCrossedSquares",
            at = @At(value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glEnable(I)V",
                    remap = false),
            remap = false)
    private static void tfcpfix$enableInterpolated(int capability) {
        if (RenderThreads.isClientThread()) {
            GL11.glEnable(capability);
        }
    }

    @Redirect(method = "renderPalmFrond",
            at = @At(value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glIsEnabled(I)Z",
                    remap = false),
            remap = false)
    private static boolean tfcpfix$isEnabledPalmFrond(int capability) {
        return RenderThreads.isClientThread() && GL11.glIsEnabled(capability);
    }

    @Redirect(method = "renderPalmFrond",
            at = @At(value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glDisable(I)V",
                    remap = false),
            remap = false)
    private static void tfcpfix$disablePalmFrond(int capability) {
        if (RenderThreads.isClientThread()) {
            GL11.glDisable(capability);
        }
    }

    @Redirect(method = "renderPalmFrond",
            at = @At(value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glEnable(I)V",
                    remap = false),
            remap = false)
    private static void tfcpfix$enablePalmFrond(int capability) {
        if (RenderThreads.isClientThread()) {
            GL11.glEnable(capability);
        }
    }

    @Redirect(method = {
            "func_147768_a",
            "func_147806_b",
            "func_147761_c",
            "func_147734_d",
            "func_147798_e",
            "func_147764_f"
    },
            at = @At(value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glIsEnabled(I)Z",
                    remap = false),
            remap = true)
    private static boolean tfcpfix$isEnabledFace(int capability) {
        return RenderThreads.isClientThread() && GL11.glIsEnabled(capability);
    }

    @Redirect(method = {
            "func_147768_a",
            "func_147806_b",
            "func_147761_c",
            "func_147734_d",
            "func_147798_e",
            "func_147764_f"
    },
            at = @At(value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glDisable(I)V",
                    remap = false),
            remap = true)
    private static void tfcpfix$disableFace(int capability) {
        if (RenderThreads.isClientThread()) {
            GL11.glDisable(capability);
        }
    }

    @Redirect(method = {
            "func_147768_a",
            "func_147806_b",
            "func_147761_c",
            "func_147734_d",
            "func_147798_e",
            "func_147764_f"
    },
            at = @At(value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glEnable(I)V",
                    remap = false),
            remap = true)
    private static void tfcpfix$enableFace(int capability) {
        if (RenderThreads.isClientThread()) {
            GL11.glEnable(capability);
        }
    }
}
