package com.eternal130.tfcpfix.core;

import java.util.Arrays;
import java.util.BitSet;

/**
 * The solid voxels of an 8x8x8 carved block (indices as
 * {@code (x * 8 + z) * 8 + y}) merged into boxes, so that a block asks for one
 * collision box per run of voxels instead of one per voxel. The boxes cover
 * exactly the solid voxels of the requested range, each voxel once.
 */
public final class VoxelRuns {
    private VoxelRuns() {
    }

    /**
     * The boxes of the solid voxels inside [x0..x1] x [y0..y1] x [z0..z1]
     * (0..7 inclusive): six ints per box (x0, y0, z0, x1, y1, z1), or an
     * empty array when the range holds no solid voxel. Greedy: a run is grown
     * upward, then over the neighbouring columns that hold the same run, then
     * over the neighbouring slices that hold the same block.
     */
    public static int[] boxes(BitSet data, int x0, int y0, int z0, int x1, int y1, int z1) {
        int[] out = new int[6 * 64];
        int count = 0;
        BitSet covered = new BitSet(512);
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                for (int y = y0; y <= y1; y++) {
                    if (!free(data, covered, x, y, z)) {
                        continue;
                    }
                    int ye = y;
                    while (ye + 1 <= y1 && free(data, covered, x, ye + 1, z)) {
                        ye++;
                    }
                    int ze = z;
                    while (ze + 1 <= z1 && columnIs(data, covered, x, y, ye, ze + 1)) {
                        ze++;
                    }
                    int xe = x;
                    while (xe + 1 <= x1 && sliceIs(data, covered, xe + 1, y, ye, z, ze)) {
                        xe++;
                    }
                    for (int xx = x; xx <= xe; xx++) {
                        for (int zz = z; zz <= ze; zz++) {
                            for (int yy = y; yy <= ye; yy++) {
                                covered.set((xx * 8 + zz) * 8 + yy);
                            }
                        }
                    }
                    if (count + 6 > out.length) {
                        out = Arrays.copyOf(out, out.length * 2);
                    }
                    out[count++] = x;
                    out[count++] = y;
                    out[count++] = z;
                    out[count++] = xe;
                    out[count++] = ye;
                    out[count++] = ze;
                }
            }
        }
        return Arrays.copyOf(out, count);
    }

    /** True when the voxel is solid and not part of a box yet. */
    private static boolean free(BitSet data, BitSet covered, int x, int y, int z) {
        int index = (x * 8 + z) * 8 + y;
        return data.get(index) && !covered.get(index);
    }

    /** True when the column (x, y..ye, z) is solid and free all the way. */
    private static boolean columnIs(BitSet data, BitSet covered, int x, int y, int ye, int z) {
        for (int yy = y; yy <= ye; yy++) {
            if (!free(data, covered, x, yy, z)) {
                return false;
            }
        }
        return true;
    }

    /** True when every column (x, y..ye, z..ze) is solid and free all the way. */
    private static boolean sliceIs(BitSet data, BitSet covered, int x, int y, int ye, int z, int ze) {
        for (int zz = z; zz <= ze; zz++) {
            if (!columnIs(data, covered, x, y, ye, zz)) {
                return false;
            }
        }
        return true;
    }
}
