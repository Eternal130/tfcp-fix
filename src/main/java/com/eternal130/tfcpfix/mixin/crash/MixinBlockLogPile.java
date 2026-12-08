package com.eternal130.tfcpfix.mixin.crash;

import java.util.Random;

import com.dunk.tfc.Blocks.BlockChimney;
import com.dunk.tfc.Blocks.BlockLogPile;
import com.dunk.tfc.Core.TFC_Time;
import com.dunk.tfc.TileEntities.TEChimney;
import com.dunk.tfc.TileEntities.TEFirepit;
import com.dunk.tfc.TileEntities.TELogPile;
import com.dunk.tfc.api.TFCBlocks;
import com.dunk.tfc.api.TFCOptions;
import com.eternal130.tfcpfix.compat.RailcraftCompat;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * TFC+'s log pile doubles as the beehive kiln controller. Its shape test and
 * tick logic check for air and fire around the pile. Railcraft's invisible
 * heat block replaces fire in those positions, so both methods must treat it
 * as fire while keeping the kiln shape and ignition behavior unchanged.
 */
@Mixin(value = BlockLogPile.class, remap = false)
public class MixinBlockLogPile {
    /**
     * Reports whether the pile can catch fire. A valid kiln shape makes the
     * pile non-flammable, which is what stops vanilla fire from consuming it;
     * every opening must therefore accept air, fire, or a Railcraft heat block.
     *
     * @author TFCP Fix
     * @reason Railcraft hidden heat blocks must count as fire in the kiln shape.
     */
    @Overwrite
    public boolean isFlammable(IBlockAccess world, int x, int y, int z, ForgeDirection face) {
        // Check to see if we have the conditions for the new kiln
        boolean passedCheck = false;
        if (world.getBlock(x, y + 1, z) != Blocks.air && world.getBlock(x, y + 1, z) != Blocks.fire
                && !RailcraftCompat.isHiddenHeatBlock(world.getBlock(x, y + 1, z))) {
            return true;
        }
        if ((world.getBlock(x - 1, y, z) == Blocks.air || world.getBlock(x - 1, y, z) == Blocks.fire
                || RailcraftCompat.isHiddenHeatBlock(world.getBlock(x - 1, y, z)))
                && world.getBlock(x + 1, y, z) != TFCBlocks.logPile
                && !Blocks.fire.canCatchFire(world, x + 1, y, z, ForgeDirection.WEST)
                && world.getBlock(x, y, z - 1) != TFCBlocks.logPile
                && !Blocks.fire.canCatchFire(world, x, y, z - 1, ForgeDirection.SOUTH)
                && world.getBlock(x, y, z + 1) != TFCBlocks.logPile
                && !Blocks.fire.canCatchFire(world, x, y, z + 1, ForgeDirection.NORTH)) {
            passedCheck = true;
        } else if ((world.getBlock(x + 1, y, z) == Blocks.air || world.getBlock(x + 1, y, z) == Blocks.fire
                || RailcraftCompat.isHiddenHeatBlock(world.getBlock(x + 1, y, z)))
                && world.getBlock(x - 1, y, z) != TFCBlocks.logPile
                && !Blocks.fire.canCatchFire(world, x - 1, y, z, ForgeDirection.EAST)
                && world.getBlock(x, y, z - 1) != TFCBlocks.logPile
                && !Blocks.fire.canCatchFire(world, x, y, z - 1, ForgeDirection.SOUTH)
                && world.getBlock(x, y, z + 1) != TFCBlocks.logPile
                && !Blocks.fire.canCatchFire(world, x, y, z + 1, ForgeDirection.NORTH)) {
            passedCheck = true;
        } else if ((world.getBlock(x, y, z - 1) == Blocks.air || world.getBlock(x, y, z - 1) == Blocks.fire
                || RailcraftCompat.isHiddenHeatBlock(world.getBlock(x, y, z - 1)))
                && world.getBlock(x + 1, y, z) != TFCBlocks.logPile
                && !Blocks.fire.canCatchFire(world, x + 1, y, z, ForgeDirection.WEST)
                && world.getBlock(x - 1, y, z) != TFCBlocks.logPile
                && !Blocks.fire.canCatchFire(world, x - 1, y, z, ForgeDirection.EAST)
                && world.getBlock(x, y, z + 1) != TFCBlocks.logPile
                && !Blocks.fire.canCatchFire(world, x, y, z + 1, ForgeDirection.NORTH)) {
            passedCheck = true;
        } else if ((world.getBlock(x, y, z + 1) == Blocks.air || world.getBlock(x, y, z + 1) == Blocks.fire
                || RailcraftCompat.isHiddenHeatBlock(world.getBlock(x, y, z + 1)))
                && world.getBlock(x, y, z - 1) != TFCBlocks.logPile
                && !Blocks.fire.canCatchFire(world, x, y, z - 1, ForgeDirection.SOUTH)
                && world.getBlock(x + 1, y, z) != TFCBlocks.logPile
                && !Blocks.fire.canCatchFire(world, x + 1, y, z, ForgeDirection.WEST)
                && world.getBlock(x - 1, y, z) != TFCBlocks.logPile
                && !Blocks.fire.canCatchFire(world, x - 1, y, z, ForgeDirection.EAST)) {
            passedCheck = true;
        }
        if (passedCheck) {
            // We check if we have a valid kiln shape
            for (int y2 = 1; y2 <= 4 && passedCheck; y2++) {
                for (int i = -2; i <= 2 && passedCheck; i++) {
                    for (int j = -2; j <= 2 && passedCheck; j++) {
                        if (y2 == 2 || y2 == 3) {
                            Block b = world.getBlock(x + i, y + y2, z + j);
                            if (i * j == 4 || i * j == -4) {
                                continue;
                            }
                            if (Math.abs(i) == 2 || Math.abs(j) == 2) {
                                if (Blocks.fire.canCatchFire(world, x + i, y + y2, z + j,
                                        (i == -2 ? ForgeDirection.EAST
                                                : (i == 2 ? ForgeDirection.WEST
                                                        : (j == -2 ? ForgeDirection.SOUTH : ForgeDirection.NORTH))))
                                        || (!b.isSideSolid(world, x + i, y + y2, z + j,
                                                (i == -2 ? ForgeDirection.EAST
                                                        : (i == 2 ? ForgeDirection.WEST
                                                                : (j == -2 ? ForgeDirection.SOUTH
                                                                        : ForgeDirection.NORTH)))))) {
                                    passedCheck = false;
                                }
                            } else if (b != TFCBlocks.pottery && b != Blocks.air && b != Blocks.fire
                                    && !RailcraftCompat.isHiddenHeatBlock(b)) {
                                passedCheck = false;
                            }
                        } else {
                            Block b = world.getBlock(x + i, y + y2, z + j);
                            if (Math.abs(i) == 2 || Math.abs(j) == 2) {
                                // Outer ring positions are not checked at this layer.
                            } else if (i != 0 || j != 0) {
                                if (Blocks.fire.canCatchFire(world, x + i, y + y2, z + j,
                                        y2 == 0 ? ForgeDirection.UP : ForgeDirection.DOWN)
                                        || !b.isNormalCube(world, x + i, y + y2, z + j)) {
                                    passedCheck = false;
                                }
                            } else if (y2 == 4) {
                                if (!((b instanceof BlockChimney)
                                        && ((TEChimney) world.getTileEntity(x + i, y + y2, z + j))
                                                .canChimneySeeSky())) {
                                    passedCheck = false;
                                }
                            } else {
                                if (b != Blocks.air && b != Blocks.fire && !RailcraftCompat.isHiddenHeatBlock(b)) {
                                    passedCheck = false;
                                }
                            }
                        }
                    }
                }
            }
        }
        if (passedCheck) {
            return false;
        }
        return true;
    }

    /**
     * Ignites a full kiln and consumes the last log of a one-log pile when a
     * firepit, fire, or Railcraft heat block is adjacent. The remaining logic
     * finishes charcoal production on schedule.
     *
     * @author TFCP Fix
     * @reason Railcraft hidden heat blocks must count as fire for ignition.
     */
    @Overwrite(remap = true)
    public void updateTick(World world, int x, int y, int z, Random rand) {
        if (!world.isRemote && world.getTileEntity(x, y, z) instanceof TELogPile) {
            TELogPile te = (TELogPile) world.getTileEntity(x, y, z);
            BlockLogPile pile = (BlockLogPile) (Object) this;

            Block b1, b2, b3, b4;
            b1 = world.getBlock(x - 1, y, z);
            b2 = world.getBlock(x + 1, y, z);
            b3 = world.getBlock(x, y, z - 1);
            b4 = world.getBlock(x, y, z + 1);
            if (te.getNumberOfLogs() == 16 && (b1 == Blocks.fire || RailcraftCompat.isHiddenHeatBlock(b1))
                    || (b2 == Blocks.fire || RailcraftCompat.isHiddenHeatBlock(b2))
                    || (b3 == Blocks.fire || RailcraftCompat.isHiddenHeatBlock(b3))
                    || (b4 == Blocks.fire || RailcraftCompat.isHiddenHeatBlock(b4))) {
                if (!te.isOnFire) {
                    te.activateCharcoal();
                }
            }
            if (te.getNumberOfLogs() == 1) {
                if ((world.getBlock(x - 1, y, z) == TFCBlocks.firepit
                        && ((TEFirepit) world.getTileEntity(x - 1, y, z)).fireTemp > 100)
                        || world.getBlock(x - 1, y, z) == Blocks.fire
                        || RailcraftCompat.isHiddenHeatBlock(world.getBlock(x - 1, y, z))) {
                    te.clearContents();
                    world.setBlock(x, y, z, Blocks.fire);
                    if (world.getBlock(x + 1, y, z) == pile) {
                        pile.updateTick(world, x + 1, y, z, rand);
                    }
                    return;
                } else if ((world.getBlock(x + 1, y, z) == TFCBlocks.firepit
                        && ((TEFirepit) world.getTileEntity(x + 1, y, z)).fireTemp > 100)
                        || world.getBlock(x + 1, y, z) == Blocks.fire
                        || RailcraftCompat.isHiddenHeatBlock(world.getBlock(x + 1, y, z))) {
                    te.clearContents();
                    world.setBlock(x, y, z, Blocks.fire);
                    if (world.getBlock(x - 1, y, z) == pile) {
                        pile.updateTick(world, x - 1, y, z, rand);
                    }
                    return;
                } else if ((world.getBlock(x, y, z - 1) == TFCBlocks.firepit
                        && ((TEFirepit) world.getTileEntity(x, y, z - 1)).fireTemp > 100)
                        || world.getBlock(x, y, z - 1) == Blocks.fire
                        || RailcraftCompat.isHiddenHeatBlock(world.getBlock(x, y, z - 1))) {
                    te.clearContents();
                    world.setBlock(x, y, z, Blocks.fire);
                    if (world.getBlock(x, y, z + 1) == pile) {
                        pile.updateTick(world, x, y, z + 1, rand);
                    }
                    return;
                } else if ((world.getBlock(x, y, z + 1) == TFCBlocks.firepit
                        && ((TEFirepit) world.getTileEntity(x, y, z + 1)).fireTemp > 100)
                        || world.getBlock(x, y, z + 1) == Blocks.fire
                        || RailcraftCompat.isHiddenHeatBlock(world.getBlock(x, y, z + 1))) {
                    te.clearContents();
                    world.setBlock(x, y, z, Blocks.fire);
                    if (world.getBlock(x, y, z - 1) == pile) {
                        pile.updateTick(world, x, y, z - 1, rand);
                    }
                    return;
                }
            }
            if (te.isOnFire && te.fireTimer + TFCOptions.charcoalPitBurnTime < TFC_Time.getTotalHours()) {
                te.createCharcoal(x, y, z, true);
            }
        }
    }
}
