package com.eternal130.tfcpfix.core;

import java.util.BitSet;

import org.junit.Assert;
import org.junit.Test;

public class WoodConstructBoxesTest {
    @Test
    public void fullBlockGivesTheOldBoxesInAscendingNumber() {
        BitSet full = new BitSet(192);
        full.set(0, 192);
        float div = 1f / 8;
        float[] out = new float[6];
        for (int n = 0; n < 192; n++) {
            int rest = n & 63;
            int a = rest & 7;
            int b = rest >> 3;
            float[] expected;
            if (n < 64) {
                expected = new float[] {0, div * a, div * b, 1, div * a + div, div * b + div};
            } else if (n < 128) {
                expected = new float[] {div * a, 0, div * b, div * a + div, 1, div * b + div};
            } else {
                expected = new float[] {div * a, div * b, 0, div * a + div, div * b + div, 1};
            }
            Assert.assertTrue("plank " + n + " must have a box", WoodConstructBoxes.bounds(full, n, out));
            for (int i = 0; i < 6; i++) {
                Assert.assertEquals("plank " + n + " coordinate " + i, expected[i], out[i], 0.0f);
            }
        }
    }

    @Test
    public void sparsePlanksGiveTheirBoxesInAscendingNumber() {
        BitSet sparse = planks(5, 70, 191);
        float div = 1f / 8;
        float[][] expected = {
            {0, div * 5, 0, 1, div * 5 + div, div},
            {div * 6, 0, 0, div * 6 + div, 1, div},
            {div * 7, div * 7, 0, div * 7 + div, div * 7 + div, 1}
        };
        float[] out = new float[6];
        for (int n = 0; n < 3; n++) {
            Assert.assertTrue("sparse plank " + n, WoodConstructBoxes.bounds(sparse, n, out));
            for (int i = 0; i < 6; i++) {
                Assert.assertEquals("sparse plank " + n + " coordinate " + i, expected[n][i], out[i], 0.0f);
            }
        }
        fill(out, -7f);
        Assert.assertFalse("there is no fourth plank", WoodConstructBoxes.bounds(sparse, 3, out));
        assertUntouched(out, -7f);
    }

    @Test
    public void missingPlanksLeaveTheOutputUntouched() {
        BitSet sparse = planks(5, 70, 191);
        float untouched = -7f;
        float[] out = new float[6];
        fill(out, untouched);
        Assert.assertFalse(WoodConstructBoxes.bounds(sparse, 3, out));
        assertUntouched(out, untouched);

        fill(out, untouched);
        Assert.assertFalse(WoodConstructBoxes.bounds(sparse, -1, out));
        assertUntouched(out, untouched);

        fill(out, untouched);
        Assert.assertFalse(WoodConstructBoxes.bounds(new BitSet(192), 0, out));
        assertUntouched(out, untouched);
    }

    @Test
    public void bitsBeyondTheBlockGiveNoBox() {
        BitSet corrupt = planks(5);
        corrupt.set(200);
        float untouched = -7f;
        float[] out = new float[6];
        Assert.assertTrue(WoodConstructBoxes.bounds(corrupt, 0, out));
        Assert.assertEquals(0.0f, out[0], 0.0f);
        Assert.assertEquals(1f / 8 * 5, out[1], 0.0f);

        fill(out, untouched);
        Assert.assertFalse(WoodConstructBoxes.bounds(corrupt, 1, out));
        assertUntouched(out, untouched);

        BitSet onlyBeyond = new BitSet(192);
        onlyBeyond.set(200);
        fill(out, untouched);
        Assert.assertFalse(WoodConstructBoxes.bounds(onlyBeyond, 0, out));
        assertUntouched(out, untouched);
    }

    @Test
    public void planksOfTruncatesACopyAndLeavesTheOriginalAlone() {
        BitSet beyond = planks(5);
        beyond.set(200);
        BitSet limited = WoodConstructBoxes.planksOf(beyond);
        Assert.assertNotSame(beyond, limited);
        Assert.assertEquals(5, limited.nextSetBit(0));
        Assert.assertTrue(limited.nextSetBit(6) < 0);
        Assert.assertTrue("the original must keep its bit beyond the block", beyond.get(200));
        Assert.assertEquals(1, limited.cardinality());

        BitSet full = new BitSet(192);
        full.set(0, 192);
        BitSet empty = new BitSet(192);
        BitSet sparse = planks(5, 70, 191);
        Assert.assertTrue(WoodConstructBoxes.planksOf(empty).isEmpty());
        Assert.assertEquals(192, WoodConstructBoxes.planksOf(full).cardinality());
        Assert.assertEquals(3, WoodConstructBoxes.planksOf(sparse).cardinality());
    }

    private static BitSet planks(int... indices) {
        BitSet data = new BitSet(192);
        for (int index : indices) {
            data.set(index);
        }
        return data;
    }

    private static void fill(float[] out, float value) {
        for (int i = 0; i < out.length; i++) {
            out[i] = value;
        }
    }

    private static void assertUntouched(float[] out, float value) {
        for (int i = 0; i < out.length; i++) {
            Assert.assertEquals("coordinate " + i + " must not change", value, out[i], 0.0f);
        }
    }
}
