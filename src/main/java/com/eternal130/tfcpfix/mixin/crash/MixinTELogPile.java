package com.eternal130.tfcpfix.mixin.crash;

import java.util.Queue;

import com.dunk.tfc.Core.Vector3f;
import com.dunk.tfc.TileEntities.TELogPile;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

/**
 * The pile places vanilla fire around itself when it is lit. Vanilla fire
 * deletes itself during onBlockAdded when it has neither a solid top face
 * below nor a flammable neighbour. That deletion notifies the pile, which
 * queues the same position again, and the mutual recursion eventually
 * overflows the stack. Never place fire that vanilla would immediately
 * delete. The extinguish method also keeps the north branch on the pile's own
 * x coordinate so it clears the fire rather than the block beside it.
 */
@Mixin(value = TELogPile.class, remap = false)
public abstract class MixinTELogPile extends TileEntity {
    @Shadow
    public boolean isOnFire;

    /**
     * Places only fire that can survive vanilla's own onBlockAdded test. The
     * canPlaceBlockAt check is the same survival test, so fire that would be
     * deleted as soon as it is placed is skipped.
     *
     * @author TFCP Fix
     * @reason Prevent placement and deletion from recursing through the pile.
     */
    @Overwrite
    private void setOnFire(Queue<Vector3f> blocksOnFire) {
        while (blocksOnFire.size() > 0) {
            Vector3f blockOnFire = blocksOnFire.poll();
            if (worldObj.getBlock((int) blockOnFire.x, (int) blockOnFire.y, (int) blockOnFire.z) != Blocks.fire
                    && worldObj.getBlock((int) blockOnFire.x, (int) blockOnFire.y - 1,
                            (int) blockOnFire.z) != Blocks.air
                    && Blocks.fire.canPlaceBlockAt(worldObj, (int) blockOnFire.x, (int) blockOnFire.y,
                            (int) blockOnFire.z)) {
                worldObj.setBlock((int) blockOnFire.x, (int) blockOnFire.y, (int) blockOnFire.z, Blocks.fire);
                worldObj.markBlockForUpdate((int) blockOnFire.x, (int) blockOnFire.y, (int) blockOnFire.z);
            }
        }
    }

    /**
     * Clears the fire around the pile. The north branch uses xCoord so it
     * clears the fire north of the pile, not the block east of it.
     *
     * @author TFCP Fix
     * @reason Clear the correct block in the north branch.
     */
    @Overwrite
    public void extinguishFire() {
        if (isOnFire) {
            if (worldObj.getBlock(xCoord + 1, yCoord, zCoord) == Blocks.fire) {
                worldObj.setBlockToAir(xCoord + 1, yCoord, zCoord);
                worldObj.markBlockForUpdate(xCoord + 1, yCoord, zCoord);
            }
            if (worldObj.getBlock(xCoord - 1, yCoord, zCoord) == Blocks.fire) {
                worldObj.setBlockToAir(xCoord - 1, yCoord, zCoord);
                worldObj.markBlockForUpdate(xCoord - 1, yCoord, zCoord);
            }
            if (worldObj.getBlock(xCoord, yCoord, zCoord + 1) == Blocks.fire) {
                worldObj.setBlockToAir(xCoord, yCoord, zCoord + 1);
                worldObj.markBlockForUpdate(xCoord, yCoord, zCoord + 1);
            }
            if (worldObj.getBlock(xCoord, yCoord, zCoord - 1) == Blocks.fire) {
                worldObj.setBlockToAir(xCoord, yCoord, zCoord - 1);
                worldObj.markBlockForUpdate(xCoord, yCoord, zCoord - 1);
            }
            if (worldObj.getBlock(xCoord, yCoord + 1, zCoord) == Blocks.fire) {
                worldObj.setBlockToAir(xCoord, yCoord + 1, zCoord);
                worldObj.markBlockForUpdate(xCoord, yCoord + 1, zCoord);
            }
            if (worldObj.getBlock(xCoord, yCoord - 1, zCoord) == Blocks.fire) {
                worldObj.setBlockToAir(xCoord, yCoord - 1, zCoord);
                worldObj.markBlockForUpdate(xCoord, yCoord - 1, zCoord);
            }
            isOnFire = false;
        }
    }
}
