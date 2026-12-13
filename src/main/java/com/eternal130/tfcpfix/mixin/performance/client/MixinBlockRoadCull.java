package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.Blocks.BlockRoad;
import com.eternal130.tfcpfix.core.RoadFaceCulling;

import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * Reads the per-layer face mask the road renderer sets while it draws one
 * layer. Outside that draw the mask is 0, so every face renders as before.
 */
@Mixin(value = BlockRoad.class, remap = false)
public class MixinBlockRoadCull {
    /**
     * @author TFCP Fix
     * @reason Only the faces not covered by the layer above, the ground or a
     *         neighbouring road need to be drawn.
     */
    @Overwrite(remap = true)
    public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
        return !RoadFaceCulling.isCulled(side);
    }
}
