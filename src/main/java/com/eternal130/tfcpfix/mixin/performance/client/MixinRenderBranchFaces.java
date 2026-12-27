package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.Blocks.Flora.BlockBranch;
import com.dunk.tfc.Render.Blocks.RenderBranch;
import com.eternal130.tfcpfix.client.FaceSkipControl;
import com.eternal130.tfcpfix.core.BranchFaceCulling;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.world.IBlockAccess;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Skips the branch faces that lie inside their source block. The chain box and
 * the small nub are both drawn from the block centre toward the source, so the
 * face toward the source can be skipped when the source covers that centre
 * plane. The nub's opposite face stays visible.
 */
@Mixin(value = RenderBranch.class, remap = false)
public class MixinRenderBranchFaces {
    /**
     * Sets the switches around the chain-box draw. The renderer resets its
     * static top/bottom state here; the flags are set next to that state and
     * cleared as soon as the draw returns.
     */
    @Inject(method = "renderWorldBlock",
            at = @At(value = "FIELD",
                    target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;staticTopBottom:Z",
                    opcode = Opcodes.PUTFIELD, ordinal = 0, shift = At.Shift.AFTER,
                    remap = false),
            remap = false)
    private void tfcpfix$setChainBoxFaces(
            CallbackInfoReturnable<Boolean> ci,
            @Local(name = "world") IBlockAccess world,
            @Local(name = "x") int x,
            @Local(name = "y") int y,
            @Local(name = "z") int z,
            @Local(name = "handled") boolean handled,
            @Local(name = "branch") BlockBranch branch,
            @Local(name = "meta") int meta,
            @Local(name = "renderblocks") RenderBlocks renderblocks) {
        boolean covers = !renderblocks.renderAllFaces && handled
                && tfcpfix$sourceCoversEnd(world, branch, x, y, z, meta);
        ((FaceSkipControl) renderblocks).setSkipFaces(
                BranchFaceCulling.skipYNeg(covers, branch.getSourceY()),
                BranchFaceCulling.skipYPos(covers, branch.getSourceY()));
    }

    @Inject(method = "renderWorldBlock",
            at = @At(value = "FIELD",
                    target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;staticTopBottom:Z",
                    opcode = Opcodes.PUTFIELD, ordinal = 1, shift = At.Shift.AFTER,
                    remap = false),
            remap = false)
    private void tfcpfix$clearChainBoxFaces(
            CallbackInfoReturnable<Boolean> ci,
            @Local(name = "renderblocks") RenderBlocks renderblocks) {
        ((FaceSkipControl) renderblocks).setSkipFaces(false, false);
    }

    /**
     * Sets the switches around the nub draw. The nub is centred inside the
     * chain box, which always runs toward the source, so only the nub's face
     * toward the source is hidden; its face toward the tip stays.
     */
    @Inject(method = "renderWorldBlock",
            at = @At(value = "INVOKE",
                    target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;setOverrideBlockTexture(Lnet/minecraft/util/IIcon;)V",
                    shift = At.Shift.AFTER, remap = true),
            remap = false)
    private void tfcpfix$setNubFaces(
            CallbackInfoReturnable<Boolean> ci,
            @Local(name = "handled") boolean handled,
            @Local(name = "branch") BlockBranch branch,
            @Local(name = "renderblocks") RenderBlocks renderblocks) {
        boolean skip = !renderblocks.renderAllFaces && handled;
        ((FaceSkipControl) renderblocks).setSkipFaces(
                BranchFaceCulling.skipYNeg(skip, branch.getSourceY()),
                BranchFaceCulling.skipYPos(skip, branch.getSourceY()));
    }

    @Inject(method = "renderWorldBlock",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/RenderBlocks;clearOverrideBlockTexture()V",
                    ordinal = 1, shift = At.Shift.BEFORE, remap = true),
            remap = false)
    private void tfcpfix$clearNubFaces(
            CallbackInfoReturnable<Boolean> ci,
            @Local(name = "renderblocks") RenderBlocks renderblocks) {
        ((FaceSkipControl) renderblocks).setSkipFaces(false, false);
    }

    /**
     * True when the source block's geometry covers the chain box's face toward
     * it. An opaque cube always covers the plane. A branch covers it only when
     * it is the same kind of branch, points the same way, has the same
     * metadata and is not thinner: a normal branch covers an end block's face,
     * but an end block is drawn at half width and never covers a normal one.
     */
    @Unique
    private static boolean tfcpfix$sourceCoversEnd(IBlockAccess world, BlockBranch branch,
            int x, int y, int z, int meta) {
        int sourceX = x + branch.getSourceX();
        int sourceY = y + branch.getSourceY();
        int sourceZ = z + branch.getSourceZ();
        Block source = world.getBlock(sourceX, sourceY, sourceZ);
        if (source.isOpaqueCube()) {
            return BranchFaceCulling.coversEnd(true, false, false, false, false);
        }
        if (!(source instanceof BlockBranch)) {
            return false;
        }
        BlockBranch sourceBranch = (BlockBranch) source;
        boolean sameBranch = sourceBranch.getClass() == branch.getClass()
                && sourceBranch.getBlockNum() == branch.getBlockNum();
        boolean sameDirectionAndMeta = sourceBranch.getSourceX() == branch.getSourceX()
                && sourceBranch.getSourceY() == branch.getSourceY()
                && sourceBranch.getSourceZ() == branch.getSourceZ()
                && world.getBlockMetadata(sourceX, sourceY, sourceZ) == meta;
        return BranchFaceCulling.coversEnd(false, sameBranch,
                branch.isEnd(), sourceBranch.isEnd(), sameDirectionAndMeta);
    }
}
