package com.eternal130.tfcpfix.core;

/**
 * Which voxels a stair block is made of. It names no Minecraft class so that
 * the standalone checks can call it.
 */
public final class StairShape {
    /**
     * The bit of each octant above mid-height, by half of x then half of z:
     * north-west, south-west, north-east, south-east.
     */
    private static final int[] OCTANT_ABOVE = { 4, 1, 2, 8 };

    private StairShape() {
    }

    /**
     * Whether the stair with this shape still has the voxel at subX, subY,
     * subZ, each 0 to 7. A stair is eight octants, and its shape has a bit
     * for each octant that stair mode took away (BlockStair): the four
     * octants above mid-height are bits 1, 2, 4 and 8, the four below are
     * the same bits times 16.
     */
    public static boolean hasVoxel(long shape, int subX, int subY, int subZ) {
        int octant = OCTANT_ABOVE[(subX >= 4 ? 2 : 0) + (subZ >= 4 ? 1 : 0)];
        if (subY < 4) {
            octant <<= 4;
        }
        return (shape & octant) == 0;
    }
}
