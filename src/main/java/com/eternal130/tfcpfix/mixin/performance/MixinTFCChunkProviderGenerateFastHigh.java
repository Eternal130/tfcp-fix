package com.eternal130.tfcpfix.mixin.performance;

import com.dunk.tfc.Core.TFC_Climate;
import com.dunk.tfc.WorldGen.TFCChunkProviderGenerate;
import com.eternal130.tfcpfix.core.HeightTemperature;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The high-half biome pass queries the same 16x16 rainfall grid twice and
 * calls adjustHeightToTemp for every ore/soil block, which repeats the same
 * column bio-temperature lookup 17 times. Reuse the first rainfall grid in
 * the second loop and cache the column bio-temperature while keeping every
 * value and floating-point operation identical to TFC+ 0.89.1.
 */
@Mixin(value = TFCChunkProviderGenerate.class, remap = false)
public class MixinTFCChunkProviderGenerateFastHigh {
    @Unique
    private static final ThreadLocal<RainMemo> RAIN = new ThreadLocal<RainMemo>() {
        @Override
        protected RainMemo initialValue() {
            return new RainMemo();
        }
    };

    @Unique
    private static final ThreadLocal<BioMemo> BIO = new ThreadLocal<BioMemo>() {
        @Override
        protected BioMemo initialValue() {
            return new BioMemo();
        }
    };

    private static final class RainMemo {
        final float[] values = new float[256];
        int captureIndex;
        int replayIndex;
    }

    private static final class BioMemo {
        World world;
        int x;
        int z;
        float value;
    }

    @Inject(method = "replaceBlocksForBiomeHigh", at = @At("HEAD"), remap = false)
    private void tfcpfix$resetRainMemo(CallbackInfo ci) {
        RainMemo memo = RAIN.get();
        memo.captureIndex = 0;
        memo.replayIndex = 0;
    }

    @Redirect(
            method = "replaceBlocksForBiomeHigh",
            at = @At(value = "INVOKE",
                    target = "Lcom/dunk/tfc/Core/TFC_Climate;getRainfall(Lnet/minecraft/world/World;III)F",
                    ordinal = 0),
            remap = false,
            require = 1)
    private float tfcpfix$captureRainfall(World world, int x, int y, int z) {
        float value = TFC_Climate.getRainfall(world, x, y, z);
        RainMemo memo = RAIN.get();
        if (memo.captureIndex < memo.values.length) {
            memo.values[memo.captureIndex++] = value;
        }
        return value;
    }

    @Redirect(
            method = "replaceBlocksForBiomeHigh",
            at = @At(value = "INVOKE",
                    target = "Lcom/dunk/tfc/Core/TFC_Climate;getRainfall(Lnet/minecraft/world/World;III)F",
                    ordinal = 1),
            remap = false,
            require = 1)
    private float tfcpfix$replayRainfall(World world, int x, int y, int z) {
        RainMemo memo = RAIN.get();
        if (memo.replayIndex < memo.values.length) {
            return memo.values[memo.replayIndex++];
        }
        return TFC_Climate.getRainfall(world, x, y, z);
    }

    @Redirect(
            method = "replaceBlocksForBiomeHigh",
            at = @At(value = "INVOKE",
                    target = "Lcom/dunk/tfc/Core/TFC_Climate;adjustHeightToTemp(Lnet/minecraft/world/World;IIIF)F"),
            remap = false,
            require = 1)
    private float tfcpfix$adjustHeight(World world, int x, int y, int z, float temp) {
        BioMemo memo = BIO.get();
        if (memo.world != world || memo.x != x || memo.z != z) {
            memo.world = world;
            memo.x = x;
            memo.z = z;
            memo.value = TFC_Climate.getBioTemperature(world, x, z);
        }
        return HeightTemperature.adjust(temp, memo.value, y, HeightTemperature.Y_FACTOR_CACHE);
    }
}
