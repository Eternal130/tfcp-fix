package com.eternal130.tfcpfix.mixin.performance;

import java.util.List;

import com.dunk.tfc.Blocks.BlockDetailed;
import com.dunk.tfc.TileEntities.TEDetailed;
import com.eternal130.tfcpfix.core.VoxelRuns;

import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;

/**
 * Adds one collision box per merged run of solid voxels instead of one per
 * voxel. The query is widened by one voxel on every side; the intersection
 * test then keeps exactly the boxes the entity can touch. The block bounds are
 * restored to the selected voxel for the outline, as the per-voxel loop did.
 */
@Mixin(value = BlockDetailed.class, remap = false)
public class MixinBlockDetailedCollision {
    /**
     * @author TFCP Fix
     * @reason A detailed block would otherwise add a collision box for each
     *         solid voxel and set the block bounds once per voxel.
     */
    @Overwrite(remap = true)
    public void addCollisionBoxesToList(World world, int i, int j, int k, AxisAlignedBB aabb, List list,
            Entity entity) {
        TileEntity tile = world.getTileEntity(i, j, k);
        if (!(tile instanceof TEDetailed)) {
            return;
        }
        TEDetailed te = (TEDetailed) tile;
        double div = 1d / 8;
        int x0 = voxelOf(aabb.minX - i, -1);
        int x1 = voxelOf(aabb.maxX - i, 1);
        int y0 = voxelOf(aabb.minY - j, -1);
        int y1 = voxelOf(aabb.maxY - j, 1);
        int z0 = voxelOf(aabb.minZ - k, -1);
        int z1 = voxelOf(aabb.maxZ - k, 1);
        if (x0 <= x1 && y0 <= y1 && z0 <= z1) {
            int[] boxes = VoxelRuns.boxes(te.data, x0, y0, z0, x1, y1, z1);
            for (int b = 0; b < boxes.length; b += 6) {
                AxisAlignedBB box = AxisAlignedBB.getBoundingBox(
                        i + boxes[b] * div, j + boxes[b + 1] * div, k + boxes[b + 2] * div,
                        i + (boxes[b + 3] + 1) * div, j + (boxes[b + 4] + 1) * div,
                        k + (boxes[b + 5] + 1) * div);
                if (aabb.intersectsWith(box)) {
                    list.add(box);
                }
            }
        }
        ((BlockDetailed) (Object) this).setBlockBoundsBasedOnSelection(world, i, j, k);
    }

    /**
     * The voxel a block-local coordinate falls in, widened by one voxel in the
     * given direction and kept inside the 0..7 range.
     */
    @Unique
    private static int voxelOf(double local, int widen) {
        return Math.max(0, Math.min(7, (int) Math.floor(local * 8) + widen));
    }
}
