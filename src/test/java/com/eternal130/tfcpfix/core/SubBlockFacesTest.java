package com.eternal130.tfcpfix.core;

import java.util.BitSet;
import java.util.Random;

import org.junit.Assert;
import org.junit.Test;

public class SubBlockFacesTest {
    private static final float[][] EXPECTED_STAIR_BOUNDS = {
        {0, 0.5f, 0.5f, 0.5f, 1, 1},
        {0.5f, 0.5f, 0, 1, 1, 0.5f},
        {0, 0.5f, 0, 0.5f, 1, 0.5f},
        {0.5f, 0.5f, 0.5f, 1, 1, 1},
        {0, 0, 0.5f, 0.5f, 0.5f, 1},
        {0.5f, 0, 0, 1, 0.5f, 0.5f},
        {0, 0, 0, 0.5f, 0.5f, 0.5f},
        {0.5f, 0, 0.5f, 1, 0.5f, 1}
    };

    private static final int[] SIDE_BITS = {
        SubBlockFaces.XP, SubBlockFaces.XN, SubBlockFaces.YP,
        SubBlockFaces.YN, SubBlockFaces.ZP, SubBlockFaces.ZN
    };

    private static final int[][][] BIT_OF_OCTANT = new int[2][2][2];

    static {
        for (int b = 0; b < 8; b++) {
            int x = EXPECTED_STAIR_BOUNDS[b][0] > 0 ? 1 : 0;
            int y = EXPECTED_STAIR_BOUNDS[b][1] > 0 ? 1 : 0;
            int z = EXPECTED_STAIR_BOUNDS[b][2] > 0 ? 1 : 0;
            BIT_OF_OCTANT[x][y][z] = b;
        }
    }

    @Test
    public void stairTableAndFaceBitsAreExact() {
        Assert.assertEquals(48, SubBlockFaces.STAIR_BOUNDS.length);
        for (int b = 0; b < 8; b++) {
            for (int c = 0; c < 6; c++) {
                Assert.assertEquals("octant " + b + " coordinate " + c,
                        EXPECTED_STAIR_BOUNDS[b][c], SubBlockFaces.STAIR_BOUNDS[b * 6 + c], 0.0f);
            }
        }
        Assert.assertEquals(1, SubBlockFaces.XP);
        Assert.assertEquals(2, SubBlockFaces.XN);
        Assert.assertEquals(4, SubBlockFaces.YP);
        Assert.assertEquals(8, SubBlockFaces.YN);
        Assert.assertEquals(16, SubBlockFaces.ZP);
        Assert.assertEquals(32, SubBlockFaces.ZN);
        Assert.assertEquals(63, SubBlockFaces.ALL);
    }

    @Test
    public void loneStairOctantKeepsEveryFace() {
        for (int b = 0; b < 8; b++) {
            long lone = 0xFFL & ~(1L << b);
            Assert.assertEquals("octant " + b, SubBlockFaces.ALL, SubBlockFaces.stairOctantFaces(lone, b));
        }
    }

    @Test
    public void fullStairKeepsOnlyBoundaryFaces() {
        for (int b = 0; b < 8; b++) {
            Assert.assertEquals("octant " + b, boundaryFaces(EXPECTED_STAIR_BOUNDS[b]),
                    SubBlockFaces.stairOctantFaces(0L, b));
        }
        Assert.assertEquals(SubBlockFaces.XN | SubBlockFaces.ZP | SubBlockFaces.YP,
                SubBlockFaces.stairOctantFaces(0L, 0));
        Assert.assertEquals(SubBlockFaces.XN | SubBlockFaces.YN | SubBlockFaces.ZN,
                SubBlockFaces.stairOctantFaces(0L, 6));
    }

    @Test
    public void adjacentStairOctantsLoseOnlyTheSharedFace() {
        long sideBySide = 0xFFL & ~(1L << 0) & ~(1L << 3);
        Assert.assertEquals(SubBlockFaces.ALL & ~SubBlockFaces.XP,
                SubBlockFaces.stairOctantFaces(sideBySide, 0));
        Assert.assertEquals(SubBlockFaces.ALL & ~SubBlockFaces.XN,
                SubBlockFaces.stairOctantFaces(sideBySide, 3));

        long stacked = 0xFFL & ~(1L << 0) & ~(1L << 4);
        Assert.assertEquals(SubBlockFaces.ALL & ~SubBlockFaces.YN,
                SubBlockFaces.stairOctantFaces(stacked, 0));
        Assert.assertEquals(SubBlockFaces.ALL & ~SubBlockFaces.YP,
                SubBlockFaces.stairOctantFaces(stacked, 4));
    }

    @Test
    public void fullDetailedBlockFaces() {
        BitSet full = fullBlock();
        Assert.assertEquals(SubBlockFaces.XN | SubBlockFaces.YN | SubBlockFaces.ZN,
                SubBlockFaces.octantFaces(full, 0, 0, 0));
        Assert.assertEquals(SubBlockFaces.XP | SubBlockFaces.YP | SubBlockFaces.ZP,
                SubBlockFaces.octantFaces(full, 1, 1, 1));
        Assert.assertEquals(SubBlockFaces.XN | SubBlockFaces.YN | SubBlockFaces.ZN,
                SubBlockFaces.voxelFaces(full, 0, 0, 0));
        Assert.assertEquals(0, SubBlockFaces.voxelFaces(full, 3, 3, 3));
        Assert.assertEquals(SubBlockFaces.YN | SubBlockFaces.ZN,
                SubBlockFaces.voxelFaces(full, 4, 0, 0));
    }

    @Test
    public void carvingOneVoxelBringsBackOnlyTheSharedFaces() {
        BitSet carved = fullBlock();
        carved.clear((4 * 8 + 0) * 8 + 0);
        Assert.assertEquals(SubBlockFaces.XN | SubBlockFaces.YN | SubBlockFaces.ZN | SubBlockFaces.XP,
                SubBlockFaces.octantFaces(carved, 0, 0, 0));
        Assert.assertEquals(SubBlockFaces.YN | SubBlockFaces.ZN | SubBlockFaces.XP,
                SubBlockFaces.voxelFaces(carved, 3, 0, 0));
    }

    @Test
    public void opaqueNeighboursHideOnlyBoundaryFaces() {
        BitSet full = fullBlock();
        Assert.assertEquals(SubBlockFaces.ZN,
                SubBlockFaces.voxelFaces(full, 0, 0, 0, SubBlockFaces.XN | SubBlockFaces.YN));
        Assert.assertEquals(0,
                SubBlockFaces.voxelFaces(full, 7, 7, 7, SubBlockFaces.XP | SubBlockFaces.YP | SubBlockFaces.ZP));
        Assert.assertEquals(SubBlockFaces.XN | SubBlockFaces.YN | SubBlockFaces.ZN,
                SubBlockFaces.voxelFaces(full, 0, 0, 0, 0));

        Assert.assertEquals(SubBlockFaces.ZN,
                SubBlockFaces.octantFaces(full, 0, 0, 0, SubBlockFaces.XN | SubBlockFaces.YN));
        Assert.assertEquals(0,
                SubBlockFaces.octantFaces(full, 1, 1, 1, SubBlockFaces.XP | SubBlockFaces.YP | SubBlockFaces.ZP));
        Assert.assertEquals(SubBlockFaces.XN | SubBlockFaces.YN | SubBlockFaces.ZN,
                SubBlockFaces.octantFaces(full, 0, 0, 0, 0));

        long lone = 0xFFL & ~(1L << 6);
        Assert.assertEquals(SubBlockFaces.XP | SubBlockFaces.YP | SubBlockFaces.ZP | SubBlockFaces.ZN,
                SubBlockFaces.stairOctantFaces(lone, 6, SubBlockFaces.XN | SubBlockFaces.YN));
        Assert.assertEquals(SubBlockFaces.XP | SubBlockFaces.YP | SubBlockFaces.ZP,
                SubBlockFaces.stairOctantFaces(lone, 6, SubBlockFaces.ALL));
        Assert.assertEquals(SubBlockFaces.ALL, SubBlockFaces.stairOctantFaces(lone, 6, 0));
    }

    @Test
    public void interiorFacesAgainstCarvedMatterSurviveOpaqueNeighbours() {
        BitSet side = fullBlock();
        side.clear((4 * 8 + 0) * 8 + 0);
        Assert.assertEquals(SubBlockFaces.YN | SubBlockFaces.ZN | SubBlockFaces.XP,
                SubBlockFaces.voxelFaces(side, 3, 0, 0, SubBlockFaces.XP));

        BitSet floor = fullBlock();
        floor.clear((0 * 8 + 0) * 8 + 1);
        Assert.assertEquals(SubBlockFaces.XN | SubBlockFaces.YN | SubBlockFaces.ZN,
                SubBlockFaces.voxelFaces(floor, 0, 2, 0, SubBlockFaces.YN));

        BitSet top = fullBlock();
        top.clear((0 * 8 + 0) * 8 + 3);
        Assert.assertEquals(SubBlockFaces.XN | SubBlockFaces.YN | SubBlockFaces.YP | SubBlockFaces.ZN,
                SubBlockFaces.octantFaces(top, 0, 1, 0, SubBlockFaces.YN));

        long soffit = 0xFFL & ~(1L << 3);
        Assert.assertEquals(SubBlockFaces.ALL, SubBlockFaces.stairOctantFaces(soffit, 3, SubBlockFaces.YN));
    }

    @Test
    public void twoArgumentOverloadsTreatNeighboursAsVisible() {
        BitSet full = fullBlock();
        for (int b = 0; b < 8; b++) {
            long stair = 0xFFL & ~(1L << b);
            Assert.assertEquals(SubBlockFaces.stairOctantFaces(stair, b),
                    SubBlockFaces.stairOctantFaces(stair, b, 0));
        }
        Assert.assertEquals(SubBlockFaces.octantFaces(full, 0, 0, 0),
                SubBlockFaces.octantFaces(full, 0, 0, 0, 0));
        Assert.assertEquals(SubBlockFaces.voxelFaces(full, 0, 0, 0),
                SubBlockFaces.voxelFaces(full, 0, 0, 0, 0));
    }

    @Test
    public void randomMasksMatchReferencePredicates() {
        Random random = new Random(20261204L);
        for (int r = 0; r < 300; r++) {
            BitSet data = new BitSet(512);
            double density = random.nextDouble();
            for (int i = 0; i < 512; i++) {
                if (random.nextDouble() < density) {
                    data.set(i);
                }
            }
            long stair = 0L;
            for (int b = 0; b < 8; b++) {
                if (random.nextBoolean()) {
                    stair |= 1L << b;
                }
            }
            for (int t = 0; t < 4; t++) {
                int opaque = random.nextInt(64);
                int sample = r * 4 + t;
                for (int x = 0; x < 8; x++) {
                    for (int z = 0; z < 8; z++) {
                        for (int y = 0; y < 8; y++) {
                            if (!solidAt(data, x, y, z)) {
                                continue;
                            }
                            int faces = SubBlockFaces.voxelFaces(data, x, y, z, opaque);
                            for (int d = 0; d < 6; d++) {
                                Assert.assertEquals("voxel face " + sample + "/" + x + "," + y + "," + z + "/" + d,
                                        voxelFaceDrawn(data, x, y, z, d, opaque),
                                        (faces & SIDE_BITS[d]) != 0);
                            }
                        }
                    }
                }
                for (int ox = 0; ox < 2; ox++) {
                    for (int oy = 0; oy < 2; oy++) {
                        for (int oz = 0; oz < 2; oz++) {
                            int faces = SubBlockFaces.octantFaces(data, ox, oy, oz, opaque);
                            for (int d = 0; d < 6; d++) {
                                Assert.assertEquals("octant face " + sample + "/" + ox + "," + oy + "," + oz + "/" + d,
                                        octantFaceDrawn(data, ox, oy, oz, d, opaque),
                                        (faces & SIDE_BITS[d]) != 0);
                            }
                        }
                    }
                }
                for (int b = 0; b < 8; b++) {
                    int faces = SubBlockFaces.stairOctantFaces(stair, b, opaque);
                    int ox = EXPECTED_STAIR_BOUNDS[b][0] > 0 ? 1 : 0;
                    int oy = EXPECTED_STAIR_BOUNDS[b][1] > 0 ? 1 : 0;
                    int oz = EXPECTED_STAIR_BOUNDS[b][2] > 0 ? 1 : 0;
                    for (int d = 0; d < 6; d++) {
                        Assert.assertEquals("stair face " + sample + "/" + b + "/" + d,
                                stairFaceDrawn(stair, ox, oy, oz, d, opaque),
                                (faces & SIDE_BITS[d]) != 0);
                    }
                }
            }
        }
    }

    private static BitSet fullBlock() {
        BitSet full = new BitSet(512);
        full.set(0, 512);
        return full;
    }

    private static int boundaryFaces(float[] bounds) {
        int faces = 0;
        if (bounds[0] == 0) {
            faces |= SubBlockFaces.XN;
        }
        if (bounds[3] == 1) {
            faces |= SubBlockFaces.XP;
        }
        if (bounds[1] == 0) {
            faces |= SubBlockFaces.YN;
        }
        if (bounds[4] == 1) {
            faces |= SubBlockFaces.YP;
        }
        if (bounds[2] == 0) {
            faces |= SubBlockFaces.ZN;
        }
        if (bounds[5] == 1) {
            faces |= SubBlockFaces.ZP;
        }
        return faces;
    }

    private static int deltaX(int d) {
        return d == 0 ? 1 : d == 1 ? -1 : 0;
    }

    private static int deltaY(int d) {
        return d == 2 ? 1 : d == 3 ? -1 : 0;
    }

    private static int deltaZ(int d) {
        return d == 4 ? 1 : d == 5 ? -1 : 0;
    }

    private static boolean voxelFaceDrawn(BitSet data, int x, int y, int z, int d, int opaque) {
        int nx = x + deltaX(d);
        int ny = y + deltaY(d);
        int nz = z + deltaZ(d);
        if (nx < 0 || nx > 7 || ny < 0 || ny > 7 || nz < 0 || nz > 7) {
            return (opaque & SIDE_BITS[d]) == 0;
        }
        return !solidAt(data, nx, ny, nz);
    }

    private static boolean octantFaceDrawn(BitSet data, int ox, int oy, int oz, int d, int opaque) {
        int dx = deltaX(d);
        int dy = deltaY(d);
        int dz = deltaZ(d);
        int nx = ox + dx;
        int ny = oy + dy;
        int nz = oz + dz;
        if (nx < 0 || nx > 1 || ny < 0 || ny > 1 || nz < 0 || nz > 1) {
            return (opaque & SIDE_BITS[d]) == 0;
        }
        int bx = nx * 4;
        int by = ny * 4;
        int bz = nz * 4;
        for (int u = 0; u < 4; u++) {
            for (int v = 0; v < 4; v++) {
                int cx = dx != 0 ? bx + (dx > 0 ? 0 : 3) : bx + u;
                int cy = dy != 0 ? by + (dy > 0 ? 0 : 3) : (dx != 0 ? by + u : by + v);
                int cz = dz != 0 ? bz + (dz > 0 ? 0 : 3) : bz + v;
                if (!solidAt(data, cx, cy, cz)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean stairFaceDrawn(long extraData, int ox, int oy, int oz, int d, int opaque) {
        int nx = ox + deltaX(d);
        int ny = oy + deltaY(d);
        int nz = oz + deltaZ(d);
        if (nx < 0 || nx > 1 || ny < 0 || ny > 1 || nz < 0 || nz > 1) {
            return (opaque & SIDE_BITS[d]) == 0;
        }
        return (extraData & (1L << BIT_OF_OCTANT[nx][ny][nz])) != 0;
    }

    private static boolean solidAt(BitSet data, int x, int y, int z) {
        return x >= 0 && x < 8 && y >= 0 && y < 8 && z >= 0 && z < 8
                && data.get((x * 8 + z) * 8 + y);
    }
}
