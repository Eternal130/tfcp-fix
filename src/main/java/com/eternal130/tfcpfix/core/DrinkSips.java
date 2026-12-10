package com.eternal130.tfcpfix.core;

/**
 * Converts a drink's damage and a requested number of sips into the sips that
 * may actually be consumed. Part drinks spend one damage point per sip, while
 * a whole drink uses the full bottle volume. The alcohol cap limits how many
 * sips of a strong spirit may be taken at once so a single drink cannot apply
 * the whole bottle's alcohol.
 */
public final class DrinkSips {
    private static final float MIN_ALCOHOL_CONTENT = 0.000001f;
    private static final float VOLUME_PER_SIP = 50f;

    private DrinkSips() {}

    /**
     * Number of sips a drink consumes. For part drinks the remaining sips come
     * from the durability left on the stack, and an explicit request is capped
     * at that remainder. A whole drink ({@code requested == -1}) consumes all
     * remaining sips. Non-part drinks always consume the whole volume.
     */
    public static int sips(int maxDamage, int damage, int requested,
            boolean canDrinkInParts, float volume) {
        if (!canDrinkInParts) {
            return nonNegative((int) (volume / VOLUME_PER_SIP));
        }
        int consumed = Math.max(0, damage);
        int remaining = Math.max(0, Math.min(maxDamage, maxDamage - consumed));
        if (requested == -1) {
            return remaining;
        }
        if (requested <= 0) {
            return 0;
        }
        return Math.min(requested, remaining);
    }

    /**
     * Largest number of sips a partial drink may take at once. The alcohol
     * limit is two units of alcohol content; a bottle can never exceed its own
     * sip count.
     */
    public static int cap(float alcoholContent, float volume) {
        int bottleSips = nonNegative((int) (volume / VOLUME_PER_SIP));
        int alcoholSips = nonNegative((int) (2f / Math.max(MIN_ALCOHOL_CONTENT, alcoholContent)));
        return Math.min(alcoholSips, bottleSips);
    }

    private static int nonNegative(int value) {
        return Math.max(0, value);
    }
}
