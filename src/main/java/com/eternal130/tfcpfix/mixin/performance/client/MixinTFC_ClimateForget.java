package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.Core.TFC_Climate;
import com.eternal130.tfcpfix.climate.ClimateMemo;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Drops the column memo of a world when TFC+ drops the world's cache manager,
 * so a reloaded world starts from fresh climate data.
 */
@Mixin(value = TFC_Climate.class, remap = false)
public class MixinTFC_ClimateForget {
    @Inject(method = "removeCacheManager", at = @At("TAIL"))
    private static void tfcpfix$forgetClimateMemo(World world, CallbackInfo ci) {
        ClimateMemo.forget(world);
    }
}
