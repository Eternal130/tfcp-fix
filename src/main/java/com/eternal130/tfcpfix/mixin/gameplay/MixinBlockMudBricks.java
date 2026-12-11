package com.eternal130.tfcpfix.mixin.gameplay;

import java.util.Random;

import com.dunk.tfc.Blocks.BlockMudBricks;
import com.dunk.tfc.Core.TFC_Core;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Mud bricks only checked for touching water when the block was exposed to
 * rain. A wall beside a pond, a flooded cellar or any covered brick therefore
 * stayed brick forever. The water-neighbour scan already runs on the server, so
 * drop the rain gate and let every random tick look for water.
 */
@Mixin(value = BlockMudBricks.class, remap = false)
public abstract class MixinBlockMudBricks {
    @Shadow
    private Block sourceDirt;

    /**
     * Converts the bricks whenever a direct neighbour is water, regardless of
     * whether rain can reach the block.
     *
     * @author TFCP Fix
     * @reason Mud bricks must check for water even when they are not rained on.
     */
    @Overwrite(remap = true)
    public void updateTick(World world, int x, int y, int z, Random rand) {
        if (!world.isRemote) {
            for (int i = -1; i < 2; i++) {
                for (int j = -1; j < 2; j++) {
                    for (int k = -1; k < 2; k++) {
                        if (!(y == 255 && j == 1) && !(y == 0 && j == -1) && (i * k == 0)
                                && !(j != 0 && i != k)) {
                            Block b = world.getBlock(x + i, y + j, z + k);
                            if (TFC_Core.isWater(b)) {
                                world.setBlock(x, y, z, sourceDirt,
                                        world.getBlockMetadata(x, y, z), 2);
                                world.scheduleBlockUpdate(x, y, z, sourceDirt, 5);
                            }
                        }
                    }
                }
            }
        }
    }
}
