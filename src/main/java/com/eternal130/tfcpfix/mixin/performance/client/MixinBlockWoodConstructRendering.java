package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.Blocks.BlockWoodConstruct;
import com.eternal130.tfcpfix.core.WoodConstructFaces;

import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * Answers the block's side check from the face mask the wood-construct
 * renderer set for the plank it is drawing. Without a mask every face is
 * visible, so the breaking overlay and the merged-slab draws keep all six.
 */
@Mixin(value = BlockWoodConstruct.class, remap = false)
public class MixinBlockWoodConstructRendering {
    /**
     * @author TFCP Fix
     * @reason The plank being drawn already knows which of its faces can be
     *         seen, so the world-based side check is not needed for it.
     */
    @Overwrite(remap = true)
    public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
        int mask = WoodConstructFaces.faceMask();
        return mask < 0 || ((mask >> side) & 1) != 0;
    }
}
