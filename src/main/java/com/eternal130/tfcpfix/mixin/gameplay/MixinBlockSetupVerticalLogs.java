package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.BlockSetup;
import com.dunk.tfc.api.TFCBlocks;

import net.minecraft.init.Blocks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The fire table registers the horizontal stacked logs and the vertical wood
 * logs, but it skips the three vertical stacked log blocks. Add them after the
 * normal table so vertical log piles burn like the rest of the pile.
 */
@Mixin(value = BlockSetup.class, remap = false)
public class MixinBlockSetupVerticalLogs {
    @Inject(method = "setupFire", at = @At("RETURN"), remap = false, require = 1)
    private static void tfcpfix$addVerticalLogFireInfo(CallbackInfo ci) {
        Blocks.fire.setFireInfo(TFCBlocks.stackedWoodVert, 5, 5);
        Blocks.fire.setFireInfo(TFCBlocks.stackedWoodVert2, 5, 5);
        Blocks.fire.setFireInfo(TFCBlocks.stackedWoodVert3, 5, 5);
    }
}
