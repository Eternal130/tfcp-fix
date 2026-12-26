package com.eternal130.tfcpfix.core;

/**
 * Initializes the climate lookup tables from TFC+ 0.89.1 without the
 * 256x256x256x32 grass variation table. The arithmetic order and casts match
 * the original static cache initialization so every entry is bit-identical.
 */
public final class ClimateLookupTables {
    public static final class Tables {
        public final float[] yFactor;
        public final float[] xFactor;
        public final float[] zFactor;
        public final float[] winterLow;
        public final float[] winterLowPrime;
        public final float[] baseTempDelta;
        public final float[] summerLow;
        public final float[] summerLowPrime;
        public final float[] summerHighVariation;
        public final float[] summerHighVariationPrime;
        public final float[] summerLowVariation;
        public final float[] winterHighVariation;
        public final float[] winterHighVariationPrime;
        public final float[] winterLowVariation;
        public final float[] maximumTemperature;

        public Tables(float[] yFactor, float[] xFactor, float[] zFactor,
                float[] winterLow, float[] winterLowPrime, float[] baseTempDelta,
                float[] summerLow, float[] summerLowPrime, float[] summerHighVariation,
                float[] summerHighVariationPrime, float[] summerLowVariation,
                float[] winterHighVariation, float[] winterHighVariationPrime,
                float[] winterLowVariation, float[] maximumTemperature) {
            this.yFactor = yFactor;
            this.xFactor = xFactor;
            this.zFactor = zFactor;
            this.winterLow = winterLow;
            this.winterLowPrime = winterLowPrime;
            this.baseTempDelta = baseTempDelta;
            this.summerLow = summerLow;
            this.summerLowPrime = summerLowPrime;
            this.summerHighVariation = summerHighVariation;
            this.summerHighVariationPrime = summerHighVariationPrime;
            this.summerLowVariation = summerLowVariation;
            this.winterHighVariation = winterHighVariation;
            this.winterHighVariationPrime = winterHighVariationPrime;
            this.winterLowVariation = winterLowVariation;
            this.maximumTemperature = maximumTemperature;
        }
    }

    private ClimateLookupTables() {
    }

    public static void fill(int daysInYear, Tables tables) {
        double deltaSq = Math.pow(112.0D, 2.0D);
        for (int y = 0; y < tables.yFactor.length; y++) {
            float factor;
            if (y < 144) {
                factor = 0.0F;
            } else {
                factor = (float) (29.4D * Math.pow((double) (y - 144), 2.0D) / deltaSq);
            }
            tables.yFactor[y] = factor;
        }

        double circumRatio = 5.235987755982988E-5D;
        for (int x = 0; x < tables.xFactor.length; x++) {
            tables.xFactor[x] = (float) (Math.sin((double) x * circumRatio) * 2500.0D);
        }

        double dayStep = 1.0D / (double) daysInYear;
        int maxZ = Math.min(30000, tables.zFactor.length - 1);
        for (int zCoord = 0; zCoord <= maxZ; zCoord++) {
            float z1 = (float) zCoord;
            float factor = Math.abs(z1) / 30000.0F;
            factor = Math.max(-1.0F, Math.min(1.0F, factor));
            tables.zFactor[zCoord] = factor;
            double L = (double) (factor * 90.0F);
            tables.summerLow[zCoord] = (float) (2.5E-5D * L * L * L
                    - 0.015D * (L - 10.0D) * (L - 10.0D) + L / 2.0D + 20.0D)
                    + (float) Math.max(5.0D - Math.pow(L, 2.0D) / 45.0D, 0.0D)
                    + (float) Math.min(0.0D, 1.5D - Math.pow(L, 2.0D) / 750.0D);
            tables.summerLowPrime[zCoord] = (float) (6.21711E-5D * L * L
                    - 0.01398798D * L + 0.244519D);
            tables.winterLow[zCoord] = (float) (2.90385E-4D * L * L * L
                    - 0.0375465D * L * L + 0.51148D * L + 18.7403D);
            tables.winterLowPrime[zCoord] = (float) (8.71155E-4D * L * L
                    - 0.083093D * L + 0.51148D);
            tables.baseTempDelta[zCoord] = (11.0F - factor * 3.0F) / 5.0F;
            tables.summerHighVariation[zCoord] = (float) (1.19065E-4D * L * L * L
                    - 0.0216944D * L * L + 0.99228D * L + 5.01897D);
            tables.summerHighVariationPrime[zCoord] = (float) (4.2019500000000005E-4D * L * L
                    - 0.0393888D * L + 0.79228D);
            tables.winterHighVariation[zCoord] = (float) (-1.00645E-4D * L * L * L
                    + 0.0138831D * L * L - 0.188317D * L + 5.09465D);
            tables.winterHighVariationPrime[zCoord] = (float) (-3.01935E-4D * L * L
                    + 0.0277662D * L - 0.188317D);
            tables.summerLowVariation[zCoord] = (float) (1.26883E-4D * L * L * L
                    - 0.0121216D * L * L + 0.134343D * L - 4.95081D);
            tables.winterLowVariation[zCoord] = (float) (2.66199E-4D * L * L * L
                    - 0.0270309D * L * L + 0.35208D * L - 4.82876D);
            L = Math.abs((double) (3.0F * z1) / 10000.0D);
            L = Math.min(L, 80.0D);
            double warmestTemp = -1000.0D;
            for (double day = 0.0D; day <= 1.0D; day += dayStep) {
                double temperature = day
                        * (double) (tables.winterHighVariation[zCoord] + tables.winterLow[zCoord])
                        + (1.0D - day)
                                * (double) (tables.summerLow[zCoord] + tables.summerHighVariation[zCoord])
                        + (double) tables.baseTempDelta[zCoord];
                if (temperature > warmestTemp) {
                    warmestTemp = temperature;
                }
            }
            tables.maximumTemperature[zCoord] = (float) warmestTemp;
        }
    }
}
