package com.eternal130.tfcpfix.core;

import java.util.Random;

/**
 * Exact on-demand replacement for TFC+ 0.89.1's large precomputed grass
 * colour variation table. Each value is derived from the same seeded
 * {@link Random} sequence the table initializer used, without allocating a
 * Random or an array per lookup.
 */
public final class GrassVariation {
    private static final ThreadLocal<Random> RANDOM = new ThreadLocal<Random>() {
        @Override
        protected Random initialValue() {
            return new Random(0L);
        }
    };

    private GrassVariation() {
    }

    /** The original table byte for this block position and variation slot (0..31). */
    public static byte value(int x, int y, int z, int slot) {
        Random random = seeded(x, y, z);
        byte value = 0;
        for (int i = 0; i <= slot; i++) {
            value = (byte) (random.nextInt(40) - 20);
        }
        return value;
    }

    /**
     * Returns the three variation bytes needed by the grass colour formula for
     * slots {@code seedOffset}, {@code seedOffset + 1} and
     * {@code seedOffset + 2} (all modulo 32), packed into the low 24 bits.
     */
    public static int three(int x, int y, int z, int seedOffset) {
        int slot = seedOffset & 31;
        int slot1 = (slot + 1) & 31;
        int slot2 = (slot + 2) & 31;
        int last = Math.max(slot, Math.max(slot1, slot2));
        Random random = seeded(x, y, z);
        byte first = 0;
        byte second = 0;
        byte third = 0;
        for (int i = 0; i <= last; i++) {
            byte value = (byte) (random.nextInt(40) - 20);
            if (i == slot) {
                first = value;
            }
            if (i == slot1) {
                second = value;
            }
            if (i == slot2) {
                third = value;
            }
        }
        return (first & 255) | ((second & 255) << 8) | ((third & 255) << 16);
    }

    private static Random seeded(int x, int y, int z) {
        int tx = Math.abs(x % 256);
        int ty = Math.abs(y % 256);
        int tz = Math.abs(z % 256);
        long firstSeed = (long) (((tx % 119) << 1) + ((ty % 14) << 2) + ((tz % 17) << 3));
        Random random = RANDOM.get();
        random.setSeed(firstSeed);
        int secondSeed = random.nextInt(
                1 + Math.abs(tx % 143) + (Math.abs(ty % 17) << 3) + (Math.abs(tz % 7) << 6));
        random.setSeed((long) secondSeed);
        return random;
    }
}
