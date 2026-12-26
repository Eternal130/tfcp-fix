package com.eternal130.tfcpfix.core;

import java.util.Arrays;
import java.util.Random;

/**
 * Plans and fills the low-half rock column exactly as TFC+ 0.89.1 does,
 * consuming one nextInt(3) per height from 127 down to 0. Layer codes: 0
 * bedrock, 1 rock layer 1, 2 rock layer 2, 3 rock layer 3. The caller passes in
 * the block/meta values because the helper stays independent of Minecraft
 * bootstrap in unit tests.
 */
public final class RockColumnFill {
    public static final int BEDROCK = 0;
    public static final int ROCK_1 = 1;
    public static final int ROCK_2 = 2;
    public static final int ROCK_3 = 3;

    public interface Lookup {
        float bioTemperature(Object world, int worldX, int worldZ);

        Object sandBlock(int sandId);

        byte sandMeta(int sandId);
    }

    private RockColumnFill() {
    }

    public static byte[] plan(Random rand, int seaLevelOffset, int rockLayer2Height,
            int rockLayer3Height, boolean hasRock2) {
        byte[] layers = new byte[128];
        for (int height = 127; height >= 0; --height) {
            if (height <= 1 + seaLevelOffset / 3 + rand.nextInt(3)) {
                layers[height] = BEDROCK;
            } else if (height <= rockLayer3Height + seaLevelOffset) {
                layers[height] = ROCK_3;
            } else if (height <= rockLayer2Height + seaLevelOffset && height > 55 + seaLevelOffset
                    && hasRock2) {
                layers[height] = ROCK_2;
            } else {
                layers[height] = ROCK_1;
            }
        }
        return layers;
    }

    /**
     * Fills one low-half column (heights 0..127 at {@code base}) and applies
     * the beach/ocean sand override at heights 127/126. The caller's low half
     * is expected to be cleared (all null), which is how provideChunk prepares
     * idsBig before the high/low passes. Height 126 metadata is always reset
     * to 0, and height 126 is turned back into bedrock when its planned layer
     * is bedrock, matching the original 127-to-0 loop order.
     */
    public static void fillColumn(Object[] idsBig, byte[] metaBig, int base, Random rand,
            int seaLevelOffset, int rockLayer2Height, int rockLayer3Height, Object bedrock,
            Object rock1, Object rock2, Object rock3, byte rock1Meta, byte rock2Meta,
            byte rock3Meta, boolean beachOrOcean, Object blockAbove, Object saltWater,
            int rock1Data1, Object world, int worldX, int worldZ, Lookup lookup) {
        byte[] layers = plan(rand, seaLevelOffset, rockLayer2Height, rockLayer3Height,
                rock2 != null);
        fillRuns(idsBig, metaBig, base, layers, bedrock, rock1, rock2, rock3, rock1Meta,
                rock2Meta, rock3Meta);

        if (beachOrOcean && blockAbove == saltWater && layers[127] != BEDROCK) {
            float bioTemp = lookup.bioTemperature(world, worldX, worldZ);
            int sandId = chooseSandId(bioTemp, rock1Data1);
            Object sand = lookup.sandBlock(sandId);
            byte sandMeta = lookup.sandMeta(sandId);
            idsBig[base + 127] = sand;
            metaBig[base + 127] = sandMeta;
            idsBig[base + 126] = sand;
            metaBig[base + 126] = 0;
            if (layers[126] == BEDROCK) {
                idsBig[base + 126] = bedrock;
            }
        }
    }

    private static void fillRuns(Object[] idsBig, byte[] metaBig, int base, byte[] layers,
            Object bedrock, Object rock1, Object rock2, Object rock3, byte rock1Meta,
            byte rock2Meta, byte rock3Meta) {
        int height = 0;
        while (height < 128) {
            int code = layers[height];
            int end = height + 1;
            while (end < 128 && layers[end] == code) {
                ++end;
            }
            Object block;
            byte meta;
            if (code == BEDROCK) {
                block = bedrock;
                meta = 0;
            } else if (code == ROCK_2) {
                block = rock2;
                meta = rock2Meta;
            } else if (code == ROCK_3) {
                block = rock3;
                meta = rock3Meta;
            } else {
                block = rock1;
                meta = rock1Meta;
            }
            Arrays.fill(idsBig, base + height, base + end, block);
            Arrays.fill(metaBig, base + height, base + end, meta);
            height = end;
        }
    }

    private static int chooseSandId(float bioTemp, int rock1Data1) {
        if (bioTemp <= 25.0F && bioTemp > 5.0F) {
            return 15;
        }
        if (bioTemp > 25.0F) {
            return 10;
        }
        return rock1Data1;
    }
}
