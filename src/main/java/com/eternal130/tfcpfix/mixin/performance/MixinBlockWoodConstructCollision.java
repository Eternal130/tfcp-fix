package com.eternal130.tfcpfix.mixin.performance;

import java.util.List;

import com.dunk.tfc.Blocks.BlockWoodConstruct;
import com.dunk.tfc.TileEntities.TEWoodConstruct;
import com.eternal130.tfcpfix.core.PlankBoxes;

import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * Replaces the per-plank collision loops with the cached shared boxes. Entity
 * collision gets a fresh copy in world coordinates for every box it can touch;
 * the ray trace, which only reads block-local boxes, gets the cache directly.
 */
@Mixin(value = BlockWoodConstruct.class, remap = false)
public class MixinBlockWoodConstructCollision {
    /**
     * @author TFCP Fix
     * @reason The tile entity already holds one box per plank, so the old
     *         per-plank loop can reuse it instead of rebuilding every box.
     */
    @Overwrite(remap = true)
    public void addCollisionBoxesToList(World world, int i, int j, int k, AxisAlignedBB aabb, List list, Entity entity) {
        TEWoodConstruct te = (TEWoodConstruct) world.getTileEntity(i, j, k);
        // The cached boxes are shared, so every caller gets its own copy in world coordinates.
        for (Object[] wrapper : ((PlankBoxes) te).plankBoxes()) {
            AxisAlignedBB box = (AxisAlignedBB) wrapper[0];
            AxisAlignedBB inWorld = AxisAlignedBB.getBoundingBox(box.minX + i, box.minY + j, box.minZ + k, box.maxX + i, box.maxY + j, box.maxZ + k);
            if (aabb.intersectsWith(inWorld)) {
                list.add(inWorld);
            }
        }
    }

    /**
     * @author TFCP Fix
     * @reason The ray trace only reads the boxes and expects block-local
     *         coordinates, so the shared cache can be added as it is.
     */
    @Overwrite(remap = false)
    public void addCollisionBoxesToList(World world, int i, int j, int k, List list) {
        TEWoodConstruct te = (TEWoodConstruct) world.getTileEntity(i, j, k);
        for (Object[] box : ((PlankBoxes) te).plankBoxes()) {
            list.add(box);
        }
    }
}
