package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.Blocks.Flora.BlockFruitLeaves;
import com.dunk.tfc.TerraFirmaCraft;
import net.minecraft.block.Block;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * Every Fast texture of a fruit-leaf block is fully opaque, so in Fast
 * graphics the face between two of these blocks cannot be seen. Every other
 * face is left as it was.
 */
@Mixin(value = BlockFruitLeaves.class, remap = false)
public class MixinBlockFruitLeavesCull {
    /**
     * @author TFCP Fix
     * @reason Fast graphics can skip faces hidden by the same fruit-leaf block.
     */
    @Overwrite(remap = true)
    public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
        Block self = (Block) (Object) this;
        return !(!TerraFirmaCraft.proxy.getGraphicsLevel() && world.getBlock(x, y, z) == self);
    }
}
