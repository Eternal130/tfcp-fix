package com.eternal130.tfcpfix.core;

import org.junit.Assert;
import org.junit.Test;

public class HeightTemperatureTest {
    private static float referenceAdjust(float temp, float bioLocal, int y, float[] yFactor) {
        if (y > 144) {
            int i = y;
            if (i >= yFactor.length) {
                i = yFactor.length - 1;
            }
            temp -= yFactor[i];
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

    @Test
    public void adjustMatchesOriginalAtEveryHeightAndFloat() {
        float[] yFactor = new float[441];
        double deltaSq = Math.pow(112.0D, 2.0D);
        for (int y = 0; y < yFactor.length; y++) {
            yFactor[y] = y < 144 ? 0.0F
                    : (float) (29.4D * Math.pow((double) (y - 144), 2.0D) / deltaSq);
        }
        float[] temps = {-150.0F, -100.0F, -20.25F, 0.0F, 1.5F, 30.0F, 80.75F};
        float[] bioTemps = {-150.0F, -100.0F, -20.25F, 0.0F, 1.5F, 30.0F, 80.75F};
        int[] extraHeights = {440, 500};
        for (int y = 100; y <= 255; y++) {
            checkHeight(temps, bioTemps, y, yFactor);
        }
        for (int y : extraHeights) {
            checkHeight(temps, bioTemps, y, yFactor);
        }
    }

    @Test
    public void overloadUsesOriginalYFactorTable() {
        float[] yFactor = new float[441];
        double deltaSq = Math.pow(112.0D, 2.0D);
        for (int y = 0; y < yFactor.length; y++) {
            yFactor[y] = y < 144 ? 0.0F
                    : (float) (29.4D * Math.pow((double) (y - 144), 2.0D) / deltaSq);
        }
        float[] temps = {-150.0F, -100.0F, -20.25F, 0.0F, 1.5F, 30.0F, 80.75F};
        for (int y = 0; y <= 440; y++) {
            for (float temp : temps) {
                for (float bioLocal : temps) {
                    float expected = referenceAdjust(temp, bioLocal, y, yFactor);
                    float actual = HeightTemperature.adjust(temp, bioLocal, y);
                    Assert.assertEquals("y=" + y + " temp=" + temp + " bio=" + bioLocal,
                            Float.floatToIntBits(expected), Float.floatToIntBits(actual));
                }
            }
        }
    }

    private static void checkHeight(float[] temps, float[] bioTemps, int y, float[] yFactor) {
        for (float temp : temps) {
            for (float bioLocal : bioTemps) {
                float expected = referenceAdjust(temp, bioLocal, y, yFactor);
                float actual = HeightTemperature.adjust(temp, bioLocal, y, yFactor);
                Assert.assertEquals("y=" + y + " temp=" + temp + " bio=" + bioLocal,
                        Float.floatToIntBits(expected), Float.floatToIntBits(actual));
            }
        }
    }
}
