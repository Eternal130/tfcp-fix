package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.Blocks.Flora.BlockBranch;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * Culls branch faces against full opaque neighbours. Thin branches, leaves and
 * other partial blocks must keep their faces so the canopy has no gaps.
 */
@Mixin(value = BlockBranch.class, remap = false)
public class MixinBlockBranchCull {
    /**
     * @author TFCP Fix
     * @reason Faces next to a full opaque cube are hidden and need no draw.
     */
    @Overwrite(remap = true)
    public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
        return !world.getBlock(x, y, z).isOpaqueCube();
    }
}
