package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.Blocks.Vanilla.BlockCustomLeaves;
import com.dunk.tfc.TerraFirmaCraft;
import com.eternal130.tfcpfix.core.LeafCull;
import net.minecraft.block.Block;
import net.minecraft.util.Facing;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * In Fast graphics the face between two leaf blocks of the same type cannot
 * be seen when both Fast textures are fully opaque. The check reads the wood
 * names of the instance so the offset wood table of the second leaf block
 * needs no constructor injection.
 */
@Mixin(value = BlockCustomLeaves.class, remap = false)
public class MixinBlockCustomLeavesCull {
    @Shadow
    protected String[] woodNames;

    /** Woods whose Fast texture has transparent pixels and keeps its faces. */
    @Unique
    private static final String[] FAST_HOLES = {"Joshua"};

    /**
     * Preserves the original bounds checks and opaque fallback, and adds the
     * Fast leaf-to-leaf cull before the opaque check.
     *
     * @author TFCP Fix
     * @reason Fast graphics can skip faces hidden by the same opaque leaf block.
     */
    @Overwrite(remap = true)
    public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
        Block self = (Block) (Object) this;
        Block block = world.getBlock(x, y, z);
        if (side == 0 && self.getBlockBoundsMinY() > 0.0D) {
            return true;
        } else if (side == 1 && self.getBlockBoundsMaxY() < 1.0D) {
            return true;
        } else if (side == 2 && self.getBlockBoundsMinZ() > 0.0D) {
            return true;
        } else if (side == 3 && self.getBlockBoundsMaxZ() < 1.0D) {
            return true;
        } else if (side == 4 && self.getBlockBoundsMinX() > 0.0D) {
            return true;
        } else if (side == 5 && self.getBlockBoundsMaxX() < 1.0D) {
            return true;
        }
        if (block == self) {
            boolean fancy = TerraFirmaCraft.proxy.getGraphicsLevel();
            if (!fancy) {
                boolean selfOpaque = fastTextureIsOpaque(world.getBlockMetadata(
                        x - Facing.offsetsXForSide[side],
                        y - Facing.offsetsYForSide[side],
                        z - Facing.offsetsZForSide[side]));
                boolean neighbourOpaque = fastTextureIsOpaque(world.getBlockMetadata(x, y, z));
                if (LeafCull.shouldCull(fancy, true, selfOpaque, neighbourOpaque)) {
                    return false;
                }
            }
        }
        return !block.isOpaqueCube();
    }

    /** Reads the instance's current wood table so offset blocks stay correct. */
    @Unique
    private boolean fastTextureIsOpaque(int meta) {
        return LeafCull.fastTextureIsOpaque(this.woodNames, meta, FAST_HOLES);
    }
}
