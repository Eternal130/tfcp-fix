package com.eternal130.tfcpfix.core;

/**
 * Resolves the temperature at which a crucible item melts or cooks. A
 * non-negative cookable value wins; otherwise a smeltable item with a positive
 * melting point uses that point. Anything else has no melt result.
 */
public final class CrucibleMelt {
    private CrucibleMelt() {
    }

    public static float resolve(float cookable, boolean smeltable, float meltingPoint) {
        if (cookable >= 0.0F) {
            return cookable;
        }
        if (smeltable && meltingPoint > 0.0F) {
            return meltingPoint;
        }
        return -1.0F;
    }
}
