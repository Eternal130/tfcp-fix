package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.Render.Blocks.RenderBranch;
import com.dunk.tfc.Render.RenderBlocksWithRotation;
import com.eternal130.tfcpfix.client.MossDirections;
import com.eternal130.tfcpfix.client.RenderThreads;
import com.eternal130.tfcpfix.client.RotationState;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.util.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Reuses the branch renderer's moss direction vectors. The renderer used to
 * build ten vectors and rotate each of them twice for every branch block; the
 * same ten vectors only depend on the two rotation angles. A per-thread cache
 * supplies them, and the twenty per-block rotations become no-ops.
 *
 * <p>The redirects are sliced to the moss-vector section so the other vector
 * creation in the same method (fronds, fruit bunches) is untouched. The slice
 * starts at the first moss vector (the twelfth vector creation in the method)
 * and ends after the last moss Y rotation.
 */
@Mixin(value = RenderBranch.class, remap = false)
public class MixinRenderBranchMoss {
    @Inject(method = "renderWorldBlock",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/util/Vec3;createVectorHelper(DDD)Lnet/minecraft/util/Vec3;",
                    ordinal = 11, remap = true),
            remap = false)
    private void tfcpfix$beginMossDirections(
            CallbackInfoReturnable<Boolean> ci, @Local(argsOnly = true) RenderBlocks renderblocks) {
        RenderBlocksWithRotation rotated = (RenderBlocksWithRotation) renderblocks;
        boolean clientThread = RenderThreads.isClientThread();
        MossDirections.begin(
                RotationState.getRotation(clientThread, rotated.rotation),
                RotationState.getYRotation(clientThread, rotated.yRotation));
    }

    @Inject(method = "renderWorldBlock", at = @At("RETURN"), remap = false)
    private void tfcpfix$endMossDirections(CallbackInfoReturnable<Boolean> ci) {
        MossDirections.end();
    }

    @Redirect(method = "renderWorldBlock",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/util/Vec3;createVectorHelper(DDD)Lnet/minecraft/util/Vec3;",
                    remap = true),
            slice = @Slice(
                    from = @At(value = "INVOKE",
                            target = "Lnet/minecraft/util/Vec3;createVectorHelper(DDD)Lnet/minecraft/util/Vec3;",
                            ordinal = 11, remap = true),
                    to = @At(value = "INVOKE",
                            target = "Lnet/minecraft/util/Vec3;rotateAroundY(F)V",
                            ordinal = 18, shift = At.Shift.AFTER, remap = true)),
            require = 10, allow = 10, remap = false)
    private static Vec3 tfcpfix$cachedMossDirection(double x, double y, double z) {
        return MossDirections.next();
    }

    @Redirect(method = "renderWorldBlock",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/util/Vec3;rotateAroundX(F)V",
                    remap = true),
            slice = @Slice(
                    from = @At(value = "INVOKE",
                            target = "Lnet/minecraft/util/Vec3;createVectorHelper(DDD)Lnet/minecraft/util/Vec3;",
                            ordinal = 11, remap = true),
                    to = @At(value = "INVOKE",
                            target = "Lnet/minecraft/util/Vec3;rotateAroundY(F)V",
                            ordinal = 18, shift = At.Shift.AFTER, remap = true)),
            require = 10, allow = 10, remap = false)
    private static void tfcpfix$skipMossRotationX(Vec3 vector, float angle) {
        // The cached vector is already rotated.
    }

    @Redirect(method = "renderWorldBlock",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/util/Vec3;rotateAroundY(F)V",
                    remap = true),
            slice = @Slice(
                    from = @At(value = "INVOKE",
                            target = "Lnet/minecraft/util/Vec3;createVectorHelper(DDD)Lnet/minecraft/util/Vec3;",
                            ordinal = 11, remap = true),
                    to = @At(value = "INVOKE",
                            target = "Lnet/minecraft/util/Vec3;rotateAroundY(F)V",
                            ordinal = 18, shift = At.Shift.AFTER, remap = true)),
            require = 10, allow = 10, remap = false)
    private static void tfcpfix$skipMossRotationY(Vec3 vector, float angle) {
        // The cached vector is already rotated.
    }
}
