package com.eternal130.tfcpfix.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.Assert;
import org.junit.Test;

public class LogPileFacesTest {
    @Test
    public void thinRowBoxesUseQuarterBlockUnits() {
        int[] box = new int[6];
        Assert.assertSame(box, LogPileFaces.box(LogPileFaces.ROW_LOG, 0, 0, false, box));
        Assert.assertArrayEquals(new int[] {0, 0, 0, 1, 1, 4}, box);
        Assert.assertArrayEquals(new int[] {0, 2, 3, 4, 3, 4},
                LogPileFaces.box(LogPileFaces.ROW_LOG, 2, 3, true, box));
    }

    @Test
    public void everyBoxMatchesTheOldRendererBounds() {
        int[] box = new int[6];
        for (int kind = 0; kind < 3; kind++) {
            for (int row = 0; row < 4; row++) {
                for (int j = 0; j < 4; j++) {
                    for (int direction = 0; direction < 2; direction++) {
                        boolean alongX = direction == 1;
                        LogPileFaces.box(kind, row, j, alongX, box);
                        double[] upstream = upstreamLogBox(kind, row, j, alongX);
                        for (int n = 0; n < 6; n++) {
                            Assert.assertEquals("kind " + kind + " row " + row + " j " + j
                                    + " alongX " + alongX + " coordinate " + n,
                                    Math.round(upstream[n] * 4), box[n]);
                            Assert.assertEquals("quarters of a block multiply back",
                                    upstream[n], box[n] * 0.25, 0.0);
                        }
                    }
                }
            }
        }
    }

    @Test
    public void loneLogKeepsOnlyFacesThatAreNotAgainstAnOpaqueCube() {
        int[] box = LogPileFaces.box(LogPileFaces.ROW_LOG, 0, 0, false, new int[6]);
        long lone = LogPileFaces.fill(0, box);
        Assert.assertEquals(0x3f, LogPileFaces.faceMask(lone, box, 0));
        Assert.assertEquals(0x3e, LogPileFaces.faceMask(lone, box, 1));
        Assert.assertEquals(0x2f, LogPileFaces.faceMask(lone, box, 0x10));
        Assert.assertEquals(0x22, LogPileFaces.faceMask(lone, box, 0x3f));
    }

    @Test
    public void allFacesKeepsEveryFaceEvenWhenCovered() {
        int[] box = LogPileFaces.box(LogPileFaces.ROW_LOG, 0, 0, false, new int[6]);
        long occupied = LogPileFaces.fill(0, box);
        Assert.assertEquals("the all-faces mask constant is not six bits",
                0x3f, LogPileFaces.ALL);
        Assert.assertEquals("an all-faces request must keep every face",
                0x3f, LogPileFaces.faceMask(occupied, box, 0x3f, true));
        Assert.assertEquals("the normal mode must still cull covered faces",
                0x22, LogPileFaces.faceMask(occupied, box, 0x3f));
    }

    @Test
    public void fillMarksTheBitOfEveryQuarterVoxel() {
        Assert.assertEquals(1L << 1, LogPileFaces.fill(0, new int[] {1, 0, 0, 2, 1, 1}));
        Assert.assertEquals(1L << 4, LogPileFaces.fill(0, new int[] {0, 0, 1, 1, 1, 2}));
        Assert.assertEquals(1L << 16, LogPileFaces.fill(0, new int[] {0, 1, 0, 1, 2, 1}));
    }

    @Test
    public void aRowOfFourThinLogsHidesOnlyTheFacesBetweenTheLogs() {
        long occupied = 0;
        int[][] boxes = new int[4][];
        for (int j = 0; j < 4; j++) {
            boxes[j] = LogPileFaces.box(LogPileFaces.ROW_LOG, 0, j, false, new int[6]);
            occupied = LogPileFaces.fill(occupied, boxes[j]);
        }
        Assert.assertEquals(0x0f, LogPileFaces.faceMask(occupied, boxes[1], 0));
        Assert.assertEquals(0x0f, LogPileFaces.faceMask(occupied, boxes[2], 0));
        Assert.assertEquals(0x1f, LogPileFaces.faceMask(occupied, boxes[0], 0));
        Assert.assertEquals(0x2f, LogPileFaces.faceMask(occupied, boxes[3], 0));
        Assert.assertEquals(0x1e, LogPileFaces.faceMask(occupied, boxes[0], 1));
    }

    @Test
    public void fullPilesKeepTheExpectedNumberOfFaces() {
        int[][] boxes = new int[16][];
        int[][] thickBoxes = new int[4][];
        for (int odd = 0; odd < 2; odd++) {
            long thin = thinPile(odd == 1, boxes);
            Assert.assertEquals("thin pile, odd " + odd,
                    48, keptFaces(thin, boxes, 0));
            Assert.assertEquals("thin pile on the floor, odd " + odd,
                    44, keptFaces(thin, boxes, 1));
            Assert.assertEquals("thin pile between opaque blocks, odd " + odd,
                    0, keptFaces(thin, boxes, 0x3f));

            long thick = thickPile(odd == 1, thickBoxes);
            Assert.assertEquals("thick pile, odd " + odd,
                    16, keptFaces(thick, thickBoxes, 0));
            Assert.assertEquals("thick pile on the floor, odd " + odd,
                    14, keptFaces(thick, thickBoxes, 1));

            List<int[]> mixed = new ArrayList<int[]>();
            long one = mixedPile(1, odd == 1, mixed);
            Assert.assertEquals("one thick log and three thin rows, odd " + odd, 13, mixed.size());
            Assert.assertEquals("one thick log and three thin rows, odd " + odd,
                    40, keptFaces(one, mixed, 0));
            Assert.assertEquals("one thick log and three thin rows on the floor, odd " + odd,
                    37, keptFaces(one, mixed, 1));

            mixed = new ArrayList<int[]>();
            long two = mixedPile(2, odd == 1, mixed);
            Assert.assertEquals("two thick logs and two thin rows, odd " + odd, 10, mixed.size());
            Assert.assertEquals("two thick logs and two thin rows, odd " + odd,
                    32, keptFaces(two, mixed, 0));
            Assert.assertEquals("two thick logs and two thin rows on the floor, odd " + odd,
                    30, keptFaces(two, mixed, 1));
        }
    }

    @Test
    public void randomLayoutsMatchAnIndependentBoundaryEnumeration() {
        Random random = new Random(7);
        int[] offsetX = {0, 0, 0, 0, -1, 1};
        int[] offsetY = {-1, 1, 0, 0, 0, 0};
        int[] offsetZ = {0, 0, -1, 1, 0, 0};
        int kept = 0, holes = 0, blind = 0, fillsDiffer = 0;
        for (int layout = 0; layout < 2000; layout++) {
            int count = 1 + random.nextInt(8);
            int[][] boxes = new int[count][];
            long union = 0;
            long filled = 0;
            for (int i = 0; i < count; i++) {
                boxes[i] = LogPileFaces.box(random.nextInt(3), random.nextInt(4),
                        random.nextInt(4), random.nextBoolean(), new int[6]);
                filled = LogPileFaces.fill(filled, boxes[i]);
                int[] b = boxes[i];
                for (int x = b[0]; x < b[3]; x++) {
                    for (int y = b[1]; y < b[4]; y++) {
                        for (int z = b[2]; z < b[5]; z++) {
                            union |= 1L << (x + 4 * z + 16 * y);
                        }
                    }
                }
            }
            if (filled != union) {
                fillsDiffer++;
            }

            int opaque = 0;
            for (int side = 0; side < 6; side++) {
                if (random.nextInt(10) < 3) {
                    opaque |= 1 << side;
                }
            }

            boolean[] boundary = new boolean[384];
            boolean[] drawn = new boolean[384];
            for (int x = 0; x < 4; x++) {
                for (int y = 0; y < 4; y++) {
                    for (int z = 0; z < 4; z++) {
                        if ((union & (1L << (x + 4 * z + 16 * y))) == 0) {
                            continue;
                        }
                        for (int side = 0; side < 6; side++) {
                            int nx = x + offsetX[side];
                            int ny = y + offsetY[side];
                            int nz = z + offsetZ[side];
                            boolean inside = nx >= 0 && nx < 4 && ny >= 0 && ny < 4 && nz >= 0 && nz < 4;
                            if (inside ? (union & (1L << (nx + 4 * nz + 16 * ny))) != 0
                                    : (opaque >> side & 1) != 0) {
                                continue;
                            }
                            boundary[x + 4 * z + 16 * y + 64 * side] = true;
                        }
                    }
                }
            }

            for (int[] b : boxes) {
                int faces = LogPileFaces.faceMask(union, b, opaque);
                for (int side = 0; side < 6; side++) {
                    if ((faces >> side & 1) == 0) {
                        continue;
                    }
                    kept++;
                    boolean exposed = false;
                    for (int x = b[0]; x < b[3]; x++) {
                        for (int y = b[1]; y < b[4]; y++) {
                            for (int z = b[2]; z < b[5]; z++) {
                                if ((side == 0 && y != b[1]) || (side == 1 && y != b[4] - 1)
                                        || (side == 2 && z != b[2]) || (side == 3 && z != b[5] - 1)
                                        || (side == 4 && x != b[0]) || (side == 5 && x != b[3] - 1)) {
                                    continue;
                                }
                                int key = x + 4 * z + 16 * y + 64 * side;
                                drawn[key] = true;
                                exposed |= boundary[key];
                            }
                        }
                    }
                    if (!exposed) {
                        blind++;
                    }
                }
            }
            for (int key = 0; key < 384; key++) {
                if (boundary[key] && !drawn[key]) {
                    holes++;
                }
            }
        }
        Assert.assertEquals("fill must mark exactly the quarter voxels of the boxes",
                0, fillsDiffer);
        Assert.assertTrue("the layouts must exercise the rule, only " + kept + " faces were kept",
                kept > 1000);
        Assert.assertEquals("no exposed quarter face may be left undrawn", 0, holes);
        Assert.assertEquals("no kept face may be entirely hidden", 0, blind);
    }

    @Test
    public void faceMaskIsPerThread() throws Exception {
        LogPileFaces.clearFaceMask();
        Assert.assertEquals(-1, LogPileFaces.faceMask());
        LogPileFaces.setFaceMask(0x15);
        Assert.assertEquals(0x15, LogPileFaces.faceMask());

        final int[] seen = new int[2];
        final AtomicReference<Throwable> failure = new AtomicReference<Throwable>();
        Thread worker = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    seen[0] = LogPileFaces.faceMask();
                    LogPileFaces.setFaceMask(0x2a);
                    seen[1] = LogPileFaces.faceMask();
                    LogPileFaces.clearFaceMask();
                    if (LogPileFaces.faceMask() != -1) {
                        throw new AssertionError("a cleared worker mask is not gone");
                    }
                } catch (Throwable t) {
                    failure.set(t);
                }
            }
        });
        worker.start();
        worker.join(5000);
        Assert.assertFalse("the worker thread did not finish", worker.isAlive());
        Assert.assertNull("worker thread failed", failure.get());
        Assert.assertEquals("a worker starts without a face mask", -1, seen[0]);
        Assert.assertEquals("the worker reads its own mask", 0x2a, seen[1]);
        Assert.assertEquals("the worker must not change the caller's mask", 0x15, LogPileFaces.faceMask());
        LogPileFaces.clearFaceMask();
        Assert.assertEquals(-1, LogPileFaces.faceMask());
    }

    /** The 16 logs of a full pile of thin logs, row r along x when (r even) == odd. */
    private static long thinPile(boolean odd, int[][] boxes) {
        long occupied = 0;
        for (int row = 0; row < 4; row++) {
            for (int j = 0; j < 4; j++) {
                boxes[row * 4 + j] = LogPileFaces.box(LogPileFaces.ROW_LOG, row, j,
                        (row % 2 == 0) == odd, new int[6]);
                occupied = LogPileFaces.fill(occupied, boxes[row * 4 + j]);
            }
        }
        return occupied;
    }

    /** Four thick logs, one per row. */
    private static long thickPile(boolean odd, int[][] boxes) {
        long occupied = 0;
        for (int row = 0; row < 4; row++) {
            boxes[row] = LogPileFaces.box(LogPileFaces.THICK_LOG, row, 0,
                    (row / 2 == 0) == odd, new int[6]);
            occupied = LogPileFaces.fill(occupied, boxes[row]);
        }
        return occupied;
    }

    /**
     * The first thick stacks hold one thick log, the other stacks four thin
     * logs; a row is in thick mode when its stack or the one before it holds a
     * thick log.
     */
    private static long mixedPile(int thick, boolean odd, List<int[]> boxes) {
        long occupied = 0;
        boolean[] thickMode = new boolean[4];
        for (int row = 0; row < 4; row++) {
            thickMode[row] = row < thick || (row % 2 == 1 && row - 1 < thick);
        }
        for (int row = 0; row < 4; row++) {
            int kind = row < thick ? LogPileFaces.THICK_LOG
                    : thickMode[row] ? LogPileFaces.THICK_ROW_LOG : LogPileFaces.ROW_LOG;
            boolean alongX = kind == LogPileFaces.ROW_LOG
                    ? ((row % 2 == 0) != thickMode[0]) == odd
                    : (row / 2 == 0) == odd;
            int logs = kind == LogPileFaces.THICK_LOG ? 1 : 4;
            for (int j = 0; j < logs; j++) {
                int[] box = LogPileFaces.box(kind, row, j, alongX, new int[6]);
                boxes.add(box);
                occupied = LogPileFaces.fill(occupied, box);
            }
        }
        return occupied;
    }

    private static int keptFaces(long occupied, int[][] boxes, int opaqueSides) {
        int kept = 0;
        for (int[] box : boxes) {
            kept += Integer.bitCount(LogPileFaces.faceMask(occupied, box, opaqueSides));
        }
        return kept;
    }

    private static int keptFaces(long occupied, List<int[]> boxes, int opaqueSides) {
        int kept = 0;
        for (int[] box : boxes) {
            kept += Integer.bitCount(LogPileFaces.faceMask(occupied, box, opaqueSides));
        }
        return kept;
    }

    /** The bounds the old renderer passed to setRenderBounds, in blocks. */
    private static double[] upstreamLogBox(int kind, int row, int j, boolean alongX) {
        if (kind == LogPileFaces.THICK_LOG) {
            return alongX
                    ? new double[] {0, (row / 2) * 0.5, (row % 2) * 0.5, 1,
                        0.5 + (row / 2) * 0.5, 0.5 + (row % 2) * 0.5}
                    : new double[] {(row % 2) * 0.5, (row / 2) * 0.5, 0,
                        0.5 + (row % 2) * 0.5, 0.5 + (row / 2) * 0.5, 1};
        }
        if (kind == LogPileFaces.THICK_ROW_LOG) {
            return alongX
                    ? new double[] {0, (row / 2) * 0.5 + (j / 2) * 0.25,
                        (row % 2) * 0.5 + (j % 2) * 0.25, 1,
                        0.25 + (row / 2) * 0.5 + (j / 2) * 0.25,
                        0.25 + (row % 2) * 0.5 + (j % 2) * 0.25}
                    : new double[] {(row % 2) * 0.5 + (j % 2) * 0.25,
                        (row / 2) * 0.5 + (j / 2) * 0.25, 0,
                        0.25 + (row % 2) * 0.5 + (j % 2) * 0.25,
                        0.25 + (row / 2) * 0.5 + (j / 2) * 0.25, 1};
        }
        return alongX
                ? new double[] {0, row * 0.25, j * 0.25, 1, 0.25 + row * 0.25, 0.25 + j * 0.25}
                : new double[] {j * 0.25, row * 0.25, 0, 0.25 + j * 0.25, 0.25 + row * 0.25, 1};
    }
}
