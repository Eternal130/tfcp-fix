package com.eternal130.tfcpfix.core;

import com.dunk.tfc.api.Enums.EnumFuelMaterial;

/**
 * Selects the fuel taste profile used by the cooking and smoking code. The
 * first 32 entries are the enum constants in {@link EnumFuelMaterial} ordinal
 * order; the entries 32 to 37 are the extra wood types whose profiles are
 * stored five positions earlier in the fuel table.
 *
 * <p>Any other ordinal has no taste profile and gets a neutral, empty one.
 */
public final class FuelTaste {
    private static final int[] NEUTRAL = new int[] { 0, 0, 0, 0, 0 };

    private FuelTaste() {
    }

    public static int[] profile(int ordinal) {
        if (ordinal >= 0 && ordinal <= 31) {
            return EnumFuelMaterial.values()[ordinal].tasteProfile;
        }
        if (ordinal >= 32 && ordinal <= 37) {
            return WoodFuel.forWood(ordinal - 5).tasteProfile;
        }
        return NEUTRAL.clone();
    }
}
