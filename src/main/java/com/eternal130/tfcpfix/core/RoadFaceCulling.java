package com.eternal130.tfcpfix.core;

/**
 * Face mask for one road render layer and the per-thread switch the block
 * reads while that layer is drawn. Outside a layer draw the mask stays 0, so
 * every face renders exactly as it did before.
 */
public final class RoadFaceCulling {
    private static final ThreadLocal<int[]> MASK = new ThreadLocal<int[]>() {
        @Override
        protected int[] initialValue() {
            return new int[1];
        }
    };

    private RoadFaceCulling() {
    }

    /**
     * Faces hidden by the layer stack or by a neighbour. Bit 0 is the bottom
     * face, then top, north, south, west and east.
     */
    public static int layerMask(double bottom, double top, boolean topLayer, double below,
            double north, double south, double west, double east) {
        int mask = 0;
        if (bottom > 0 || below >= 1.0) {
            mask |= 1 << 0;
        }
        if (!topLayer) {
            mask |= 1 << 1;
        }
        if (north >= top) {
            mask |= 1 << 2;
        }
        if (south >= top) {
            mask |= 1 << 3;
        }
        if (west >= top) {
            mask |= 1 << 4;
        }
        if (east >= top) {
            mask |= 1 << 5;
        }
        return mask;
    }

    /**
     * The layer mask when the caller may ask for every face, as when a
     * preview filters to one layer and hides the neighbouring layers. An
     * all-faces request keeps every face of every layer.
     */
    public static int layerMask(double bottom, double top, boolean topLayer, double below,
            double north, double south, double west, double east, boolean allFaces) {
        return allFaces ? 0
                : layerMask(bottom, top, topLayer, below, north, south, west, east);
    }

    /**
     * Replaces the current face mask and returns the previous one. The
     * renderer restores the old value in a finally block.
     */
    public static int swap(int mask) {
        int[] state = MASK.get();
        int old = state[0];
        state[0] = mask;
        return old;
    }

    public static boolean isCulled(int side) {
        return (MASK.get()[0] & (1 << side)) != 0;
    }
}
