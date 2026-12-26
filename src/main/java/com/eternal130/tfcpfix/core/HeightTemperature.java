package com.eternal130.tfcpfix.core;

/**
 * Pure height-adjustment step of TFC+ 0.89.1's adjustHeightToTemp, with the
 * column bio-temperature supplied by the caller so it can be cached once per
 * column during high-half terrain generation.
 */
public final class HeightTemperature {
    public static final float[] Y_FACTOR_CACHE = new float[441];

    static {
        double deltaSq = Math.pow(112.0D, 2.0D);
        for (int y = 0; y < Y_FACTOR_CACHE.length; y++) {
            Y_FACTOR_CACHE[y] = y < 144 ? 0.0F
                    : (float) (29.4D * Math.pow((double) (y - 144), 2.0D) / deltaSq);
        }
    }

    private HeightTemperature() {
    }

    public static float adjust(float temp, float bioLocal, int y) {
        return adjust(temp, bioLocal, y, Y_FACTOR_CACHE);
    }

    public static float adjust(float temp, float bioLocal, int y, float[] yFactor) {
        if (y > 144) {
            int index = y;
            if (index >= yFactor.length) {
                index = yFactor.length - 1;
            }
            temp -= yFactor[index];
        } else {
            if (y <= 144 && y > 100) {
                int localY = y - 100;
                temp = bioLocal * (1.0F - (float) localY / 44.0F)
                        + (float) localY / 44.0F * temp;
            } else {
                temp = bioLocal;
            }
        }
        return Math.max(temp, -100.0F);
    }
}
