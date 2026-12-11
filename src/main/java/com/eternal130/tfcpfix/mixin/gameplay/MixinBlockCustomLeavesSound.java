package com.eternal130.tfcpfix.mixin.gameplay;

import java.util.Random;

import com.dunk.tfc.Blocks.Vanilla.BlockCustomLeaves;
import com.dunk.tfc.Core.TFC_Time;
import com.eternal130.tfcpfix.core.BranchTicks;

import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * {@code BlockCustomLeaves.updateTick} selects its jungle sound slot with
 * {@code totalTicks % 10 == z % 10}. The signed remainder never matches at
 * negative {@code z}, so those leaves stay silent. Redirect the tick read to a
 * value that opens the gate on the floor-modulo phase while preserving the
 * original periodic timing.
 */
@Mixin(value = BlockCustomLeaves.class, remap = false)
public class MixinBlockCustomLeavesSound {
    @Redirect(
            method = "updateTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/dunk/tfc/Core/TFC_Time;getTotalTicks()J",
                    remap = false),
            remap = true,
            require = 1)
    private static long tfcpfix$leafSoundTick(World world, int x, int y, int z, Random random) {
        return BranchTicks.leafSoundTick(TFC_Time.getTotalTicks(), z);
    }
}
