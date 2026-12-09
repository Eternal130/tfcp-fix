package com.eternal130.tfcpfix.mixin.performance;

import com.dunk.tfc.Core.TFC_Climate;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Exposes the climate helpers that TFC+ keeps private: the raw temperature of
 * a day, the current raw temperature and the precomputed grass variation
 * table. The memo and the grass colour port call these instead of duplicating
 * the target formulas.
 */
@Mixin(value = TFC_Climate.class, remap = false)
public interface MixinTFC_ClimateAccess {
    @Invoker("getTemp0")
    static float tfcpfix$getTemp0(World world, int day, int hour, int x, int z, boolean bio) {
        throw new AssertionError();
    }

    @Invoker("getTemp")
    static float tfcpfix$getTemp(World world, int x, int z) {
        throw new AssertionError();
    }

    @Accessor("PRECALC_GRASS_VARIATION")
    static byte[][][][] tfcpfix$getPrecalcGrassVariation() {
        throw new AssertionError();
    }
}
