package com.eternal130.tfcpfix.core;

import java.util.BitSet;

/**
 * The faces of a part of a carved block that are left out when its mesh is
 * built: the ones that lie against other solid matter of the same block, and
 * the ones on the bounds of the block towards an opaque neighbouring block. A
 * face is left out only when nothing that can be seen is on it: either solid
 * matter covers its whole area, or it is on the bounds of the block and the
 * neighbouring block there is an opaque cube, which hides it. A face inside
 * the block is never left out because of a neighbouring block.
 *
 * <p>The six faces are bits: XP is the face on the +X side, and so on.
 */
public final class SubBlockFaces {
    public static final int XP = 1;
    public static final int XN = 2;
    public static final int YP = 4;
    public static final int YN = 8;
    public static final int ZP = 16;
    public static final int ZN = 32;
    public static final int ALL = 63;

    /**
     * The bounds of the eight stair octants, six floats each (minX, minY,
     * minZ, maxX, maxY, maxZ), in the bit order of {@code TEPartial.extraData}:
     * bit b set means octant b is carved away.
     */
    public static final float[] STAIR_BOUNDS = {
        0, 0.5f, 0.5f, 0.5f, 1, 1,
        0.5f, 0.5f, 0, 1, 1, 0.5f,
        0, 0.5f, 0, 0.5f, 1, 0.5f,
        0.5f, 0.5f, 0.5f, 1, 1, 1,
        0, 0, 0.5f, 0.5f, 0.5f, 1,
        0.5f, 0, 0, 1, 0.5f, 0.5f,
        0, 0, 0, 0.5f, 0.5f, 0.5f,
        0.5f, 0, 0.5f, 1, 0.5f, 1
    };

    /** The octant (x, y, z, each 0 or 1) of every stair bit, read from STAIR_BOUNDS. */
    private static final int[] OCTANT_OF_BIT = new int[24];

    /** The stair bit of every octant: index (x * 2 + y) * 2 + z. */
    private static final int[] BIT_OF_OCTANT = new int[8];

    static {
        for (int b = 0; b < 8; b++) {
            int x = STAIR_BOUNDS[b * 6] > 0.0f ? 1 : 0;
            int y = STAIR_BOUNDS[b * 6 + 1] > 0.0f ? 1 : 0;
            int z = STAIR_BOUNDS[b * 6 + 2] > 0.0f ? 1 : 0;
            OCTANT_OF_BIT[b * 3] = x;
            OCTANT_OF_BIT[b * 3 + 1] = y;
            OCTANT_OF_BIT[b * 3 + 2] = z;
            BIT_OF_OCTANT[(x * 2 + y) * 2 + z] = b;
        }
    }

    private SubBlockFaces() {
    }

    /**
     * The faces of stair octant b that can be seen: those against a carved-away
     * octant, and those on the bounds of the block, except towards an opaque
     * neighbouring block. A bit set in extraData means the octant is carved
     * away. opaqueNeighbours gives the sides on which the neighbouring block is
     * an opaque cube, in the bits of this class: the block hides every face
     * that lies on its bounds towards it. Only a face on the bounds can lie
     * against a neighbouring block; a face inside the block, against matter of
     * the block that was carved away on that side, stays whatever the
     * neighbouring block is.
     */
    public static int stairOctantFaces(long extraData, int b) {
        return stairOctantFaces(extraData, b, 0);
    }

    public static int stairOctantFaces(long extraData, int b, int opaqueNeighbours) {
        int x = OCTANT_OF_BIT[b * 3];
        int y = OCTANT_OF_BIT[b * 3 + 1];
        int z = OCTANT_OF_BIT[b * 3 + 2];
        int faces = 0;
        if (x == 0 ? (opaqueNeighbours & XN) == 0 : carved(extraData, 0, y, z)) {
            faces |= XN;
        }
        if (x == 1 ? (opaqueNeighbours & XP) == 0 : carved(extraData, 1, y, z)) {
            faces |= XP;
        }
        if (y == 0 ? (opaqueNeighbours & YN) == 0 : carved(extraData, x, 0, z)) {
            faces |= YN;
        }
        if (y == 1 ? (opaqueNeighbours & YP) == 0 : carved(extraData, x, 1, z)) {
            faces |= YP;
        }
        if (z == 0 ? (opaqueNeighbours & ZN) == 0 : carved(extraData, x, y, 0)) {
            faces |= ZN;
        }
        if (z == 1 ? (opaqueNeighbours & ZP) == 0 : carved(extraData, x, y, 1)) {
            faces |= ZP;
        }
        return faces;
    }

    private static boolean carved(long extraData, int x, int y, int z) {
        return (extraData & (1L << BIT_OF_OCTANT[(x * 2 + y) * 2 + z])) != 0;
    }

    /**
     * The faces of the solid octant (ox, oy, oz) of a detailed block that can
     * be seen: those against a neighbouring octant that is not solid all along
     * the shared face, and those on the bounds of the block, except towards an
     * opaque neighbouring block (the bits of opaqueNeighbours, see
     * stairOctantFaces). The octant itself has to be solid (every one of its
     * 64 voxels).
     */
    public static int octantFaces(BitSet data, int ox, int oy, int oz) {
        return octantFaces(data, ox, oy, oz, 0);
    }

    public static int octantFaces(BitSet data, int ox, int oy, int oz, int opaqueNeighbours) {
        int faces = 0;
        if (ox == 0 ? (opaqueNeighbours & XN) == 0 : !covered(data, ox, oy, oz, -1, 0, 0)) {
            faces |= XN;
        }
        if (ox == 1 ? (opaqueNeighbours & XP) == 0 : !covered(data, ox, oy, oz, 1, 0, 0)) {
            faces |= XP;
        }
        if (oy == 0 ? (opaqueNeighbours & YN) == 0 : !covered(data, ox, oy, oz, 0, -1, 0)) {
            faces |= YN;
        }
        if (oy == 1 ? (opaqueNeighbours & YP) == 0 : !covered(data, ox, oy, oz, 0, 1, 0)) {
            faces |= YP;
        }
        if (oz == 0 ? (opaqueNeighbours & ZN) == 0 : !covered(data, ox, oy, oz, 0, 0, -1)) {
            faces |= ZN;
        }
        if (oz == 1 ? (opaqueNeighbours & ZP) == 0 : !covered(data, ox, oy, oz, 0, 0, 1)) {
            faces |= ZP;
        }
        return faces;
    }

    /**
     * True when all 16 voxels of the neighbouring octant that lie against the
     * given octant on its (dx, dy, dz) side are solid. Exactly one of dx, dy
     * and dz is -1 or 1, and the neighbouring octant is inside the block.
     */
    private static boolean covered(BitSet data, int ox, int oy, int oz, int dx, int dy, int dz) {
        // The 4x4x4 octant, bounds inclusive; the face's axis is reduced to
        // its one layer that touches the shared face.
        int x0 = ox * 4;
        int x1 = x0 + 3;
        int y0 = oy * 4;
        int y1 = y0 + 3;
        int z0 = oz * 4;
        int z1 = z0 + 3;
        if (dx != 0) {
            x0 = dx > 0 ? x0 + 4 : x0 - 1;
            x1 = x0;
        }
        if (dy != 0) {
            y0 = dy > 0 ? y0 + 4 : y0 - 1;
            y1 = y0;
        }
        if (dz != 0) {
            z0 = dz > 0 ? z0 + 4 : z0 - 1;
            z1 = z0;
        }
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                for (int y = y0; y <= y1; y++) {
                    if (!solid(data, x, y, z)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /**
     * The faces of the solid voxel (x, y, z) of a detailed block that can be
     * seen: those against a voxel that is not solid, and those on the bounds of
     * the block, except towards an opaque neighbouring block (the bits of
     * opaqueNeighbours, see stairOctantFaces).
     */
    public static int voxelFaces(BitSet data, int x, int y, int z) {
        return voxelFaces(data, x, y, z, 0);
    }

    public static int voxelFaces(BitSet data, int x, int y, int z, int opaqueNeighbours) {
        int faces = 0;
        if (x == 0 ? (opaqueNeighbours & XN) == 0 : !solid(data, x - 1, y, z)) {
            faces |= XN;
        }
        if (x == 7 ? (opaqueNeighbours & XP) == 0 : !solid(data, x + 1, y, z)) {
            faces |= XP;
        }
        if (y == 0 ? (opaqueNeighbours & YN) == 0 : !solid(data, x, y - 1, z)) {
            faces |= YN;
        }
        if (y == 7 ? (opaqueNeighbours & YP) == 0 : !solid(data, x, y + 1, z)) {
            faces |= YP;
        }
        if (z == 0 ? (opaqueNeighbours & ZN) == 0 : !solid(data, x, y, z - 1)) {
            faces |= ZN;
        }
        if (z == 7 ? (opaqueNeighbours & ZP) == 0 : !solid(data, x, y, z + 1)) {
            faces |= ZP;
        }
        return faces;
    }

    /** Voxel (x, y, z) of a detailed block, indexed as {@code (x * 8 + z) * 8 + y}. */
    private static boolean solid(BitSet data, int x, int y, int z) {
        return data.get((x * 8 + z) * 8 + y);
    }
}
