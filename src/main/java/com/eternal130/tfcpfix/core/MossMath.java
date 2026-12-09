package com.eternal130.tfcpfix.core;

/**
 * The ten directions the branch renderer checks for moss. They depend only on
 * the branch's two rotations: every identity direction is rotated around X and
 * then around Y.
 *
 * <p>This class names no Minecraft class and allocates only the ten three-entry
 * results. Its trigonometry reproduces the sine table used by the game's
 * vectors, so the resulting doubles are bit-identical to the renderer's old
 * per-block loop.
 */
public final class MossMath {
    /** Number of directions in the order Y, y, X, x, Z, z, Xy, xy, Zy, zy. */
    public static final int COUNT = 10;

    private static final int TABLE_SIZE = 65536;
    private static final float TABLE_SCALE = 10430.378f;
    private static final float COSINE_OFFSET = 16384.0f;

    private static final float[] SINE = new float[TABLE_SIZE];

    static {
        for (int i = 0; i < TABLE_SIZE; i++) {
            SINE[i] = (float) Math.sin((double) i * Math.PI * 2.0d / TABLE_SIZE);
        }
    }

    private MossMath() {
    }

    /**
     * The ten rotated directions in the order Y, y, X, x, Z, z, Xy, xy, Zy,
     * zy. Six start at unit length and four are face diagonals with length
     * {@code sqrt(2)}; rotation preserves the length.
     */
    public static double[][] compute(float rotation, float yRotation) {
        double[][] vectors = {
                {0.0d, 1.0d, 0.0d},
                {0.0d, -1.0d, 0.0d},
                {1.0d, 0.0d, 0.0d},
                {-1.0d, 0.0d, 0.0d},
                {0.0d, 0.0d, 1.0d},
                {0.0d, 0.0d, -1.0d},
                {1.0d, -1.0d, 0.0d},
                {-1.0d, -1.0d, 0.0d},
                {0.0d, -1.0d, 1.0d},
                {0.0d, -1.0d, -1.0d}
        };
        for (int i = 0; i < vectors.length; i++) {
            rotateAroundX(vectors[i], rotation);
            rotateAroundY(vectors[i], yRotation);
        }
        return vectors;
    }

    /**
     * The exact arithmetic of the game's X rotation, including its table-based
     * sine and cosine.
     */
    private static void rotateAroundX(double[] vector, float angle) {
        float cosine = cosine(angle);
        float sine = sine(angle);
        double y = vector[1];
        double z = vector[2];
        vector[1] = y * (double) cosine + z * (double) sine;
        vector[2] = z * (double) cosine - y * (double) sine;
    }

    /**
     * The exact arithmetic of the game's Y rotation, including its table-based
     * sine and cosine.
     */
    private static void rotateAroundY(double[] vector, float angle) {
        float cosine = cosine(angle);
        float sine = sine(angle);
        double x = vector[0];
        double z = vector[2];
        vector[0] = x * (double) cosine + z * (double) sine;
        vector[2] = z * (double) cosine - x * (double) sine;
    }

    private static float sine(float angle) {
        return SINE[(int) (angle * TABLE_SCALE) & (TABLE_SIZE - 1)];
    }

    private static float cosine(float angle) {
        return SINE[(int) (angle * TABLE_SCALE + COSINE_OFFSET) & (TABLE_SIZE - 1)];
    }
}
