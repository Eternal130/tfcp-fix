package com.eternal130.tfcpfix.core;

/**
 * The log boxes of a log pile block and the faces of each that can be seen.
 * The class names no Minecraft type so it can be tested on its own.
 *
 * <p>A box is measured in quarters of a block, 0 to 4 on each axis, so every
 * box lies on a grid of 4 x 4 x 4 quarter voxels. A face is dropped only when
 * it can never be seen: when the block next to it on that side is an opaque
 * cube, or when every quarter voxel beyond it is taken by a log of the same
 * pile.
 */
public final class LogPileFaces {
    /** A thick log: one box of 2 x 2 x 4 in its half of a layer. */
    public static final int THICK_LOG = 0;
    /** A thin log of a row in thick mode: one of four boxes of 1 x 1 x 4 in that half. */
    public static final int THICK_ROW_LOG = 1;
    /** A thin log of a thin row: one of four boxes of 1 x 1 x 4 side by side. */
    public static final int ROW_LOG = 2;
    /** All six sides of a box, as vanilla's side bits. */
    public static final int ALL = 0x3F;

    /** Per vanilla side (bottom, top, north, south, west, east): the axis the side faces, x = 0, y = 1, z = 2. */
    private static final int[] AXIS = {1, 1, 2, 2, 0, 0};

    private static final ThreadLocal<int[]> FACE_MASK = new ThreadLocal<int[]>();

    private LogPileFaces() {
    }

    /**
     * The box of a log, minX, minY, minZ, maxX, maxY, maxZ in out[0..5] in
     * quarters of a block; returns out. row is 0 to 3 and j 0 to 3 (a thick
     * log has no j); alongX means the log runs along x, otherwise along z.
     * These are the bounds the renderer drew before faces were culled.
     */
    public static int[] box(int kind, int row, int j, boolean alongX, int[] out) {
        int layer = (row / 2) * 2;
        int half = (row % 2) * 2;
        if (kind == THICK_LOG) {
            if (alongX) {
                set(out, 0, layer, half, 4, layer + 2, half + 2);
            } else {
                set(out, half, layer, 0, half + 2, layer + 2, 4);
            }
        } else if (kind == THICK_ROW_LOG) {
            int across = j % 2;
            int up = j / 2;
            if (alongX) {
                set(out, 0, layer + up, half + across, 4, layer + up + 1, half + across + 1);
            } else {
                set(out, half + across, layer + up, 0, half + across + 1, layer + up + 1, 4);
            }
        } else {
            if (alongX) {
                set(out, 0, row, j, 4, row + 1, j + 1);
            } else {
                set(out, j, row, 0, j + 1, row + 1, 4);
            }
        }
        return out;
    }

    /** The occupied voxels with those of the box added; a voxel is the bit x + 4z + 16y. */
    public static long fill(long occupied, int[] box) {
        for (int x = box[0]; x < box[3]; x++) {
            for (int y = box[1]; y < box[4]; y++) {
                for (int z = box[2]; z < box[5]; z++) {
                    occupied |= 1L << (x + 4 * z + 16 * y);
                }
            }
        }
        return occupied;
    }

    /**
     * The faces of the box that can be seen, as vanilla's side bits (1 bottom,
     * 2 top, 4 north, 8 south, 16 west, 32 east). opaqueSides has the bit
     * 1 << side set when the block on that side of the pile is an opaque cube.
     */
    public static int faceMask(long occupied, int[] box, int opaqueSides) {
        int keep = 0;
        for (int side = 0; side < 6; side++) {
            boolean positive = (side & 1) == 1;
            int axis = AXIS[side];
            int plane = positive ? box[axis + 3] : box[axis];
            if (positive ? plane == 4 : plane == 0) {
                if ((opaqueSides >> side & 1) == 0) {
                    keep |= 1 << side;
                }
            } else if (!taken(occupied, box, axis, positive ? plane : plane - 1)) {
                keep |= 1 << side;
            }
        }
        return keep;
    }

    /**
     * The faces of the box when the caller may ask for every face, as when a
     * preview filters to one layer and hides the neighbouring layers. An
     * all-faces request keeps all six sides regardless of the pile layout or
     * opaque neighbours.
     */
    public static int faceMask(long occupied, int[] box, int opaqueSides, boolean allFaces) {
        return allFaces ? ALL : faceMask(occupied, box, opaqueSides);
    }

    /** Whether the voxel next to every voxel of the box, one step along the axis at "at", is occupied. */
    private static boolean taken(long occupied, int[] box, int axis, int at) {
        for (int x = box[0]; x < box[3]; x++) {
            for (int y = box[1]; y < box[4]; y++) {
                for (int z = box[2]; z < box[5]; z++) {
                    int px = axis == 0 ? at : x;
                    int py = axis == 1 ? at : y;
                    int pz = axis == 2 ? at : z;
                    if ((occupied & (1L << (px + 4 * pz + 16 * py))) == 0) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /** From now on, until clearFaceMask, shouldSideBeRendered answers for a log with exactly these faces. */
    public static void setFaceMask(int faces) {
        int[] mask = FACE_MASK.get();
        if (mask == null) {
            mask = new int[1];
            FACE_MASK.set(mask);
        }
        mask[0] = faces;
    }

    /** The face mask set on this thread, -1 when none is set. */
    public static int faceMask() {
        int[] mask = FACE_MASK.get();
        return mask == null ? -1 : mask[0];
    }

    /** Removes the face mask of this thread. */
    public static void clearFaceMask() {
        int[] mask = FACE_MASK.get();
        if (mask != null) {
            mask[0] = -1;
        }
    }

    private static void set(int[] out, int x0, int y0, int z0, int x1, int y1, int z1) {
        out[0] = x0;
        out[1] = y0;
        out[2] = z0;
        out[3] = x1;
        out[4] = y1;
        out[5] = z1;
    }
}
