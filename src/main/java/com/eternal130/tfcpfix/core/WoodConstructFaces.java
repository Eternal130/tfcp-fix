package com.eternal130.tfcpfix.core;

import java.util.BitSet;

/**
 * The faces of the planks of a wood construct block that can be seen.
 *
 * <p>A face is dropped only when it can never be seen: towards an opaque cube
 * on the matching side of the block, or inside another plank of the same
 * block. Planks are drawn slightly smaller than their cell (X, Y and Z
 * planks use insets of 3, 0 and 1 units, a cell being 10000 units, so a block
 * edge is 80000 units). That leaves slots of at most 4.8 units. The slots are
 * counted as 3, 0 and 1 units and everything within 6 units of a slot counts
 * as closed; 6/80000 of a block is far below a pixel, so a face that can only
 * be seen through such a gap counts as hidden.
 *
 * <p>Plank numbers are X planks y + 8z (0 to 63), Y planks 64 + x + 8z (64 to
 * 127) and Z planks 128 + x + 8y (128 to 191), where the two named coordinates
 * are the cell indices of the plank's two thin axes.
 */
public final class WoodConstructFaces {
    /** The side towards +x has an opaque cube. The bits are those of SubBlockFaces. */
    public static final int OPAQUE_XP = 1;
    public static final int OPAQUE_XN = 2;
    public static final int OPAQUE_YP = 4;
    public static final int OPAQUE_YN = 8;
    public static final int OPAQUE_ZP = 16;
    public static final int OPAQUE_ZN = 32;

    private static final int CELL = 10000;
    private static final int EDGE = 80000;
    private static final int TOLERANCE = 6;

    /** Per family (X, Y, Z planks): how far the drawn plank is inside its cell. */
    private static final int[] INSET = {3, 0, 1};
    /** Per family: the axis (x, y, z = 0, 1, 2) of the first and second thin cell of its number. */
    private static final int[] THIN_A = {1, 0, 0};
    private static final int[] THIN_B = {2, 2, 1};
    /** Per axis: the vanilla side bit towards -, then towards +. */
    private static final int[][] SIDE_BIT = {{4, 5}, {0, 1}, {2, 3}};
    /** Per axis: the opaque-neighbour bit towards -, then towards +. */
    private static final int[][] OPAQUE_BIT = {
        {OPAQUE_XN, OPAQUE_XP}, {OPAQUE_YN, OPAQUE_YP}, {OPAQUE_ZN, OPAQUE_ZP}
    };

    private static final ThreadLocal<int[]> FACE_MASK = new ThreadLocal<int[]>();

    private WoodConstructFaces() {
    }

    /**
     * The faces to draw for every one of the 192 planks, as vanilla's side
     * bits: 1 bottom, 2 top, 4 north, 8 south, 16 west, 32 east. A plank
     * without neighbours keeps all six. Bits at or beyond 192 are ignored.
     */
    public static int[] visible(BitSet data, int opaqueSides) {
        int[] faces = new int[192];
        long[][] boxes = new long[192][];
        for (int plank = data.nextSetBit(0); plank >= 0 && plank < 192; plank = data.nextSetBit(plank + 1)) {
            faces[plank] = facesOf(data, opaqueSides, boxes, plank);
        }
        return faces;
    }

    /**
     * From now on, until clearFaceMask, the face-mask query answers for a
     * plank with exactly these faces on this thread.
     */
    public static void setFaceMask(int faces) {
        int[] mask = FACE_MASK.get();
        if (mask == null) {
            mask = new int[1];
            FACE_MASK.set(mask);
        }
        mask[0] = faces;
    }

    /** The face mask set on this thread, or -1 when none is set. */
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

    private static int facesOf(BitSet data, int opaqueSides, long[][] boxes, int plank) {
        long[] own = box(boxes, plank);
        int family = plank >> 6;
        int keep = 0;
        for (int axis = 0; axis < 3; axis++) {
            for (int direction = -1; direction <= 1; direction += 2) {
                int side = direction > 0 ? 1 : 0;
                long plane = direction > 0 ? own[axis + 3] : own[axis];
                boolean onEdge = direction > 0 ? plane >= EDGE - TOLERANCE : plane <= TOLERANCE;
                if (onEdge && (opaqueSides & OPAQUE_BIT[axis][side]) != 0) {
                    continue;
                }
                if (!covered(data, boxes, own, plank, family, axis, direction, plane)) {
                    keep |= 1 << SIDE_BIT[axis][side];
                }
            }
        }
        return keep;
    }

    /**
     * Whether every part of the face is inside another plank of the block.
     * The face is cut into cells along its long axis; a piece counts as
     * hidden when one of the planks that can reach that cell covers it.
     */
    private static boolean covered(BitSet data, long[][] boxes, long[] own, int plank, int family, int axis,
            int direction, long plane) {
        int longAxis = family != axis ? family : (axis + 1) % 3;
        int thinAxis = 3 - axis - longAxis;
        int faceCell = (int) Math.min(7, (direction > 0 ? own[axis + 3] - 1 : own[axis]) / CELL);
        int thinCell = (int) (own[thinAxis] / CELL);
        for (int cell = (int) (own[longAxis] / CELL); cell <= (own[longAxis + 3] - 1) / CELL; cell++) {
            long from = Math.max(cell * CELL, own[longAxis]);
            long to = Math.min((cell + 1) * (long) CELL, own[longAxis + 3]);
            // Planks along the long axis and along the thin axis reach the
            // piece when they sit on the face's own cell, or on the next cell
            // towards the face.
            boolean hidden = false;
            for (int onFace = 0; onFace < 2 && !hidden; onFace++) {
                int reach = faceCell + (onFace == 0 ? 0 : direction);
                if (reach < 0 || reach > 7) {
                    continue;
                }
                hidden = plankCovers(data, boxes, own, plank, axis, direction, plane,
                        longAxis, thinAxis, from, to, longAxis, thinAxis, thinCell, axis, reach)
                        || plankCovers(data, boxes, own, plank, axis, direction, plane,
                                longAxis, thinAxis, from, to, thinAxis, longAxis, cell, axis, reach);
            }
            // A plank along the face axis has to sit on both of the piece's
            // cells.
            if (!hidden) {
                hidden = plankCovers(data, boxes, own, plank, axis, direction, plane,
                        longAxis, thinAxis, from, to, axis, longAxis, cell, thinAxis, thinCell);
            }
            if (!hidden) {
                return false;
            }
        }
        return true;
    }

    /**
     * Whether the plank of the given family with cells on two axes covers the
     * piece of the face between from and to: it contains the piece sideways,
     * with a slot allowed to stay open, and lies across the face's plane or
     * ahead of it by at most a slot.
     */
    private static boolean plankCovers(BitSet data, long[][] boxes, long[] own, int plank, int axis,
            int direction, long plane, int longAxis, int thinAxis, long from, long to, int family,
            int axisA, int cellA, int axisB, int cellB) {
        if (axisA != THIN_A[family]) {
            int swapAxis = axisA;
            int swapCell = cellA;
            axisA = axisB;
            cellA = cellB;
            axisB = swapAxis;
            cellB = swapCell;
        }
        int candidate = family * 64 + cellA + 8 * cellB;
        if (candidate == plank || !data.get(candidate)) {
            return false;
        }
        long[] other = box(boxes, candidate);
        if (other[longAxis] > from + TOLERANCE || other[longAxis + 3] < to - TOLERANCE
                || other[thinAxis] > own[thinAxis] + TOLERANCE
                || other[thinAxis + 3] < own[thinAxis + 3] - TOLERANCE) {
            return false;
        }
        if (direction > 0) {
            return other[axis] <= plane + TOLERANCE && other[axis + 3] >= plane;
        }
        return other[axis] <= plane && other[axis + 3] >= plane - TOLERANCE;
    }

    /**
     * The drawn box of a plank in units of 1/80000 of a block:
     * minX, minY, minZ, maxX, maxY, maxZ, cached for the current call.
     */
    private static long[] box(long[][] boxes, int plank) {
        long[] box = boxes[plank];
        if (box == null) {
            int family = plank >> 6;
            int inset = INSET[family];
            int rest = plank & 63;
            box = new long[6];
            box[family] = inset;
            box[family + 3] = EDGE - inset;
            int axisA = THIN_A[family];
            int axisB = THIN_B[family];
            box[axisA] = (rest & 7) * (long) CELL + inset;
            box[axisA + 3] = (rest & 7) * (long) CELL + CELL - inset;
            box[axisB] = (rest >> 3) * (long) CELL + inset;
            box[axisB + 3] = (rest >> 3) * (long) CELL + CELL - inset;
            boxes[plank] = box;
        }
        return box;
    }
}
