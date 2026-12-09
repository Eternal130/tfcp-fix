package com.eternal130.tfcpfix.core;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.Assert;
import org.junit.Test;

public class WoodConstructFacesTest {
    private static final int ENDS = WoodConstructFaces.OPAQUE_XP | WoodConstructFaces.OPAQUE_XN;

    private static final int CELL = 10000;
    private static final int EDGE = 80000;
    private static final int TOLERANCE = 6;
    private static final int INFLATE = 12;

    @Test
    public void opaqueBitsAreTheSubBlockFaceBits() {
        Assert.assertEquals(1, WoodConstructFaces.OPAQUE_XP);
        Assert.assertEquals(2, WoodConstructFaces.OPAQUE_XN);
        Assert.assertEquals(4, WoodConstructFaces.OPAQUE_YP);
        Assert.assertEquals(8, WoodConstructFaces.OPAQUE_YN);
        Assert.assertEquals(16, WoodConstructFaces.OPAQUE_ZP);
        Assert.assertEquals(32, WoodConstructFaces.OPAQUE_ZN);
        Assert.assertEquals(SubBlockFaces.XP, WoodConstructFaces.OPAQUE_XP);
        Assert.assertEquals(SubBlockFaces.XN, WoodConstructFaces.OPAQUE_XN);
        Assert.assertEquals(SubBlockFaces.YP, WoodConstructFaces.OPAQUE_YP);
        Assert.assertEquals(SubBlockFaces.YN, WoodConstructFaces.OPAQUE_YN);
        Assert.assertEquals(SubBlockFaces.ZP, WoodConstructFaces.OPAQUE_ZP);
        Assert.assertEquals(SubBlockFaces.ZN, WoodConstructFaces.OPAQUE_ZN);
    }

    @Test
    public void lonePlankKeepsItsSixFaces() {
        BitSet lone = planks(plankX(3, 4));
        int[] faces = WoodConstructFaces.visible(lone, 0);
        Assert.assertEquals(192, faces.length);
        Assert.assertEquals(0x3f, faces[plankX(3, 4)]);
        Assert.assertEquals(6, faceCount(lone, 0)[0]);

        Assert.assertEquals(4, faceCount(lone, ENDS)[0]);
        Assert.assertEquals(0x0f, WoodConstructFaces.visible(lone, ENDS)[plankX(3, 4)]);
    }

    @Test
    public void crossingPlanksKeepEveryPartlyCoveredFace() {
        BitSet cross = planks(plankX(3, 4), plankY(3, 4));
        int[] counts = faceCount(cross, 0);
        Assert.assertEquals(12, counts[0]);
        Assert.assertEquals(0, counts[1]);
    }

    @Test
    public void parallelRowsLoseOnlyTheFacesBetweenThem() {
        int[] rowIndices = new int[8];
        int[] singleIndices = new int[64];
        for (int n = 0; n < 8; n++) {
            rowIndices[n] = plankX(7, n);
        }
        for (int n = 0; n < 64; n++) {
            singleIndices[n] = plankX(n & 7, n >> 3);
        }

        Assert.assertEquals(34, faceCount(planks(rowIndices), 0)[0]);
        Assert.assertEquals(18, faceCount(planks(rowIndices), ENDS)[0]);

        int[] single = faceCount(planks(singleIndices), 0);
        Assert.assertEquals(160, single[0]);
        Assert.assertEquals(0, single[1]);

        int[] singleEnds = faceCount(planks(singleIndices), ENDS);
        Assert.assertEquals(32, singleEnds[0]);
        Assert.assertEquals(36, singleEnds[1]);
    }

    @Test
    public void fullBlockKeepsOnlyItsOuterFaces() {
        BitSet full = new BitSet(192);
        full.set(0, 192);
        int[] counts = faceCount(full, 0);
        Assert.assertEquals(160, counts[0]);
        Assert.assertEquals(128, counts[1]);
    }

    @Test
    public void crossedLayersAndGridsKeepBothOpenFaces() {
        int[] layerIndices = new int[16];
        int[] gridIndices = new int[32];
        for (int n = 0; n < 8; n++) {
            layerIndices[n] = plankX(0, n);
            layerIndices[n + 8] = plankZ(n, 1);
            gridIndices[n] = plankX(3, n);
            gridIndices[n + 8] = plankX(5, n);
            gridIndices[n + 16] = plankY(2, n);
            gridIndices[n + 24] = plankY(6, n);
        }
        Assert.assertEquals(52, faceCount(planks(layerIndices), 0)[0]);
        Assert.assertEquals(136, faceCount(planks(gridIndices), 0)[0]);
    }

    @Test
    public void opaqueNeighboursDropOnlyTheFacesOnTheBlockBounds() {
        BitSet floor = planks(plankX(0, 4));
        int floorPlank = plankX(0, 4);
        Assert.assertEquals(5, faceCount(floor, WoodConstructFaces.OPAQUE_YN)[0]);
        Assert.assertEquals(0x3e, WoodConstructFaces.visible(floor, WoodConstructFaces.OPAQUE_YN)[floorPlank]);

        BitSet vertical = planks(plankY(3, 4));
        int verticalPlank = plankY(3, 4);
        Assert.assertEquals(4,
                faceCount(vertical, WoodConstructFaces.OPAQUE_YN | WoodConstructFaces.OPAQUE_YP)[0]);
        Assert.assertEquals(0x3c, WoodConstructFaces.visible(vertical,
                WoodConstructFaces.OPAQUE_YN | WoodConstructFaces.OPAQUE_YP)[verticalPlank]);
    }

    @Test
    public void faceMaskIsPerThread() throws Exception {
        Assert.assertEquals(-1, WoodConstructFaces.faceMask());
        WoodConstructFaces.setFaceMask(0x21);
        Assert.assertEquals(0x21, WoodConstructFaces.faceMask());

        final AtomicInteger unseen = new AtomicInteger();
        final AtomicInteger ownValue = new AtomicInteger();
        final AtomicInteger clearedValue = new AtomicInteger();
        final AtomicReference<Throwable> failure = new AtomicReference<Throwable>();
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    unseen.set(WoodConstructFaces.faceMask());
                    WoodConstructFaces.setFaceMask(0x15);
                    ownValue.set(WoodConstructFaces.faceMask());
                    WoodConstructFaces.clearFaceMask();
                    clearedValue.set(WoodConstructFaces.faceMask());
                } catch (Throwable t) {
                    failure.set(t);
                }
            }
        });
        thread.start();
        thread.join(10000);
        Assert.assertFalse("worker thread did not finish", thread.isAlive());
        Assert.assertNull(failure.get());
        Assert.assertEquals(-1, unseen.get());
        Assert.assertEquals(0x15, ownValue.get());
        Assert.assertEquals(-1, clearedValue.get());
        Assert.assertEquals("the worker's mask must not leak", 0x21, WoodConstructFaces.faceMask());

        WoodConstructFaces.clearFaceMask();
        Assert.assertEquals(-1, WoodConstructFaces.faceMask());
    }

    @Test
    public void bitsBeyondTheBlockAreIgnored() {
        BitSet corrupt = planks(plankX(3, 4));
        corrupt.set(200);
        int[] faces = WoodConstructFaces.visible(corrupt, 0);
        Assert.assertEquals(192, faces.length);
        Assert.assertEquals(0x3f, faces[plankX(3, 4)]);
    }

    @Test
    public void randomShapesAgreeWithRayVisibility() {
        Random random = new Random(20261204L);
        double[] densities = {0.03, 0.06, 0.12, 0.25, 0.5, 0.8, 1.0};
        int[] axes = {1, 1, 2, 2, 0, 0};
        int[] signs = {-1, 1, -1, 1, -1, 1};
        int[] hidden = new int[192 * 6];
        int[] kept = new int[192 * 6];
        int shapes = 0;
        int hiddenChecked = 0;
        int keptChecked = 0;
        int wronglyHidden = 0;
        int wronglyKept = 0;
        String firstWrong = "";

        while (shapes < 1200) {
            BitSet data = new BitSet(192);
            double density = densities[shapes % densities.length];
            for (int plank = 0; plank < 192; plank++) {
                if (random.nextDouble() < density) {
                    data.set(plank);
                }
            }
            if (data.isEmpty()) {
                continue;
            }
            int opaque = 0;
            for (int side = 0; side < 6; side++) {
                if (random.nextInt(4) == 0) {
                    opaque |= 1 << side;
                }
            }

            int[] faces = WoodConstructFaces.visible(data, opaque);
            int hiddenCount = 0;
            int keptCount = 0;
            for (int plank = 0; plank < 192; plank++) {
                if (!data.get(plank)) {
                    continue;
                }
                for (int side = 0; side < 6; side++) {
                    int key = plank * 6 + side;
                    if ((faces[plank] >> side & 1) == 0) {
                        hidden[hiddenCount++] = key;
                    } else {
                        kept[keptCount++] = key;
                    }
                }
            }
            shuffle(hidden, hiddenCount, random);
            shuffle(kept, keptCount, random);

            for (int n = 0; n < Math.min(8, hiddenCount); n++) {
                int key = hidden[n];
                int side = key % 6;
                hiddenChecked++;
                if (faceSeen(key / 6, axes[side], signs[side], data, opaque, random)) {
                    wronglyHidden++;
                    if (firstWrong.isEmpty()) {
                        firstWrong = "hidden plank " + (key / 6) + " side " + side + " of shape " + shapes;
                    }
                }
            }
            for (int n = 0; n < Math.min(8, keptCount); n++) {
                int key = kept[n];
                int side = key % 6;
                keptChecked++;
                if (!faceSeen(key / 6, axes[side], signs[side], data, opaque, random)) {
                    wronglyKept++;
                    if (firstWrong.isEmpty()) {
                        firstWrong = "kept plank " + (key / 6) + " side " + side + " of shape " + shapes;
                    }
                }
            }
            shapes++;
        }

        Assert.assertTrue("the random shapes must exercise hidden faces", hiddenChecked > 1000);
        Assert.assertTrue("the random shapes must exercise kept faces", keptChecked > 4000);
        Assert.assertEquals("the ray reference saw a face the rule hides: " + firstWrong, 0, wronglyHidden);
        Assert.assertEquals("the ray reference missed a face the rule keeps: " + firstWrong, 0, wronglyKept);
    }

    private static int[] faceCount(BitSet data, int opaque) {
        int[] faces = WoodConstructFaces.visible(data, opaque);
        int keptCount = 0;
        int hiddenCount = 0;
        for (int plank = 0; plank < 192; plank++) {
            if (!data.get(plank)) {
                continue;
            }
            keptCount += Integer.bitCount(faces[plank]);
            if (faces[plank] == 0) {
                hiddenCount++;
            }
        }
        return new int[] {keptCount, hiddenCount};
    }

    private static int plankX(int y, int z) {
        return y + 8 * z;
    }

    private static int plankY(int x, int z) {
        return 64 + x + 8 * z;
    }

    private static int plankZ(int x, int y) {
        return 128 + x + 8 * y;
    }

    private static BitSet planks(int... indices) {
        BitSet data = new BitSet(192);
        for (int index : indices) {
            data.set(index);
        }
        return data;
    }

    private static void shuffle(int[] values, int length, Random random) {
        for (int n = length - 1; n > 0; n--) {
            int pick = random.nextInt(n + 1);
            int swap = values[n];
            values[n] = values[pick];
            values[pick] = swap;
        }
    }

    /**
     * An independent visibility reference: a line-of-sight probe and a voxel
     * probe. The line-of-sight probe rebuilds the drawn boxes here, inflates
     * every other plank so slots narrower than a pixel count as closed, turns
     * an opaque neighbour into a slab outside the block, and looks for a ray
     * that reaches out through one of the sampled cell centres. The rule is
     * local, though: it keeps a face when one of its cell pieces is not
     * covered locally, even when farther planks seal the cavity behind that
     * piece. The voxel probe therefore asks the complementary local question:
     * is the voxel just in front of a piece free of every plank that reaches
     * the face plane within a slot? A hidden face must fail both probes; a
     * kept face has a piece that passes the voxel probe.
     */
    private static boolean faceSeen(int ownPlank, int axis, int sign, BitSet data, int opaque, Random random) {
        return rayFaceSeen(ownPlank, axis, sign, data, opaque, random)
                || locallyExposed(ownPlank, axis, sign, data, opaque);
    }

    private static boolean rayFaceSeen(int ownPlank, int axis, int sign, BitSet data, int opaque, Random random) {
        long[] own = woodBox(ownPlank);
        List<long[]> solids = new ArrayList<long[]>();
        for (int plank = data.nextSetBit(0); plank >= 0; plank = data.nextSetBit(plank + 1)) {
            if (plank == ownPlank || plank >= 192) {
                continue;
            }
            long[] box = woodBox(plank);
            solids.add(new long[] {box[0] - INFLATE, box[1] - INFLATE, box[2] - INFLATE,
                box[3] + INFLATE, box[4] + INFLATE, box[5] + INFLATE});
        }
        for (int side = 0; side < 6; side++) {
            if ((opaque >> side & 1) == 0) {
                continue;
            }
            long[] slab = {-240000L, -240000L, -240000L, 320000L, 320000L, 320000L};
            int neighbourAxis = side >> 1;
            if ((side & 1) == 0) {
                slab[neighbourAxis] = EDGE;
            } else {
                slab[neighbourAxis + 3] = 0;
            }
            solids.add(slab);
        }

        double[][] directions = directions(axis, sign, random);
        int acrossA = axis == 0 ? 1 : 0;
        int acrossB = axis == 2 ? 1 : 2;
        double[] point = new double[3];
        double[] origin = new double[3];
        for (long acrossAValue : cellCentres(own[acrossA], own[acrossA + 3])) {
            for (long acrossBValue : cellCentres(own[acrossB], own[acrossB + 3])) {
                point[axis] = sign > 0 ? own[axis + 3] : own[axis];
                point[acrossA] = acrossAValue;
                point[acrossB] = acrossBValue;
                // Start one clearance in front of the face. A plank that only
                // lies behind the face can no longer swallow the sample point,
                // while a plank that hides the face reaches across the plane
                // and still blocks the moved point through its inflation.
                origin[0] = point[0];
                origin[1] = point[1];
                origin[2] = point[2];
                origin[axis] += sign * INFLATE;
                for (double[] direction : directions) {
                    boolean blocked = false;
                    for (long[] solid : solids) {
                        if (rayHits(origin, direction, solid)) {
                            blocked = true;
                            break;
                        }
                    }
                    if (!blocked) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean locallyExposed(int ownPlank, int axis, int sign, BitSet data, int opaque) {
        long[] own = woodBox(ownPlank);
        long plane = sign > 0 ? own[axis + 3] : own[axis];
        boolean onEdge = sign > 0 ? plane >= EDGE - TOLERANCE : plane <= TOLERANCE;
        int opaqueBit = axis * 2 + (sign > 0 ? 0 : 1);
        if (onEdge && (opaque >> opaqueBit & 1) != 0) {
            return false;
        }
        int acrossA = axis == 0 ? 1 : 0;
        int acrossB = axis == 2 ? 1 : 2;
        for (long acrossAValue : cellCentres(own[acrossA], own[acrossA + 3])) {
            for (long acrossBValue : cellCentres(own[acrossB], own[acrossB + 3])) {
                boolean blocked = false;
                for (int plank = data.nextSetBit(0); plank >= 0 && plank < 192 && !blocked;
                        plank = data.nextSetBit(plank + 1)) {
                    if (plank == ownPlank) {
                        continue;
                    }
                    if (coversPoint(woodBox(plank), axis, sign, plane, acrossA, acrossAValue,
                            acrossB, acrossBValue)) {
                        blocked = true;
                    }
                }
                if (!blocked) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Whether a plank that reaches the face plane within a slot also contains
     * the given cell centre sideways. This is the local voxel probe: a plank
     * whose drawn box stops a slot short of the plane still counts, because
     * the slot is narrower than a pixel.
     */
    private static boolean coversPoint(long[] box, int axis, int sign, long plane,
            int acrossA, long acrossAValue, int acrossB, long acrossBValue) {
        boolean reaches;
        if (sign > 0) {
            reaches = box[axis] <= plane + TOLERANCE && box[axis + 3] >= plane;
        } else {
            reaches = box[axis] <= plane && box[axis + 3] >= plane - TOLERANCE;
        }
        return reaches && box[acrossA] <= acrossAValue && box[acrossA + 3] >= acrossAValue
                && box[acrossB] <= acrossBValue && box[acrossB + 3] >= acrossBValue;
    }

    private static List<Long> cellCentres(long from, long to) {
        List<Long> centres = new ArrayList<Long>();
        int first = (int) (from / CELL);
        int last = (int) ((to - 1) / CELL);
        for (int cell = first; cell <= last; cell++) {
            long centre = cell * (long) CELL + CELL / 2;
            if (centre < from) {
                centre = from;
            }
            if (centre > to) {
                centre = to;
            }
            centres.add(centre);
        }
        return centres;
    }

    private static double[][] directions(int axis, int sign, Random random) {
        double[][] directions = new double[22][];
        double[] normal = {0, 0, 0};
        normal[axis] = sign;
        directions[0] = normal;
        int found = 1;
        int diagonal = 0;
        while (found < 5) {
            double[] vector = {(diagonal & 1) == 0 ? -1 : 1, (diagonal & 2) == 0 ? -1 : 1, (diagonal & 4) == 0 ? -1 : 1};
            diagonal++;
            if (vector[axis] * sign <= 0) {
                continue;
            }
            directions[found++] = unit(vector);
        }
        while (found < directions.length) {
            double[] vector = {random.nextDouble() * 2 - 1, random.nextDouble() * 2 - 1, random.nextDouble() * 2 - 1};
            double length = Math.sqrt(vector[0] * vector[0] + vector[1] * vector[1] + vector[2] * vector[2]);
            if (length < 1e-9 || vector[axis] * sign / length <= 0.02) {
                continue;
            }
            directions[found++] = new double[] {vector[0] / length, vector[1] / length, vector[2] / length};
        }
        return directions;
    }

    private static double[] unit(double[] vector) {
        double length = Math.sqrt(vector[0] * vector[0] + vector[1] * vector[1] + vector[2] * vector[2]);
        return new double[] {vector[0] / length, vector[1] / length, vector[2] / length};
    }

    private static boolean rayHits(double[] origin, double[] direction, long[] box) {
        double near = 0;
        double far = 1e18;
        for (int axis = 0; axis < 3; axis++) {
            if (Math.abs(direction[axis]) < 1e-12) {
                if (origin[axis] < box[axis] || origin[axis] > box[axis + 3]) {
                    return false;
                }
            } else {
                double a = (box[axis] - origin[axis]) / direction[axis];
                double b = (box[axis + 3] - origin[axis]) / direction[axis];
                if (a > b) {
                    double swap = a;
                    a = b;
                    b = swap;
                }
                near = Math.max(near, a);
                far = Math.min(far, b);
                if (near > far) {
                    return false;
                }
            }
        }
        return near < far;
    }

    /** The drawn box of a plank in units of 1/80000 of a block, independent of the helper under test. */
    private static long[] woodBox(int plank) {
        int rest = plank & 63;
        int a = rest & 7;
        int b = rest >> 3;
        if (plank < 64) {
            return new long[] {3, a * 10000L + 3, b * 10000L + 3, 79997, a * 10000L + 9997, b * 10000L + 9997};
        }
        if (plank < 128) {
            return new long[] {a * 10000L, 0, b * 10000L, a * 10000L + 10000, 80000, b * 10000L + 10000};
        }
        return new long[] {a * 10000L + 1, b * 10000L + 1, 1, a * 10000L + 9999, b * 10000L + 9999, 79999};
    }
}
