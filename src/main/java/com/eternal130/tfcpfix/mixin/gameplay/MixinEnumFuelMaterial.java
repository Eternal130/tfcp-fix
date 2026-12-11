package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.api.Enums.EnumFuelMaterial;
import com.eternal130.tfcpfix.core.FuelTaste;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * The enum's own profile lookup only knew the enum constants, so fuel tastes
 * for the newer wood types and any out-of-range value were read incorrectly.
 * Delegate to the shared table, which maps the extra ordinals and falls back
 * to a neutral profile.
 */
@Mixin(value = EnumFuelMaterial.class, remap = false)
public class MixinEnumFuelMaterial {
    /**
     * @author TFCP Fix
     * @reason Read every fuel taste through the shared ordinal table.
     */
    @Overwrite(remap = false)
    public static int[] getFuelProfile(int ordinal) {
        return FuelTaste.profile(ordinal);
    }
}
