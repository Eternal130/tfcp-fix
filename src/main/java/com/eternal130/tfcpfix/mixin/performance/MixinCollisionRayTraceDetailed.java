package com.eternal130.tfcpfix.mixin.performance;

import java.util.BitSet;
import java.util.List;

import com.dunk.tfc.Blocks.BlockDetailed;
import com.dunk.tfc.Core.CollisionRayTraceDetailed;
import com.dunk.tfc.TileEntities.TEDetailed;
import com.eternal130.tfcpfix.core.VoxelRay;

import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * Runs the exact per-voxel ray test only on the carved block's solid voxels
 * that the view segment can actually touch. The candidate test admits every
 * voxel the exact test could accept, so the nearest hit and the reported face
 * are unchanged; only voxels the segment misses are skipped.
 */
@Mixin(value = CollisionRayTraceDetailed.class, remap = false)
public class MixinCollisionRayTraceDetailed {
    /**
     * @author TFCP Fix
     * @reason A detailed block can hold up to 512 voxels, and the exact slab
     *         test is skipped for the voxels the segment cannot reach.
     */
    @Overwrite(remap = false)
    public static List<Object[]> rayTraceSubBlocks(BlockDetailed construct, Vec3 player, Vec3 view, int i, int j,
            int k, List<Object[]> returns, BitSet data, TEDetailed te) {
        int d = 8;
        float div = 1f / d;

        for (int subX = 0; subX < 8; subX++) {
            for (int subZ = 0; subZ < 8; subZ++) {
                for (int subY = 0; subY < 8; subY++) {
                    if (te.data.get((subX * 8 + subZ) * 8 + subY)
                            && VoxelRay.touches(subX, subY, subZ, player.xCoord, player.yCoord, player.zCoord,
                                    view.xCoord - player.xCoord, view.yCoord - player.yCoord,
                                    view.zCoord - player.zCoord)) {
                        float minX = subX * div;
                        float maxX = minX + div;
                        float minY = subY * div;
                        float maxY = minY + div;
                        float minZ = subZ * div;
                        float maxZ = minZ + div;

                        Object[] ret = construct.rayTraceBound(
                                AxisAlignedBB.getBoundingBox(minX, minY, minZ, maxX, maxY, maxZ),
                                i, j, k, player, view);
                        if (ret != null) {
                            returns.add(new Object[] {ret[0], ret[1], ret[2], subX, subY, subZ});
                        }
                    }
                }
            }
        }
        return returns;
    }
}
