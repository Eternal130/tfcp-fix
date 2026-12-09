package com.eternal130.tfcpfix.core;

/**
 * The light of a face of a stair or a detailed block that the whole-block
 * priming left without light: vanilla draws the floor of a block that stands
 * on the ground with the light inside the ground, and does not draw a face
 * that an opaque neighbour hides at all. Such a face is only ever seen from
 * inside the block (the floor of a notch, the soffit of a stair), so it takes
 * the light of the block's own position and the plain shade of its direction.
 */
public final class FaceLightFallback {
    /** Vanilla's shade of a face in renderStandardBlockWithColorMultiplier. */
    private static final float[] SHADE = {0.5F, 1.0F, 0.8F, 0.8F, 0.6F, 0.6F};

    private FaceLightFallback() {
    }

    /**
     * True when the four captured corners (top left, top right, bottom left,
     * bottom right) all have light 0.
     */
    public static boolean isUnlit(int topLeft, int topRight, int bottomLeft, int bottomRight) {
        return (topLeft | topRight | bottomLeft | bottomRight) == 0;
    }

    /** Vanilla's shade of the face: 0 down, 1 up, 2 north, 3 south, 4 west, 5 east. */
    public static float shade(int side) {
        return SHADE[side];
    }

    /**
     * Red, green and blue of a corner of such a face: the block's colour
     * multiplier times the shade of the face.
     */
    public static float[] colour(int rgb, int side) {
        float shade = SHADE[side];
        return new float[]{
            shade * (rgb >> 16 & 255) / 255F,
            shade * (rgb >> 8 & 255) / 255F,
            shade * (rgb & 255) / 255F
        };
    }
}
