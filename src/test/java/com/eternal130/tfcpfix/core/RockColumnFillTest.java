package com.eternal130.tfcpfix.core;

import java.util.Random;

import org.junit.Assert;
import org.junit.Test;

public class RockColumnFillTest {
    private static final Object BEDROCK = "bedrock";
    private static final Object ROCK_1 = "rock1";
    private static final Object ROCK_2 = "rock2";
    private static final Object ROCK_3 = "rock3";
    private static final Object SALT_WATER = "saltWater";
    private static final Object OTHER_ABOVE = "stone";
    private static final Object WORLD = "world";
    private static final byte ROCK_1_META = (byte) 3;
    private static final byte ROCK_2_META = (byte) 7;
    private static final byte ROCK_3_META = (byte) 11;

    private static final class TestLookup implements RockColumnFill.Lookup {
        final float bioTemp;
        int bioTempCalls;

        TestLookup(float bioTemp) {
            this.bioTemp = bioTemp;
        }

        @Override
        public float bioTemperature(Object world, int worldX, int worldZ) {
            Assert.assertSame(WORLD, world);
            Assert.assertEquals(0, worldX);
            Assert.assertEquals(0, worldZ);
            bioTempCalls++;
            return bioTemp;
        }

        @Override
        public Object sandBlock(int sandId) {
            return "sand:" + sandId;
        }

        @Override
        public byte sandMeta(int sandId) {
            return (byte) (sandId & 15);
        }
    }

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

    /**
     * Reference implementation of the original 0.89.1 replaceBlocksForBiomeLow
     * per-column loop. The lava branch is unreachable before cave carving
     * because the low half starts empty and is always filled here.
     */
    private static void referenceFillColumn(Object[] idsBig, byte[] metaBig, int base,
            Random rand, int offset, int layer2Height, int layer3Height, Object rock2,
            boolean beachOrOcean, Object above, float bioTemp, int rock1Data1,
            TestLookup lookup, int[] coverage) {
        boolean overridden = false;
        int overrideBranch = -1;
        for (int height = 127; height >= 0; --height) {
            int indexBig = base + height;
            metaBig[indexBig] = 0;
            if (height <= 1 + offset / 3 + rand.nextInt(3)) {
                idsBig[indexBig] = BEDROCK;
            } else if (idsBig[indexBig] == null) {
                if (height <= layer3Height + offset) {
                    idsBig[indexBig] = ROCK_3;
                    metaBig[indexBig] = ROCK_3_META;
                } else if (height <= layer2Height + offset && height > 55 + offset
                        && rock2 != null) {
                    idsBig[indexBig] = ROCK_2;
                    metaBig[indexBig] = ROCK_2_META;
                } else {
                    idsBig[indexBig] = ROCK_1;
                    metaBig[indexBig] = ROCK_1_META;
                }
                if (beachOrOcean && idsBig[indexBig + 1] == SALT_WATER) {
                    int sandId;
                    if (bioTemp <= 25.0F && bioTemp > 5.0F) {
                        sandId = 15;
                        overrideBranch = 0;
                    } else if (bioTemp > 25.0F) {
                        sandId = 10;
                        overrideBranch = 1;
                    } else {
                        sandId = rock1Data1;
                        overrideBranch = 2;
                    }
                    Object sand = lookup.sandBlock(sandId);
                    byte sandMeta = lookup.sandMeta(sandId);
                    idsBig[indexBig] = sand;
                    metaBig[indexBig] = sandMeta;
                    idsBig[indexBig - 1] = sand;
                    metaBig[indexBig - 1] = sandMeta;
                    overridden = true;
                }
            }
        }
        if (!beachOrOcean) {
            coverage[3]++;
        } else if (above != SALT_WATER) {
            coverage[4]++;
        } else if (!overridden) {
            coverage[5]++;
        } else {
            coverage[overrideBranch]++;
            if (idsBig[base + 126] == BEDROCK) {
                coverage[6]++;
            } else {
                coverage[7]++;
            }
        }
        if (rock2 == null) {
            coverage[8]++;
        }
    }

    private static int columnBaseFor(Random params) {
        return params.nextInt(4) * 256;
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

    @Test
    public void fillColumnMatchesOriginalAcrossSandAndBedrockBranches() {
        int[] offsets = { 0, 10, 55, 100, 369, 378, 420 };
        float[] bioTemps = { -20.0F, 5.0F, 5.001F, 10.0F, 25.0F, 25.001F, 35.0F };
        int[] coverage = new int[9];
        for (int seed = 0; seed < 6000; seed++) {
            Random params = new Random(seed * 131L + 17L);
            int base = columnBaseFor(params);
            int offset = offsets[params.nextInt(offsets.length)];
            int layer2Height = params.nextInt(81);
            int layer3Height = params.nextInt(81);
            boolean hasRock2 = params.nextBoolean();
            boolean beachOrOcean = params.nextBoolean();
            boolean waterAbove = params.nextBoolean();
            float bioTemp = bioTemps[params.nextInt(bioTemps.length)];
            int rock1Data1 = params.nextInt(24);
            Object rock2 = hasRock2 ? ROCK_2 : null;
            Object above = waterAbove ? SALT_WATER : OTHER_ABOVE;

            Object[] expectedIds = new Object[base + 256];
            byte[] expectedMeta = new byte[base + 256];
            expectedIds[base + 128] = above;
            TestLookup referenceLookup = new TestLookup(bioTemp);
            Random referenceRand = new Random(seed);
            referenceFillColumn(expectedIds, expectedMeta, base, referenceRand, offset,
                    layer2Height, layer3Height, rock2, beachOrOcean, above, bioTemp,
                    rock1Data1, referenceLookup, coverage);

            Object[] actualIds = new Object[base + 256];
            byte[] actualMeta = new byte[base + 256];
            actualIds[base + 128] = above;
            TestLookup actualLookup = new TestLookup(bioTemp);
            Random actualRand = new Random(seed);
            RockColumnFill.fillColumn(actualIds, actualMeta, base, actualRand, offset,
                    layer2Height, layer3Height, BEDROCK, ROCK_1, rock2, ROCK_3,
                    ROCK_1_META, ROCK_2_META, ROCK_3_META, beachOrOcean, actualIds[base + 128],
                    SALT_WATER, rock1Data1, WORLD, 0, 0, actualLookup);

            String context = "seed=" + seed + " base=" + base + " offset=" + offset
                    + " layer2=" + layer2Height + " layer3=" + layer3Height
                    + " rock2=" + hasRock2 + " beach=" + beachOrOcean
                    + " waterAbove=" + waterAbove + " bioTemp=" + bioTemp
                    + " rock1Data1=" + rock1Data1;
            Assert.assertArrayEquals("blocks " + context, expectedIds, actualIds);
            Assert.assertArrayEquals("metadata " + context, expectedMeta, actualMeta);
            Assert.assertEquals("RNG state " + context,
                    referenceRand.nextInt(), actualRand.nextInt());
        }
        Assert.assertTrue("quartz sand branch not covered", coverage[0] > 0);
        Assert.assertTrue("chalk sand branch not covered", coverage[1] > 0);
        Assert.assertTrue("rock1 sand branch not covered", coverage[2] > 0);
        Assert.assertTrue("non-beach/ocean branch not covered", coverage[3] > 0);
        Assert.assertTrue("non-water-above branch not covered", coverage[4] > 0);
        Assert.assertTrue("top-bedrock skip branch not covered", coverage[5] > 0);
        Assert.assertTrue("bedrock at height 126 with override not covered", coverage[6] > 0);
        Assert.assertTrue("sand at height 126 without bedrock not covered", coverage[7] > 0);
        Assert.assertTrue("rock2 == null branch not covered", coverage[8] > 0);
    }

    @Test
    public void fillColumnOnlyQueriesTemperatureWhenSandOverrideTriggers() {
        TestLookup lookup = new TestLookup(10.0F);
        Object[] ids = new Object[256];
        byte[] meta = new byte[256];
        ids[128] = OTHER_ABOVE;
        RockColumnFill.fillColumn(ids, meta, 0, new Random(1), 0, 0, 0,
                BEDROCK, ROCK_1, null, ROCK_3, ROCK_1_META, ROCK_2_META, ROCK_3_META,
                true, ids[128], SALT_WATER, 1, WORLD, 0, 0, lookup);
        Assert.assertEquals(0, lookup.bioTempCalls);

        ids = new Object[256];
        meta = new byte[256];
        ids[128] = SALT_WATER;
        RockColumnFill.fillColumn(ids, meta, 0, new Random(1), 0, 0, 0,
                BEDROCK, ROCK_1, null, ROCK_3, ROCK_1_META, ROCK_2_META, ROCK_3_META,
                true, ids[128], SALT_WATER, 1, WORLD, 0, 0, lookup);
        Assert.assertEquals(1, lookup.bioTempCalls);
    }
}
