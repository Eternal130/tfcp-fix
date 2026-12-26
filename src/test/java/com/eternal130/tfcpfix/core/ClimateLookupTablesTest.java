package com.eternal130.tfcpfix.core;

import org.junit.Assert;
import org.junit.Test;

public class ClimateLookupTablesTest {
    @Test
    public void fillMatchesOriginalFormulas() {
        float[] yFactor = new float[441];
        float[] xFactor = new float[120001];
        float[] zFactor = new float[30001];
        float[] winterLow = new float[30001];
        float[] winterLowPrime = new float[30001];
        float[] baseTempDelta = new float[30001];
        float[] summerLow = new float[30001];
        float[] summerLowPrime = new float[30001];
        float[] summerHighVariation = new float[30001];
        float[] summerHighVariationPrime = new float[30001];
        float[] summerLowVariation = new float[30001];
        float[] winterHighVariation = new float[30001];
        float[] winterHighVariationPrime = new float[30001];
        float[] winterLowVariation = new float[30001];
        float[] maximumTemperature = new float[30001];

        ClimateLookupTables.Tables tables = new ClimateLookupTables.Tables(
                yFactor, xFactor, zFactor, winterLow, winterLowPrime, baseTempDelta,
                summerLow, summerLowPrime, summerHighVariation, summerHighVariationPrime,
                summerLowVariation, winterHighVariation, winterHighVariationPrime,
                winterLowVariation, maximumTemperature);
        ClimateLookupTables.fill(96, tables);

        double deltaSq = Math.pow(112.0D, 2.0D);
        for (int y = 0; y <= 440; y++) {
            float expected = y < 144 ? 0.0F
                    : (float) (29.4D * Math.pow((double) (y - 144), 2.0D) / deltaSq);
            Assert.assertEquals("yFactor[" + y + "]", Float.floatToIntBits(expected),
                    Float.floatToIntBits(yFactor[y]));
        }
        double circumRatio = Math.PI / 60000.0D;
        for (int x = 0; x <= 120000; x++) {
            float expected = (float) (Math.sin((double) x * circumRatio) * 2500.0D);
            Assert.assertEquals("xFactor[" + x + "]", Float.floatToIntBits(expected),
                    Float.floatToIntBits(xFactor[x]));
        }

        double dayStep = 1.0D / 96.0D;
        for (int zCoord = 0; zCoord <= 30000; zCoord++) {
            float z1 = (float) zCoord;
            float factor = Math.abs(z1) / 30000.0F;
            factor = Math.max(-1.0F, Math.min(1.0F, factor));
            double L = (double) (factor * 90.0F);
            float expectedZ = factor;
            float expectedWinterLow = (float) (2.90385E-4D * L * L * L
                    - 0.0375465D * L * L + 0.51148D * L + 18.7403D);
            float expectedWinterLowPrime = (float) (8.71155E-4D * L * L
                    - 0.083093D * L + 0.51148D);
            float expectedBase = (11.0F - factor * 3.0F) / 5.0F;
            float expectedSummerLow = (float) (2.5E-5D * L * L * L
                    - 0.015D * (L - 10.0D) * (L - 10.0D) + L / 2.0D + 20.0D)
                    + (float) Math.max(5.0D - Math.pow(L, 2.0D) / 45.0D, 0.0D)
                    + (float) Math.min(0.0D, 1.5D - Math.pow(L, 2.0D) / 750.0D);
            float expectedSummerLowPrime = (float) (6.21711E-5D * L * L
                    - 0.01398798D * L + 0.244519D);
            float expectedSummerHighVariation = (float) (1.19065E-4D * L * L * L
                    - 0.0216944D * L * L + 0.99228D * L + 5.01897D);
            float expectedSummerHighVariationPrime = (float) (4.2019500000000005E-4D * L * L
                    - 0.0393888D * L + 0.79228D);
            float expectedWinterHighVariation = (float) (-1.00645E-4D * L * L * L
                    + 0.0138831D * L * L - 0.188317D * L + 5.09465D);
            float expectedWinterHighVariationPrime = (float) (-3.01935E-4D * L * L
                    + 0.0277662D * L - 0.188317D);
            float expectedSummerLowVariation = (float) (1.26883E-4D * L * L * L
                    - 0.0121216D * L * L + 0.134343D * L - 4.95081D);
            float expectedWinterLowVariation = (float) (2.66199E-4D * L * L * L
                    - 0.0270309D * L * L + 0.35208D * L - 4.82876D);
            double warmL = Math.abs((double) (3.0F * z1) / 10000.0D);
            warmL = Math.min(warmL, 80.0D);
            double warmestTemp = -1000.0D;
            for (double day = 0.0D; day <= 1.0D; day += dayStep) {
                double temperature = day * (double) (expectedWinterHighVariation + expectedWinterLow)
                        + (1.0D - day) * (double) (expectedSummerLow + expectedSummerHighVariation)
                        + (double) expectedBase;
                if (temperature > warmestTemp) {
                    warmestTemp = temperature;
                }
            }
            String key = "z=" + zCoord;
            assertFloat(key + " zFactor", expectedZ, zFactor[zCoord]);
            assertFloat(key + " winterLow", expectedWinterLow, winterLow[zCoord]);
            assertFloat(key + " winterLowPrime", expectedWinterLowPrime, winterLowPrime[zCoord]);
            assertFloat(key + " baseTempDelta", expectedBase, baseTempDelta[zCoord]);
            assertFloat(key + " summerLow", expectedSummerLow, summerLow[zCoord]);
            assertFloat(key + " summerLowPrime", expectedSummerLowPrime, summerLowPrime[zCoord]);
            assertFloat(key + " summerHighVariation", expectedSummerHighVariation,
                    summerHighVariation[zCoord]);
            assertFloat(key + " summerHighVariationPrime", expectedSummerHighVariationPrime,
                    summerHighVariationPrime[zCoord]);
            assertFloat(key + " summerLowVariation", expectedSummerLowVariation,
                    summerLowVariation[zCoord]);
            assertFloat(key + " winterHighVariation", expectedWinterHighVariation,
                    winterHighVariation[zCoord]);
            assertFloat(key + " winterHighVariationPrime", expectedWinterHighVariationPrime,
                    winterHighVariationPrime[zCoord]);
            assertFloat(key + " winterLowVariation", expectedWinterLowVariation,
                    winterLowVariation[zCoord]);
            assertFloat(key + " maximumTemperature", (float) warmestTemp,
                    maximumTemperature[zCoord]);
        }
    }

    private static void assertFloat(String name, float expected, float actual) {
        Assert.assertEquals(name, Float.floatToIntBits(expected), Float.floatToIntBits(actual));
    }
}
