package com.eternal130.tfcpfix.core;

/**
 * Per-leaf brightness variation for Fancy graphics. It names no Minecraft
 * class so that the standalone checks can call it.
 */
public final class FancyLeafJitter {
    private FancyLeafJitter() {
    }

    /**
     * The brightness offset for a leaf position, in [-40, 39]. The same
     * coordinate always produces the same offset and no objects are
     * allocated.
     */
    public static int darkLight(int x, int y, int z) {
        int hash = (x * 73856093) ^ (y * 19349663) ^ (z * 83492791);
        return ((hash & 0x7FFFFFFF) % 80) - 40;
    }

    /**
     * Applies the brightness offset to the red, green and blue channels,
     * clamps each channel to [0, 255] and returns an opaque colour.
     */
    public static int apply(int colour, int x, int y, int z) {
        int darkLight = darkLight(x, y, z);
        int red = clamp(((colour >>> 16) & 255) + darkLight);
        int green = clamp(((colour >>> 8) & 255) + darkLight);
        int blue = clamp((colour & 255) + darkLight);
        return (255 << 24) | (red << 16) | (green << 8) | blue;
    }

    private static int clamp(int value) {
        if (value < 0) {
            return 0;
        }
        if (value > 255) {
            return 255;
        }
        return value;
    }
}
