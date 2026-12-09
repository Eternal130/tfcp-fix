package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.Core.TFC_Climate;
import com.eternal130.tfcpfix.climate.ClimateMemo;
import com.eternal130.tfcpfix.client.ClimateColors;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Routes the client colour lookups through the column memo. Each call gets one
 * session, so the nine columns of a leaf or grass block share the day's
 * climate and the per-world memo is used instead of recomputing every column
 * for every block.
 */
@Mixin(value = TFC_Climate.class, remap = false)
public class MixinTFC_ClimateColors {
    @Inject(method = "getGrassColor(Lnet/minecraft/world/World;III)I",
            at = @At("HEAD"), cancellable = true, remap = false)
    private static void tfcpfix$grassColor(World world, int x, int y, int z,
            CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(ClimateColors.grassColor(world, world, x, y, z));
    }

    @Inject(method = "getFoliageColor(Lnet/minecraft/world/World;III)I",
            at = @At("HEAD"), cancellable = true, remap = false)
    private static void tfcpfix$foliageColor(World world, int x, int y, int z,
            CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(ClimateMemo.forWorld(world).foliageColor(x, y, z));
    }

    @Inject(method = "getFoliageColorEvergreen(Lnet/minecraft/world/World;III)I",
            at = @At("HEAD"), cancellable = true, remap = false)
    private static void tfcpfix$evergreenFoliageColor(World world, int x, int y, int z,
            CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(ClimateMemo.forWorld(world).foliageColorEvergreen(x, y, z));
    }
}
