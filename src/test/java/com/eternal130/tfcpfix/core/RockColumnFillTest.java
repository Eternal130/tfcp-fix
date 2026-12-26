package com.eternal130.tfcpfix.core;

import java.util.Random;

import org.junit.Assert;
import org.junit.Test;

public class RockColumnFillTest {
    private static byte[] referencePlan(Random rand, int offset, int rockLayer2Height,
            int rockLayer3Height, boolean hasRock2) {
        byte[] layers = new byte[128];
        for (int height = 127; height >= 0; --height) {
            if (height <= 1 + offset / 3 + rand.nextInt(3)) {
                layers[height] = 0;
            } else if (height <= rockLayer3Height + offset) {
                layers[height] = 3;
            } else if (height <= rockLayer2Height + offset && height > 55 + offset && hasRock2) {
                layers[height] = 2;
            } else {
                layers[height] = 1;
            }
        }
        return layers;
    }

    @Test
    public void planMatchesOriginalForRandomColumns() {
        for (int seed = 0; seed < 5000; seed++) {
            Random params = new Random(seed * 31L + 7L);
            int offset = params.nextInt(117) - 5;
            int rockLayer2Height = params.nextInt(81);
            int rockLayer3Height = params.nextInt(81);
            boolean hasRock2 = params.nextBoolean();
            Random referenceRand = new Random(seed);
            Random planRand = new Random(seed);
            byte[] expected = referencePlan(referenceRand, offset, rockLayer2Height,
                    rockLayer3Height, hasRock2);
            byte[] actual = RockColumnFill.plan(planRand, offset, rockLayer2Height,
                    rockLayer3Height, hasRock2);
            Assert.assertArrayEquals("seed=" + seed + " offset=" + offset
                    + " layer2=" + rockLayer2Height + " layer3=" + rockLayer3Height
                    + " rock2=" + hasRock2, expected, actual);
            Assert.assertEquals("RNG state seed=" + seed,
                    referenceRand.nextInt(), planRand.nextInt());
        }
    }

    @Test
    public void planKeepsBedrockGapAtBPlusTwo() {
        int offset = 18; // B = 1 + 18/3 = 7; gap heights are 9 (B+2) and 8 (B+1)
        boolean found = false;
        for (int seed = 0; seed < 1000; seed++) {
            byte[] layers = RockColumnFill.plan(new Random(seed), offset, 0, 0, false);
            if (layers[7] == 0 && layers[8] != 0 && layers[9] == 0) {
                found = true;
                break;
            }
        }
        Assert.assertTrue("expected a seed with bedrock at B+2 but not at B+1", found);
    }
}
