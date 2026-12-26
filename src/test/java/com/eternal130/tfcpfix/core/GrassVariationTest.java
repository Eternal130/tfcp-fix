package com.eternal130.tfcpfix.core;

import java.util.Random;

import org.junit.Assert;
import org.junit.Test;

public class GrassVariationTest {
    private static byte[] referenceTable(int x, int y, int z) {
        int tx = Math.abs(x % 256);
        int ty = Math.abs(y % 256);
        int tz = Math.abs(z % 256);
        Random rand = new Random((long) ((tx % 119 << 1) + (ty % 14 << 2) + (tz % 17 << 3)));
        rand = new Random((long) rand.nextInt(
                1 + Math.abs(tx % 143) + (Math.abs(ty % 17) << 3) + (Math.abs(tz % 7) << 6)));
        byte[] out = new byte[32];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) (rand.nextInt(40) - 20);
        }
        return out;
    }

    private static int pack(byte a, byte b, byte c) {
        return (a & 255) | ((b & 255) << 8) | ((c & 255) << 16);
    }

    @Test
    public void valueMatchesOriginalRandomTable() {
        int[] coordinates = {-513, -257, -1, 0, 1, 255, 256, 513, 1024};
        for (int x : coordinates) {
            for (int y : coordinates) {
                for (int z : coordinates) {
                    byte[] expected = referenceTable(x, y, z);
                    for (int slot = 0; slot < 32; slot++) {
                        Assert.assertEquals("x=" + x + " y=" + y + " z=" + z + " slot=" + slot,
                                expected[slot], GrassVariation.value(x, y, z, slot));
                    }
                }
            }
        }
    }

    @Test
    public void threePacksThreeConsecutiveSlots() {
        int[] offsets = {0, 1, 30, 31, 32, 63};
        int[] coordinates = {-513, -1, 0, 256, 1024};
        for (int x : coordinates) {
            for (int z : coordinates) {
                byte[] expected = referenceTable(x, 145, z);
                for (int offset : offsets) {
                    int packed = GrassVariation.three(x, 145, z, offset);
                    Assert.assertEquals("first x=" + x + " z=" + z + " offset=" + offset,
                            expected[offset % 32], (byte) packed);
                    Assert.assertEquals("second x=" + x + " z=" + z + " offset=" + offset,
                            expected[(offset + 1) % 32], (byte) (packed >> 8));
                    Assert.assertEquals("third x=" + x + " z=" + z + " offset=" + offset,
                            expected[(offset + 2) % 32], (byte) (packed >> 16));
                    Assert.assertEquals("packing x=" + x + " z=" + z + " offset=" + offset,
                            pack(expected[offset % 32], expected[(offset + 1) % 32],
                                    expected[(offset + 2) % 32]),
                            packed);
                }
            }
        }
    }
}
