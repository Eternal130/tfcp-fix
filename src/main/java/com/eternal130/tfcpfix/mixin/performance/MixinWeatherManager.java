package com.eternal130.tfcpfix.mixin.performance;

import java.util.Random;

import com.dunk.tfc.Core.WeatherManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * TFC+ computes the daily and weekly temperature variation with one shared
 * {@link Random}. Two threads that call it at the same time interleave their
 * seeds and read each other's sequence, so a column can get a value the server
 * never computed. A local random per call makes the result depend only on the
 * world seed and the day, and a single-slot holder saves the allocation when
 * the same day is asked for repeatedly, as chunk meshes do.
 */
@Mixin(value = WeatherManager.class, remap = false)
public class MixinWeatherManager {
    @Shadow
    public long seed;

    @Unique
    private volatile DailyTemp tfcpfix$lastDailyTemp;

    /**
     * @author TFCP Fix
     * @reason A shared Random hands interleaved values to concurrent callers.
     */
    @Overwrite(remap = false)
    public float getDailyTemp(int day) {
        DailyTemp last = tfcpfix$lastDailyTemp;
        if (last == null || last.seed != seed || last.day != day) {
            Random random = new Random(seed + day);
            int x = random.nextInt(100);
            last = new DailyTemp(seed, day, (random.nextInt(Math.max(2 * x, 1)) - x) / 100f);
            tfcpfix$lastDailyTemp = last;
        }
        return last.value;
    }

    /**
     * @author TFCP Fix
     * @reason A shared Random hands interleaved values to concurrent callers.
     */
    @Overwrite(remap = false)
    public float getWeeklyTemp(int week) {
        Random random = new Random(seed + week);
        int x = random.nextInt(100);
        return (random.nextInt(Math.max(2 * x, 1)) - x) / 100f;
    }

    /** One computed (seed, day, value) triple. Public so the target class can hold the field. */
    public static final class DailyTemp {
        public final long seed;
        public final int day;
        public final float value;

        public DailyTemp(long seed, int day, float value) {
            this.seed = seed;
            this.day = day;
            this.value = value;
        }
    }
}
