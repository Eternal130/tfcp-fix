package com.eternal130.tfcpfix.core;

import java.util.Random;

/**
 * The pure parts of the climate maths: the seeded daily and weekly
 * temperature variation, the foliage colour branches, the nine-colour
 * average and the chunk/column key mapping. It names no Minecraft or TFC
 * class so the standalone tests can call it.
 */
public final class ClimateMath {
    /** The foliage colour below the living-foliage thresholds, with an opaque alpha byte. */
    public static final int FOLIAGE_DEAD = 0xFF896727;
    /** The plain living-foliage colour used when no client colour source is installed, with an opaque alpha byte. */
    public static final int FOLIAGE_BASIC = 0xFF48B518;

    private static final float MAX_TEMPERATURE = 52f;

    /**
     * The live foliage lookup of the client. It receives the normalized
     * temperature and rainfall (both 0 to 1) and returns a 0xRRGGBB colour.
     * The client installs the real colour table; without one the basic
     * living colour is returned, so this class itself stays free of client
     * classes.
     */
    public interface FoliageColorSource {
        int color(double temperature, double rainfall);
    }

    private static volatile FoliageColorSource foliageColorSource;

    private ClimateMath() {
    }

    /**
     * Installs the live foliage lookup used for the living branch, or null to
     * fall back to {@link #FOLIAGE_BASIC}.
     */
    public static void setFoliageColorSource(FoliageColorSource source) {
        foliageColorSource = source;
    }

    /** The daily temperature variation of one (seed, day). */
    public static float dailyTemp(long seed, int day) {
        Random random = new Random(seed + day);
        int x = random.nextInt(100);
        return (random.nextInt(Math.max(2 * x, 1)) - x) / 100f;
    }

    /** The weekly temperature variation of one (seed, week). */
    public static float weeklyTemp(long seed, int week) {
        Random random = new Random(seed + week);
        int x = random.nextInt(100);
        return (random.nextInt(Math.max(2 * x, 1)) - x) / 100f;
    }

    /**
     * The foliage colour for a height-adjusted temperature and a rainfall.
     * Above the thresholds the live source supplies the colour; otherwise
     * the dead colour is used.
     */
    public static int foliageColorOf(float temperature, float rainfall) {
        if (temperature > 5f && rainfall > 100f) {
            float temp = (temperature + 35f) / (MAX_TEMPERATURE + 35f);
            float rain = rainfall / 8000f;
            return livingFoliageColor(clamp(temp), clamp(rain));
        }
        return FOLIAGE_DEAD;
    }

    /**
     * The evergreen foliage colour for a rainfall and the live temperature.
     * Above the rainfall threshold the live source supplies the colour;
     * otherwise the dead colour is used.
     */
    public static int evergreenColorOf(float rainfall, float liveTemp) {
        if (rainfall > 100f) {
            float temp = (liveTemp + 35f) / (MAX_TEMPERATURE + 35f);
            float rain = rainfall / 8000f;
            return livingFoliageColor(clamp(temp), clamp(rain));
        }
        return FOLIAGE_DEAD;
    }

    private static int livingFoliageColor(double temperature, double rainfall) {
        FoliageColorSource source = foliageColorSource;
        int color = source == null ? FOLIAGE_BASIC : source.color(temperature, rainfall);
        return color | 0xFF000000;
    }

    private static double clamp(float value) {
        return value < 0f ? 0d : value > 1f ? 1d : value;
    }

    /**
     * The integer average of one colour per column, with the same channel
     * masks and truncating division as the nine-column foliage loop.
     */
    public static int averageColor(int[] colors) {
        int red = 0;
        int green = 0;
        int blue = 0;
        for (int color : colors) {
            red += (color & 0xFF0000) >> 16;
            green += (color & 0x00FF00) >> 8;
            blue += color & 0xFF;
        }
        return ((red / 9) & 255) << 16 | ((green / 9) & 255) << 8 | (blue / 9) & 255;
    }

    /** The chunk key: the chunk's x in the low 32 bits, its z in the high 32. */
    public static long chunkKey(int x, int z) {
        return ((long) (x >> 4) & 0xFFFFFFFFL) | (((long) (z >> 4) & 0xFFFFFFFFL) << 32);
    }

    /** The column index inside a chunk: z in the high nibble, x in the low nibble. */
    public static int index(int x, int z) {
        return ((z & 15) << 4) | (x & 15);
    }

    /** The world x of a column in a chunk. */
    public static int x(long chunkKey, int index) {
        return ((int) chunkKey << 4) | (index & 15);
    }

    /** The world z of a column in a chunk. */
    public static int z(long chunkKey, int index) {
        return ((int) (chunkKey >> 32) << 4) | (index >> 4);
    }
}
