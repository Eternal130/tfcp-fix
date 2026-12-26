package com.eternal130.tfcpfix.core;

import java.util.Random;

/**
 * Plans the low-half rock column exactly as TFC+ 0.89.1 fills it, consuming
 * one nextInt(3) per height from 127 down to 0. Layer codes: 0 bedrock, 1 rock
 * layer 1, 2 rock layer 2, 3 rock layer 3. The caller bulk-fills runs of the
 * same code, which also preserves isolated bedrock layers at B+1 or B+2.
 */
public final class RockColumnFill {
    public static final int BEDROCK = 0;
    public static final int ROCK_1 = 1;
    public static final int ROCK_2 = 2;
    public static final int ROCK_3 = 3;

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
}
