package com.eternal130.tfcpfix.mixin.crash.client;

import com.dunk.tfc.Blocks.BlockRoof;
import com.dunk.tfc.Render.Blocks.RenderRoof;
import com.dunk.tfc.Render.RenderBlocksWithRotation;
import com.eternal130.tfcpfix.core.IconSourceRenderer;
import net.minecraft.block.Block;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Draws the block supporting a roof with the supporting block's own icon
 * instead of the roof icon at the render position.
 */
@Mixin(value = RenderRoof.class, remap = false)
public class MixinRenderRoof {
    /**
     * Replaces the supporting-block render call with one that reads the icon
     * from the supporting block's real y position. When a steep roof sits on
     * another steep roof, the supporting block is two blocks below the roof.
     */
    @Redirect(
            method = "renderWorldBlockWithRotation",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/dunk/tfc/Render/RenderBlocksWithRotation;renderStandardBlock(Lnet/minecraft/block/Block;III)Z",
                    ordinal = 5,
                    remap = true),
            remap = false)
    private boolean tfcpfix$renderAttachedBlock(RenderBlocksWithRotation renderer, Block under,
            int x, int y, int z, IBlockAccess world) {
        int underY = y - 1;
        if (world.getBlock(x, y - 1, z) instanceof BlockRoof) {
            int roofMeta = world.getBlockMetadata(x, y, z);
            int underMeta = world.getBlockMetadata(x, y - 1, z);
            if (((roofMeta & 7) + 2) % 4 != (underMeta & 7) % 4) {
                underY = y - 2;
            }
        }
        return ((IconSourceRenderer) renderer).renderStandardBlockWithIconSource(under, x, y, z, underY);
    }
}
