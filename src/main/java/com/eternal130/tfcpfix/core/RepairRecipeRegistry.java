package com.eternal130.tfcpfix.core;

/**
 * Adds repair-list maintenance to the clothing manager. The target class has
 * no such method in 0.89.1, so it is supplied by a Mixin and consumed through
 * this interface instead of a direct reference.
 */
public interface RepairRecipeRegistry {
    /**
     * Removes every recipe whose repair flag is set, keeping the normal
     * sewing recipes. The backing list may be a copy-on-write list, so the
     * implementation must not rely on iterator removal on the live list.
     */
    void removeRepairRecipes();
}
