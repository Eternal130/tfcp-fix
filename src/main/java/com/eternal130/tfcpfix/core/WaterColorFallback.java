package com.eternal130.tfcpfix.core;

/**
 * TFC's liquid colour multiplier scans same-level water and divides by the
 * number of matching blocks; when the scan finds none the result is zero via
 * NaN. A flowing sluice can have its water only one block above or below, so
 * fall back to the fresh-water base colour instead of rendering black.
 */
public final class WaterColorFallback {
    /** TFCFluids.FRESHWATER base colour (0x153045). */
    public static final int FRESH_WATER_COLOR = 0x153045;

    private WaterColorFallback() {
    }

    public static int resolve(int colourMultiplier) {
        return colourMultiplier == 0 ? FRESH_WATER_COLOR : colourMultiplier;
    }
}
