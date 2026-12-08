package com.eternal130.tfcpfix.mixin.crash;

import com.dunk.tfc.Core.TFC_Core;
import com.eternal130.tfcpfix.compat.RailcraftCompat;
import net.minecraft.block.Block;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * TFC+'s charcoal pit cover test rejects blocks that are not solid covers. A
 * Railcraft hidden heat block fills a fire position without being a solid
 * cover, so accept it before the normal checks run.
 */
@Mixin(value = TFC_Core.class, remap = false)
public class MixinTFC_Core {
    /**
     * Accepts Railcraft heat blocks as charcoal pit covers.
     *
     * @author TFCP Fix
     * @reason A hidden heat block occupies a fire position but fails the solid
     *         cover checks, which would queue it for replacement.
     */
    @Inject(method = "isValidCharcoalPitCover", at = @At("HEAD"), cancellable = true)
    private static void tfcpfix$acceptHiddenHeatBlock(Block block, CallbackInfoReturnable<Boolean> cir) {
        if (RailcraftCompat.isHiddenHeatBlock(block)) {
            cir.setReturnValue(true);
        }
    }
}
