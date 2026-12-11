package com.eternal130.tfcpfix.core;

/**
 * Tick arithmetic shared by the branch and leaf code. Both blocks gate their
 * periodic work on {@code totalTicks % 10 == z % 10}, which never matches
 * negative positions because Java's {@code %} keeps the sign. The helpers
 * supply tick values that make the redirected comparison behave like a
 * floor-modulo phase without changing the compiled comparison.
 */
public final class BranchTicks {
    private BranchTicks() {
    }

    /**
     * The tick on which a branch is always due: the block position itself.
     */
    public static long alwaysDue(long totalTicks, int z) {
        return (long) z;
    }

    /**
     * The tick value used by the original {@code tick % 10 == z % 10} gate.
     * When the floor-modulo phase matches, it returns the signed Java remainder
     * of {@code z}, so the gate opens for negative positions too. Otherwise it
     * returns {@code totalTicks}, whose non-negative remainder cannot equal a
     * negative {@code z % 10}. This keeps the gate equivalent to
     * {@code totalTicks % 10 == Math.floorMod(z, 10)}.
     */
    public static long leafSoundTick(long totalTicks, int z) {
        int mod = Math.floorMod(z, 10);
        if (totalTicks % 10 == mod) {
            return z % 10;
        }
        return totalTicks;
    }
}
