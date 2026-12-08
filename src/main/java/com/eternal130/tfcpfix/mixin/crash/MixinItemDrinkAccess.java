package com.eternal130.tfcpfix.mixin.crash;

import com.dunk.tfc.Items.ItemDrink;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Exposes the package-private drink fields that {@code ItemAlcohol.drinking}
 * reads from its parent class. Mixin can only shadow members declared directly
 * on the target class, so the parent needs a small accessor mixin.
 */
@Mixin(value = ItemDrink.class, remap = false)
public interface MixinItemDrinkAccess {
    @Accessor("canDrinkInParts")
    boolean tfcpfix$canDrinkInParts();

    @Accessor("tier")
    int tfcpfix$tier();
}
