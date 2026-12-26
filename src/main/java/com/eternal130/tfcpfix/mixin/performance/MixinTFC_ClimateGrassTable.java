package com.eternal130.tfcpfix.mixin.performance;

import com.dunk.tfc.Core.TFC_Climate;
import com.dunk.tfc.Core.TFC_Time;
import com.eternal130.tfcpfix.core.ClimateLookupTables;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * TFC+ precomputes a 256x256x256x32 grass colour variation table and fills it
 * at startup. The table alone holds roughly 0.9GB including its byte-array
 * headers, and filling it creates tens of millions of temporary Random
 * objects. Shrink the static allocation and skip the fill; the value is
 * computed on demand by GrassVariation instead.
 */
@Mixin(value = TFC_Climate.class, remap = false)
public class MixinTFC_ClimateGrassTable {
    @Shadow
    private static float[] X_FACTOR_CACHE;

    @Shadow
    private static float[] Y_FACTOR_CACHE;

    @Shadow
    private static float[] Z_FACTOR_CACHE;

    @Shadow
    private static float[] WINTER_LOW_TEMP_CACHE;

    @Shadow
    private static float[] WINTER_LOW_TEMP_PRIME_CACHE;

    @Shadow
    private static float[] BASE_TEMP_DELTA_CACHE;

    @Shadow
    private static float[] SUMMER_LOW_TEMP_CACHE;

    @Shadow
    private static float[] SUMMER_LOW_TEMP_PRIME_CACHE;

    @Shadow
    private static float[] SUMMER_HIGH_VARIATION_CACHE;

    @Shadow
    private static float[] SUMMER_HIGH_VARIATION_PRIME_CACHE;

    @Shadow
    private static float[] SUMMER_LOW_VARIATION_CACHE;

    @Shadow
    private static float[] WINTER_HIGH_VARIATION_CACHE;

    @Shadow
    private static float[] WINTER_HIGH_VARIATION_PRIME_CACHE;

    @Shadow
    private static float[] WINTER_LOW_VARIATION_CACHE;

    @Shadow
    private static float[] MAXIMUM_TEMPERATURE;

    /**
     * Replaces the four dimensions of the grass variation table allocation
     * (256, 256, 256, 32) with 1,1,1,1. Those constants exist nowhere else in
     * the target's static initializer.
     */
    @ModifyConstant(
            method = "<clinit>",
            constant = {@Constant(intValue = 256), @Constant(intValue = 32)},
            require = 4,
            allow = 4)
    private static int tfcpfix$shrinkGrassVariationTable(int value) {
        return 1;
    }

    /**
     * Initializes every climate lookup table except the removed grass
     * variation table, using the same formulas as TFC+ 0.89.1.
     *
     * @author TFCP Fix
     * @reason The grass variation table is no longer allocated or filled;
     *         the remaining lookup tables keep their original values.
     */
    @Overwrite(remap = false)
    public static void initCache() {
        ClimateLookupTables.fill(TFC_Time.daysInYear, new ClimateLookupTables.Tables(
                Y_FACTOR_CACHE, X_FACTOR_CACHE, Z_FACTOR_CACHE,
                WINTER_LOW_TEMP_CACHE, WINTER_LOW_TEMP_PRIME_CACHE, BASE_TEMP_DELTA_CACHE,
                SUMMER_LOW_TEMP_CACHE, SUMMER_LOW_TEMP_PRIME_CACHE,
                SUMMER_HIGH_VARIATION_CACHE, SUMMER_HIGH_VARIATION_PRIME_CACHE,
                SUMMER_LOW_VARIATION_CACHE, WINTER_HIGH_VARIATION_CACHE,
                WINTER_HIGH_VARIATION_PRIME_CACHE, WINTER_LOW_VARIATION_CACHE,
                MAXIMUM_TEMPERATURE));
    }
}
