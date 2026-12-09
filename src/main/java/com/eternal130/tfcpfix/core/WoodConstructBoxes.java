package com.eternal130.tfcpfix.core;

import java.util.BitSet;

/**
 * The collision boxes of the planks of a wood construct block, in block
 * coordinates. Plank numbers are X planks y + 8z (0 to 63), Y planks 64 + x +
 * 8z (64 to 127) and Z planks 128 + x + 8y (128 to 191), where the two named
 * coordinates are the cell indices of the plank's two thin axes.
 */
public final class WoodConstructBoxes {
    private static final float DIV = 1f / 8;

    private WoodConstructBoxes() {
    }

    /**
     * A copy of the planks that holds the first 192 bits only; the block's
     * loops never looked past them.
     */
    public static BitSet planksOf(BitSet data) {
        BitSet snapshot = (BitSet) data.clone();
        if (snapshot.length() > 192) {
            snapshot.clear(192, snapshot.length());
        }
        return snapshot;
    }

    /**
     * Writes the box of the n-th set plank in ascending number into out:
     * minX, minY, minZ, maxX, maxY, maxZ. Returns false, and leaves out alone,
     * when there is no such plank; a bit beyond the 192 planks counts for
     * nothing.
     */
    public static boolean bounds(BitSet data, int n, float[] out) {
        if (n < 0) {
            return false;
        }
        int plank = -1;
        for (int found = 0; found <= n; found++) {
            plank = data.nextSetBit(plank + 1);
            if (plank < 0 || plank >= 192) {
                return false;
            }
        }
        int rest = plank & 63;
        int a = rest & 7;
        int b = rest >> 3;
        if (plank < 64) {
            out[0] = 0;
            out[1] = DIV * a;
            out[2] = DIV * b;
            out[3] = 1;
            out[4] = out[1] + DIV;
            out[5] = out[2] + DIV;
        } else if (plank < 128) {
            out[0] = DIV * a;
            out[1] = 0;
            out[2] = DIV * b;
            out[3] = out[0] + DIV;
            out[4] = 1;
            out[5] = out[2] + DIV;
        } else {
            out[0] = DIV * a;
            out[1] = DIV * b;
            out[2] = 0;
            out[3] = out[0] + DIV;
            out[4] = out[1] + DIV;
            out[5] = 1;
        }
        return true;
    }
}
