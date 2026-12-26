package com.eternal130.tfcpfix.client;

import com.dunk.tfc.Blocks.Terrain.BlockOre;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

/**
 * Resolves the centre chunk and its four horizontal neighbours lazily while
 * the section and boundary scans ask whether each cube is a skippable opaque
 * standard cube. Neighbour chunks are only fetched when a boundary scan
 * actually reaches them.
 */
public final class SectionCubeAccess implements SolidSectionRules.CubeAccess {
    private final World world;
    private final int baseChunkX;
    private final int baseChunkZ;
    private final Chunk center;
    private final Chunk[] neighbors = new Chunk[4];
    private final boolean[] neighborLoaded = new boolean[4];

    public SectionCubeAccess(World world, Chunk center, int chunkX, int chunkZ) {
        this.world = world;
        this.center = center;
        this.baseChunkX = chunkX;
        this.baseChunkZ = chunkZ;
    }

    @Override
    public boolean isAllowed(int chunkX, int chunkZ, int localX, int worldY, int localZ) {
        Chunk chunk;
        if (chunkX == baseChunkX && chunkZ == baseChunkZ) {
            chunk = center;
        } else if (chunkX == baseChunkX - 1 && chunkZ == baseChunkZ) {
            chunk = neighbor(0, chunkX, chunkZ);
        } else if (chunkX == baseChunkX + 1 && chunkZ == baseChunkZ) {
            chunk = neighbor(1, chunkX, chunkZ);
        } else if (chunkX == baseChunkX && chunkZ == baseChunkZ - 1) {
            chunk = neighbor(2, chunkX, chunkZ);
        } else if (chunkX == baseChunkX && chunkZ == baseChunkZ + 1) {
            chunk = neighbor(3, chunkX, chunkZ);
        } else {
            return false;
        }
        if (chunk == null) {
            return false;
        }
        Block block = chunk.getBlock(localX, worldY, localZ);
        int meta = chunk.getBlockMetadata(localX, worldY, localZ);
        return SolidSectionRules.isAllowedSolidCube(
                block.getRenderType() == 0,
                block.isOpaqueCube(),
                block.renderAsNormalBlock(),
                block.getLightValue() == 0,
                block.getRenderBlockPass() == 0,
                block.hasTileEntity(meta),
                block instanceof BlockOre);
    }

    private Chunk neighbor(int index, int chunkX, int chunkZ) {
        if (!neighborLoaded[index]) {
            neighborLoaded[index] = true;
            neighbors[index] = world.getChunkFromChunkCoords(chunkX, chunkZ);
        }
        return neighbors[index];
    }
}
