package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.Render.Blocks.RenderLeafLitter;
import com.dunk.tfc.Render.RenderBlocksWithRotation;
import com.eternal130.tfcpfix.client.RenderThreads;
import com.eternal130.tfcpfix.client.RotationState;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Routes leaf-litter renderer rotation resets through the same per-thread
 * state as the rotated block renderer.
 */
@Mixin(value = RenderLeafLitter.class, remap = false)
public class MixinRenderLeafLitterRotation {
    @Redirect(method = "renderWorldBlock", at = @At(value = "FIELD",
            target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;rotation:F",
            opcode = Opcodes.GETSTATIC, remap = false),
            require = 0, remap = false)
    private static float tfcpfix$getRotation() {
        return RotationState.getRotation(RenderThreads.isClientThread(), RenderBlocksWithRotation.rotation);
    }

    @Redirect(method = "renderWorldBlock", at = @At(value = "FIELD",
            target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;rotation:F",
            opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setRotation(float value) {
        if (RenderThreads.isClientThread()) {
            RenderBlocksWithRotation.rotation = value;
        } else {
            RotationState.setRotation(value);
        }
    }

    @Redirect(method = "renderWorldBlock", at = @At(value = "FIELD",
            target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;yRotation:F",
            opcode = Opcodes.GETSTATIC, remap = false),
            require = 0, remap = false)
    private static float tfcpfix$getYRotation() {
        return RotationState.getYRotation(RenderThreads.isClientThread(), RenderBlocksWithRotation.yRotation);
    }

    @Redirect(method = "renderWorldBlock", at = @At(value = "FIELD",
            target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;yRotation:F",
            opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setYRotation(float value) {
        if (RenderThreads.isClientThread()) {
            RenderBlocksWithRotation.yRotation = value;
        } else {
            RotationState.setYRotation(value);
        }
    }
}
