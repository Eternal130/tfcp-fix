package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.Render.RenderBlocksWithRotation;
import com.eternal130.tfcpfix.client.RenderThreads;
import com.eternal130.tfcpfix.client.RotationState;
import net.minecraft.util.Vec3;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keeps the rotated renderer's scratch state independent per render thread.
 * The client thread keeps reading and writing the original static fields;
 * Angelica worker threads use the thread-local {@link RotationState}.
 */
@Mixin(value = RenderBlocksWithRotation.class, remap = false)
public class MixinRenderBlocksWithRotationState {
    // Shadows of the renderer's state fields. The redirect handlers below read
    // the real fields on the client thread and use the thread-local state on a
    // worker.
    @Shadow
    private static float rotation;
    @Shadow
    private static float yRotation;
    @Shadow
    private static float lastRotation;
    @Shadow
    private static float lastYRotation;
    @Shadow
    private static Vec3 unitX;
    @Shadow
    private static Vec3 unitY;
    @Shadow
    private static Vec3 unitZ;
    @Shadow
    private static Vec3[][][] neighborVectors;
    @Shadow
    private static Vec3 xyz;
    @Shadow
    private static Vec3 xyZ;
    @Shadow
    private static Vec3 xYz;
    @Shadow
    private static Vec3 xYZ;
    @Shadow
    private static Vec3 Xyz;
    @Shadow
    private static Vec3 XyZ;
    @Shadow
    private static Vec3 XYz;
    @Shadow
    private static Vec3 XYZ;
    @Shadow
    private static Vec3 xyc;
    @Shadow
    private static Vec3 Xyc;
    @Shadow
    private static Vec3 ayc;
    @Shadow
    private static Vec3 xYc;
    @Shadow
    private static Vec3 XYc;
    @Shadow
    private static Vec3 aYc;
    @Shadow
    private static Vec3 xbz;
    @Shadow
    private static Vec3 xbZ;
    @Shadow
    private static Vec3 xbc;
    @Shadow
    private static Vec3 Xbz;
    @Shadow
    private static Vec3 XbZ;
    @Shadow
    private static Vec3 Xbc;
    @Shadow
    private static Vec3 abz;
    @Shadow
    private static Vec3 abZ;

    /**
     * A renderer constructed on a worker starts with zero rotations and no
     * inherited vectors, just like a freshly constructed renderer on the
     * client thread.
     */
    @Inject(method = "<init>", at = @At("RETURN"), remap = false)
    private void tfcpfix$resetWorkerState(CallbackInfo ci) {
        if (!RenderThreads.isClientThread()) {
            RotationState.resetForNewRenderer();
        }
    }

    // The explicit target list covers every method that touches the state. The
    // wildcard selector is avoided so the redirect handlers themselves, which
    // read the real static fields on the client thread, can never be redirected.
    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;rotation:F",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static float tfcpfix$getRotation() {
        return RotationState.getRotation(RenderThreads.isClientThread(), rotation);
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;rotation:F",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setRotation(float value) {
        if (RenderThreads.isClientThread()) {
            rotation = value;
        } else {
            RotationState.setRotation(value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;yRotation:F",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static float tfcpfix$getYRotation() {
        return RotationState.getYRotation(RenderThreads.isClientThread(), yRotation);
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;yRotation:F",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setYRotation(float value) {
        if (RenderThreads.isClientThread()) {
            yRotation = value;
        } else {
            RotationState.setYRotation(value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;lastRotation:F",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static float tfcpfix$getLastRotation() {
        return RenderThreads.isClientThread() ? lastRotation : RotationState.getLastRotation();
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;lastRotation:F",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setLastRotation(float value) {
        if (RenderThreads.isClientThread()) {
            lastRotation = value;
        } else {
            RotationState.setLastRotation(value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;lastYRotation:F",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static float tfcpfix$getLastYRotation() {
        return RenderThreads.isClientThread() ? lastYRotation : RotationState.getLastYRotation();
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;lastYRotation:F",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setLastYRotation(float value) {
        if (RenderThreads.isClientThread()) {
            lastYRotation = value;
        } else {
            RotationState.setLastYRotation(value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;unitX:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static Vec3 tfcpfix$getUnitX() {
        return RotationState.getUnitX(RenderThreads.isClientThread(), unitX);
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;unitX:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setUnitX(Vec3 value) {
        if (RenderThreads.isClientThread()) {
            unitX = value;
        } else {
            RotationState.setUnitX(value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;unitY:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static Vec3 tfcpfix$getUnitY() {
        return RenderThreads.isClientThread() ? unitY : RotationState.getUnitY();
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;unitY:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setUnitY(Vec3 value) {
        if (RenderThreads.isClientThread()) {
            unitY = value;
        } else {
            RotationState.setUnitY(value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;unitZ:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static Vec3 tfcpfix$getUnitZ() {
        return RenderThreads.isClientThread() ? unitZ : RotationState.getUnitZ();
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;unitZ:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setUnitZ(Vec3 value) {
        if (RenderThreads.isClientThread()) {
            unitZ = value;
        } else {
            RotationState.setUnitZ(value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;neighborVectors:[[[Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static Vec3[][][] tfcpfix$getNeighborVectors() {
        // The target allocates this table only inside a null check. A non-null
        // worker table makes that assignment unreachable, so no PUTSTATIC
        // redirect is needed (Mixin 0.8.7 cannot redirect a static array-field
        // setter).
        return RenderThreads.isClientThread() ? neighborVectors : RotationState.getOrCreateNeighborVectors();
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;xyz:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static Vec3 tfcpfix$getScratch_xyz() {
        return RenderThreads.isClientThread() ? xyz : RotationState.getScratch(0);
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;xyz:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setScratch_xyz(Vec3 value) {
        if (RenderThreads.isClientThread()) {
            xyz = value;
        } else {
            RotationState.setScratch(0, value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;xyZ:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static Vec3 tfcpfix$getScratch_xyZ() {
        return RenderThreads.isClientThread() ? xyZ : RotationState.getScratch(1);
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;xyZ:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setScratch_xyZ(Vec3 value) {
        if (RenderThreads.isClientThread()) {
            xyZ = value;
        } else {
            RotationState.setScratch(1, value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;xYz:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static Vec3 tfcpfix$getScratch_xYz() {
        return RenderThreads.isClientThread() ? xYz : RotationState.getScratch(2);
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;xYz:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setScratch_xYz(Vec3 value) {
        if (RenderThreads.isClientThread()) {
            xYz = value;
        } else {
            RotationState.setScratch(2, value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;xYZ:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static Vec3 tfcpfix$getScratch_xYZ() {
        return RenderThreads.isClientThread() ? xYZ : RotationState.getScratch(3);
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;xYZ:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setScratch_xYZ(Vec3 value) {
        if (RenderThreads.isClientThread()) {
            xYZ = value;
        } else {
            RotationState.setScratch(3, value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;Xyz:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static Vec3 tfcpfix$getScratch_Xyz() {
        return RenderThreads.isClientThread() ? Xyz : RotationState.getScratch(4);
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;Xyz:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setScratch_Xyz(Vec3 value) {
        if (RenderThreads.isClientThread()) {
            Xyz = value;
        } else {
            RotationState.setScratch(4, value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;XyZ:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static Vec3 tfcpfix$getScratch_XyZ() {
        return RenderThreads.isClientThread() ? XyZ : RotationState.getScratch(5);
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;XyZ:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setScratch_XyZ(Vec3 value) {
        if (RenderThreads.isClientThread()) {
            XyZ = value;
        } else {
            RotationState.setScratch(5, value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;XYz:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static Vec3 tfcpfix$getScratch_XYz() {
        return RenderThreads.isClientThread() ? XYz : RotationState.getScratch(6);
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;XYz:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setScratch_XYz(Vec3 value) {
        if (RenderThreads.isClientThread()) {
            XYz = value;
        } else {
            RotationState.setScratch(6, value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;XYZ:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static Vec3 tfcpfix$getScratch_XYZ() {
        return RenderThreads.isClientThread() ? XYZ : RotationState.getScratch(7);
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;XYZ:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setScratch_XYZ(Vec3 value) {
        if (RenderThreads.isClientThread()) {
            XYZ = value;
        } else {
            RotationState.setScratch(7, value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;xyc:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static Vec3 tfcpfix$getScratch_xyc() {
        return RenderThreads.isClientThread() ? xyc : RotationState.getScratch(8);
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;xyc:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setScratch_xyc(Vec3 value) {
        if (RenderThreads.isClientThread()) {
            xyc = value;
        } else {
            RotationState.setScratch(8, value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;Xyc:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static Vec3 tfcpfix$getScratch_Xyc() {
        return RenderThreads.isClientThread() ? Xyc : RotationState.getScratch(9);
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;Xyc:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setScratch_Xyc(Vec3 value) {
        if (RenderThreads.isClientThread()) {
            Xyc = value;
        } else {
            RotationState.setScratch(9, value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;ayc:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static Vec3 tfcpfix$getScratch_ayc() {
        return RenderThreads.isClientThread() ? ayc : RotationState.getScratch(10);
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;ayc:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setScratch_ayc(Vec3 value) {
        if (RenderThreads.isClientThread()) {
            ayc = value;
        } else {
            RotationState.setScratch(10, value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;xYc:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static Vec3 tfcpfix$getScratch_xYc() {
        return RenderThreads.isClientThread() ? xYc : RotationState.getScratch(11);
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;xYc:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setScratch_xYc(Vec3 value) {
        if (RenderThreads.isClientThread()) {
            xYc = value;
        } else {
            RotationState.setScratch(11, value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;XYc:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static Vec3 tfcpfix$getScratch_XYc() {
        return RenderThreads.isClientThread() ? XYc : RotationState.getScratch(12);
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;XYc:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setScratch_XYc(Vec3 value) {
        if (RenderThreads.isClientThread()) {
            XYc = value;
        } else {
            RotationState.setScratch(12, value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;aYc:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static Vec3 tfcpfix$getScratch_aYc() {
        return RenderThreads.isClientThread() ? aYc : RotationState.getScratch(13);
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;aYc:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setScratch_aYc(Vec3 value) {
        if (RenderThreads.isClientThread()) {
            aYc = value;
        } else {
            RotationState.setScratch(13, value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;xbz:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static Vec3 tfcpfix$getScratch_xbz() {
        return RenderThreads.isClientThread() ? xbz : RotationState.getScratch(14);
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;xbz:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setScratch_xbz(Vec3 value) {
        if (RenderThreads.isClientThread()) {
            xbz = value;
        } else {
            RotationState.setScratch(14, value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;xbZ:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static Vec3 tfcpfix$getScratch_xbZ() {
        return RenderThreads.isClientThread() ? xbZ : RotationState.getScratch(15);
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;xbZ:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setScratch_xbZ(Vec3 value) {
        if (RenderThreads.isClientThread()) {
            xbZ = value;
        } else {
            RotationState.setScratch(15, value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;xbc:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static Vec3 tfcpfix$getScratch_xbc() {
        return RenderThreads.isClientThread() ? xbc : RotationState.getScratch(16);
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;xbc:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setScratch_xbc(Vec3 value) {
        if (RenderThreads.isClientThread()) {
            xbc = value;
        } else {
            RotationState.setScratch(16, value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;Xbz:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static Vec3 tfcpfix$getScratch_Xbz() {
        return RenderThreads.isClientThread() ? Xbz : RotationState.getScratch(17);
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;Xbz:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setScratch_Xbz(Vec3 value) {
        if (RenderThreads.isClientThread()) {
            Xbz = value;
        } else {
            RotationState.setScratch(17, value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;XbZ:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static Vec3 tfcpfix$getScratch_XbZ() {
        return RenderThreads.isClientThread() ? XbZ : RotationState.getScratch(18);
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;XbZ:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setScratch_XbZ(Vec3 value) {
        if (RenderThreads.isClientThread()) {
            XbZ = value;
        } else {
            RotationState.setScratch(18, value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;Xbc:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static Vec3 tfcpfix$getScratch_Xbc() {
        return RenderThreads.isClientThread() ? Xbc : RotationState.getScratch(19);
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;Xbc:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setScratch_Xbc(Vec3 value) {
        if (RenderThreads.isClientThread()) {
            Xbc = value;
        } else {
            RotationState.setScratch(19, value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;abz:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static Vec3 tfcpfix$getScratch_abz() {
        return RenderThreads.isClientThread() ? abz : RotationState.getScratch(20);
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;abz:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setScratch_abz(Vec3 value) {
        if (RenderThreads.isClientThread()) {
            abz = value;
        } else {
            RotationState.setScratch(20, value);
        }
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;abZ:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.GETSTATIC, remap = false), remap = false)
    private static Vec3 tfcpfix$getScratch_abZ() {
        return RenderThreads.isClientThread() ? abZ : RotationState.getScratch(21);
    }

    @Redirect(method = {
            "<init>", "<clinit>", "drawCrossedSquares", "drawInterpolatedCrossedSquares", "renderDiagonalQuad",
            "renderMoss", "renderPalmFrond", "setupRotationUnits", "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion", "renderFaceYNeg", "renderFaceYPos", "renderFaceZNeg",
            "renderFaceZPos", "renderFaceXNeg", "renderFaceXPos", "translateVec" },
            at = @At(value = "FIELD", target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;abZ:Lnet/minecraft/util/Vec3;",
                    opcode = Opcodes.PUTSTATIC, remap = false), remap = false)
    private static void tfcpfix$setScratch_abZ(Vec3 value) {
        if (RenderThreads.isClientThread()) {
            abZ = value;
        } else {
            RotationState.setScratch(21, value);
        }
    }

}
