package com.eternal130.tfcpfix.mixin.performance;

import java.util.ArrayList;

import com.dunk.tfc.Blocks.Terrain.BlockOre;
import com.dunk.tfc.Core.TFC_Core;
import com.dunk.tfc.WorldGen.Generators.WorldGenLooseRocks;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * TFC+'s loose-rock core sample scans a 31x31x35 box with one blockExists and
 * getBlock lookup per cell, even though the whole box touches at most six
 * loaded chunks. Look up each loaded chunk once per column and read its block
 * and metadata directly, preserving the original scan order and result.
 */
@Mixin(value = WorldGenLooseRocks.class, remap = false)
public class MixinWorldGenLooseRocks {
    /**
     * @author TFCP Fix
     * @reason Avoids tens of thousands of world/chunk lookups per core sample.
     */
    @Overwrite(remap = false)
    private ItemStack getCoreSample(World world, int xCoord, int yCoord, int zCoord) {
        ArrayList<Item> coreSample = new ArrayList<Item>();
        ArrayList<ItemStack> coreSampleStacks = new ArrayList<ItemStack>();

        for (int x = -15; x < 16; ++x) {
            int worldX = xCoord + x;
            int chunkX = worldX >> 4;
            int localX = worldX & 15;
            for (int z = -15; z < 16; ++z) {
                int worldZ = zCoord + z;
                int chunkZ = worldZ >> 4;
                if (!world.getChunkProvider().chunkExists(chunkX, chunkZ)) {
                    continue;
                }
                Chunk chunk = world.getChunkFromChunkCoords(chunkX, chunkZ);
                if (chunk == null) {
                    continue;
                }
                int localZ = worldZ & 15;
                for (int y = yCoord; y > yCoord - 35; --y) {
                    if (y >= 0 && y < 256) {
                        Block block = chunk.getBlock(localX, y, localZ);
                        if (TFC_Core.isOre(block)) {
                            int m = chunk.getBlockMetadata(localX, y, localZ);
                            m += ((BlockOre) block).damageOffset;
                            Item dropped = ((BlockOre) block).getDroppedItem(m);
                            if (!coreSample.contains(dropped) && m != 14 && m != 15) {
                                coreSample.add(dropped);
                                coreSampleStacks.add(new ItemStack(dropped, 1, m));
                            }
                        }
                    }
                }
            }
        }

        if (!coreSampleStacks.isEmpty()) {
            return coreSampleStacks.get(world.rand.nextInt(coreSampleStacks.size()));
        }
        return null;
    }
}
