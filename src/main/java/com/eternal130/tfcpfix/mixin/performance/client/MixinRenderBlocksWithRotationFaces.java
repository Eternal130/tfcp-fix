package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.Render.RenderBlocksWithRotation;
import com.eternal130.tfcpfix.client.FaceSkipControl;

import net.minecraft.block.Block;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Implements;
import org.spongepowered.asm.mixin.Interface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Provides the two face-skip switches used by the branch renderer. The branch
 * renderer sets them on a rotated renderer for one draw call and clears them
 * immediately afterwards, so they never affect unrelated blocks.
 */
@Mixin(value = RenderBlocksWithRotation.class, remap = false)
@Implements(@Interface(iface = FaceSkipControl.class, prefix = "tfcpfix$faces$"))
public class MixinRenderBlocksWithRotationFaces {
    @Unique
    private boolean tfcpfix$skipFaceYNeg;

    @Unique
    private boolean tfcpfix$skipFaceYPos;

    public void tfcpfix$faces$setSkipFaces(boolean yNeg, boolean yPos) {
        this.tfcpfix$skipFaceYNeg = yNeg;
        this.tfcpfix$skipFaceYPos = yPos;
    }

    /**
     * The overwritten face renderers are the final draw step for both the
     * ambient-occlusion and the flat-colour paths, so cancelling here is the
     * correctness guard.
     */
    @Inject(method = "renderFaceYNeg", at = @At("HEAD"),
            cancellable = true, remap = true)
    private void tfcpfix$skipYNegFace(CallbackInfo ci) {
        if (tfcpfix$skipFaceYNeg) {
            ci.cancel();
        }
    }

    @Inject(method = "renderFaceYPos", at = @At("HEAD"),
            cancellable = true, remap = true)
    private void tfcpfix$skipYPosFace(CallbackInfo ci) {
        if (tfcpfix$skipFaceYPos) {
            ci.cancel();
        }
    }

    /**
     * Skips the ambient-occlusion setup for a culled vertical face. This only
     * saves work; the face cancellation above already prevents the draw.
     */
    @Redirect(method = {
            "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithAmbientOcclusion" },
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/block/Block;shouldSideBeRendered(Lnet/minecraft/world/IBlockAccess;IIII)Z",
                    remap = true),
            remap = true)
    private boolean tfcpfix$skipHiddenSide(Block block, IBlockAccess world,
            int x, int y, int z, int side) {
        if (side == 0 && tfcpfix$skipFaceYNeg) {
            return false;
        }
        if (side == 1 && tfcpfix$skipFaceYPos) {
            return false;
        }
        return block.shouldSideBeRendered(world, x, y, z, side);
    }
}
