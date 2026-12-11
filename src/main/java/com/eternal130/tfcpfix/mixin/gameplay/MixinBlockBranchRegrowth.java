package com.eternal130.tfcpfix.mixin.gameplay;

import java.util.Random;

import com.dunk.tfc.Blocks.Flora.BlockBranch;
import com.dunk.tfc.Core.TFC_Time;
import com.eternal130.tfcpfix.core.BranchTicks;

import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * {@code BlockBranch.updateTick} gates its periodic work with
 * {@code totalTicks % 10 == z % 10}. Java keeps the sign of the remainder, so
 * a negative {@code z} never matches its own gate and branches stop growing
 * leaves there. Redirect the tick read to a value whose remainder is always
 * {@code z % 10}, leaving the compiled comparison untouched.
 */
@Mixin(value = BlockBranch.class, remap = false)
public class MixinBlockBranchRegrowth {
    @Redirect(
            method = "updateTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/dunk/tfc/Core/TFC_Time;getTotalTicks()J",
                    remap = false),
            remap = true,
            require = 1)
    private static long tfcpfix$alwaysDue(World world, int x, int y, int z, Random random) {
        return BranchTicks.alwaysDue(TFC_Time.getTotalTicks(), z);
    }
}
