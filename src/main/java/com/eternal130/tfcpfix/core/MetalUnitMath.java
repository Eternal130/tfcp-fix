package com.eternal130.tfcpfix.core;

/**
 * The damage arithmetic shared by the pottery molds and the containers that
 * fill them. A mold stores one damage value per metal: the row at
 * {@code baseDamage} is a full mold and each further {@code counter} damage
 * removes one unit. The row one counter above the full row is either a hot
 * full mold or a cold mold one unit short, so the caller passes the hot-full
 * marker explicitly.
 *
 * <p>This class names no Minecraft class. Every method expects
 * {@code counter > 0} and {@code maxUnits >= 0}, as configured for the molds.
 */
public final class MetalUnitMath {
    private MetalUnitMath() {
    }

    /**
     * The units left in a mold. A damage below {@code baseDamage} has no
     * units; a hot-full mold shifts its extra row back onto the full row.
     * The result is clamped to {@code 0..maxUnits}.
     */
    public static int units(int damage, int baseDamage, int counter, int maxUnits, boolean hotFull) {
        if (damage < baseDamage) {
            return 0;
        }
        int shifted = damage - baseDamage;
        if (hotFull && shifted >= counter && shifted < counter * 2) {
            shifted -= counter;
        }
        int units = maxUnits - shifted / counter;
        return Math.max(0, Math.min(maxUnits, units));
    }

    /**
     * The last damage value the mold needs: the empty row plus room for every
     * metal index at that empty row.
     */
    public static int maxDamage(int baseDamage, int counter, int maxUnits) {
        return baseDamage + counter * maxUnits + Math.max(0, counter - 1);
    }

    /**
     * The canonical zero-unit damage for one metal index.
     */
    public static int emptyDamage(int baseDamage, int counter, int maxUnits, int metalIndex) {
        return baseDamage + maxUnits * counter + metalIndex;
    }

    /**
     * How many of the requested units fit in the mold. Never negative and
     * never more than the free space.
     */
    public static int addedUnits(int damage, int baseDamage, int counter, int maxUnits, boolean hotFull,
            int requested) {
        int free = maxUnits - units(damage, baseDamage, counter, maxUnits, hotFull);
        return Math.max(0, Math.min(requested, free));
    }

    /**
     * The damage after adding units to the mold: each added unit costs one
     * counter of damage.
     */
    public static int damageAfterAdd(int damage, int counter, int addedUnits) {
        return damage - addedUnits * counter;
    }

    /**
     * Whether the damage is in the row directly above the cold full row.
     */
    public static boolean isHotRow(int damage, int baseDamage, int counter) {
        return damage >= baseDamage + counter && damage < baseDamage + 2 * counter;
    }
}
