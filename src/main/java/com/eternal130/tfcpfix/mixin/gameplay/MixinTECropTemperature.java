package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Core.TFC_Time;
import com.dunk.tfc.TileEntities.TECrop;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Crops read the temperature for the day derived from their growth timer with
 * a year-relative lookup, so every year repeated the first year's weather.
 * Convert the timer to absolute days before the temperature lookup.
 */
@Mixin(value = TECrop.class, remap = false)
public class MixinTECropTemperature {
    @Redirect(
            method = "updateEntity",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/dunk/tfc/Core/TFC_Time;getDayOfYearFromTick(J)I",
                    remap = false),
            require = 1,
            remap = true)
    private static int tfcpfix$dayFromGrowthTimer(long tick) {
        return TFC_Time.getDayFromTotalHours(tick / TFC_Time.HOUR_LENGTH);
    }
}
