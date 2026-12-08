package com.eternal130.tfcpfix.core;

import java.util.Random;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class ClimateMathTest {
    @Before
    public void clearColorSource() {
        ClimateMath.setFoliageColorSource(null);
    }

    @Test
    public void dailyTempMatchesTheSeededSequence() {
        for (long seed = -3; seed <= 3; seed++) {
            for (int day = 0; day < 40; day++) {
                Random random = new Random(seed + day);
                int x = random.nextInt(100);
                float expected = (random.nextInt(Math.max(2 * x, 1)) - x) / 100f;
                Assert.assertEquals(expected, ClimateMath.dailyTemp(seed, day), 0f);
            }
        }
    }

    @Test
    public void weeklyTempMatchesTheSeededSequence() {
        for (long seed = -3; seed <= 3; seed++) {
            for (int week = 0; week < 40; week++) {
                Random random = new Random(seed + week);
                int x = random.nextInt(100);
                float expected = (random.nextInt(Math.max(2 * x, 1)) - x) / 100f;
                Assert.assertEquals(expected, ClimateMath.weeklyTemp(seed, week), 0f);
            }
        }
    }

    @Test
    public void dailyAndWeeklyTemperaturesAreStable() {
        for (long seed = -5; seed <= 5; seed++) {
            for (int day = 0; day < 30; day++) {
                float daily = ClimateMath.dailyTemp(seed, day);
                Assert.assertEquals(daily, ClimateMath.dailyTemp(seed, day), 0f);
                Assert.assertTrue(daily > -1f && daily < 1f);
                float weekly = ClimateMath.weeklyTemp(seed, day);
                Assert.assertEquals(weekly, ClimateMath.weeklyTemp(seed, day), 0f);
                Assert.assertTrue(weekly > -1f && weekly < 1f);
            }
        }
    }

    @Test
    public void keyRoundTripsForNegativeAndBoundaryCoordinates() {
        int[][] points = { { 0, 0 }, { 15, 15 }, { 16, 0 }, { -1, -1 }, { -16, -16 }, { -17, 7 } };
        for (int[] point : points) {
            long key = ClimateMath.chunkKey(point[0], point[1]);
            int index = ClimateMath.index(point[0], point[1]);
            Assert.assertEquals(point[0], ClimateMath.x(key, index));
            Assert.assertEquals(point[1], ClimateMath.z(key, index));
        }
    }

    @Test
    public void keyAndIndexPackChunkAndColumnCoordinates() {
        Assert.assertEquals(0L, ClimateMath.chunkKey(0, 0));
        Assert.assertEquals(1L, ClimateMath.chunkKey(16, 0));
        Assert.assertEquals(1L << 32, ClimateMath.chunkKey(0, 16));
        Assert.assertEquals(0xFFFFFFFFL, ClimateMath.chunkKey(-16, 0));
        Assert.assertEquals(0, ClimateMath.index(0, 0));
        Assert.assertEquals(15, ClimateMath.index(15, 0));
        Assert.assertEquals(16, ClimateMath.index(0, 1));
        Assert.assertEquals(255, ClimateMath.index(15, 15));
    }

    @Test
    public void foliageColoursStayInRange() {
        for (float temperature = -40; temperature <= 60; temperature += 5) {
            for (float rainfall = 0; rainfall <= 1000; rainfall += 50) {
                int colour = ClimateMath.foliageColorOf(temperature, rainfall);
                Assert.assertTrue((colour & 0xFF000000) == 0xFF000000);
            }
        }
    }

    @Test
    public void evergreenColoursStayInRange() {
        for (float rainfall = 0; rainfall <= 1000; rainfall += 50) {
            for (float temperature = -40; temperature <= 60; temperature += 5) {
                int colour = ClimateMath.evergreenColorOf(rainfall, temperature);
                Assert.assertTrue((colour & 0xFF000000) == 0xFF000000);
            }
        }
    }

    @Test
    public void foliageUsesTheDeadColourAtOrBelowTheThresholds() {
        Assert.assertEquals(0xFF896727, ClimateMath.foliageColorOf(5f, 200f));
        Assert.assertEquals(0xFF896727, ClimateMath.foliageColorOf(20f, 100f));
        Assert.assertEquals(0xFF896727, ClimateMath.evergreenColorOf(100f, 20f));
    }

    @Test
    public void livingFoliageUsesTheInstalledColorSource() {
        ClimateMath.setFoliageColorSource(new ClimateMath.FoliageColorSource() {
            @Override
            public int color(double temperature, double rainfall) {
                return 0xFF123456;
            }
        });
        Assert.assertEquals(0xFF123456, ClimateMath.foliageColorOf(10f, 200f));
        Assert.assertEquals(0xFF123456, ClimateMath.evergreenColorOf(200f, 10f));
        Assert.assertEquals(0xFF896727, ClimateMath.foliageColorOf(5f, 200f));
        Assert.assertEquals(0xFF896727, ClimateMath.evergreenColorOf(100f, 10f));
    }

    @Test
    public void livingFoliagePassesNormalizedClimateToTheSource() {
        final double[] seen = new double[2];
        ClimateMath.setFoliageColorSource(new ClimateMath.FoliageColorSource() {
            @Override
            public int color(double temperature, double rainfall) {
                seen[0] = temperature;
                seen[1] = rainfall;
                return 0;
            }
        });
        ClimateMath.foliageColorOf(17f, 800f);
        Assert.assertEquals((17f + 35f) / 87f, seen[0], 1e-6);
        Assert.assertEquals(0.1f, seen[1], 1e-6);
        ClimateMath.evergreenColorOf(800f, 17f);
        Assert.assertEquals((17f + 35f) / 87f, seen[0], 1e-6);
        Assert.assertEquals(0.1f, seen[1], 1e-6);
    }

    @Test
    public void foliageFallsBackToTheBasicColourWithoutASource() {
        Assert.assertEquals(0xFF48B518, ClimateMath.foliageColorOf(10f, 200f));
        Assert.assertEquals(0xFF48B518, ClimateMath.evergreenColorOf(200f, 10f));
    }

    @Test
    public void averageColorOfNineKnownColours() {
        int[] colours = { 0x002030, 0x102030, 0x202030, 0x302030, 0x402030,
                0x502030, 0x602030, 0x702030, 0x802030 };
        Assert.assertEquals(0x402030, ClimateMath.averageColor(colours));
    }

    @Test
    public void averageColorMasksTheHighBits() {
        int[] colours = { 0xFF002030, 0xFF102030, 0xFF202030, 0xFF302030, 0xFF402030,
                0xFF502030, 0xFF602030, 0xFF702030, 0xFF802030 };
        Assert.assertEquals(0x402030, ClimateMath.averageColor(colours));
    }
}
