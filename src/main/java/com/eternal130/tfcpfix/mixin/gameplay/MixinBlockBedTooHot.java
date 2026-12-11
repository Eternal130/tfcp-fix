package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Blocks.Vanilla.BlockBed;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * The straw-hide bed reports a body-temperature discomfort above the normal
 * range with a message key that does not exist. Use the existing too-hot key
 * so the player sees the intended text instead of the raw key.
 */
@Mixin(value = BlockBed.class, remap = false)
public class MixinBlockBedTooHot {
    @ModifyConstant(
            method = "onBlockActivated",
            constant = @Constant(stringValue = "tile.customBed.tooWarm"),
            remap = true,
            require = 1)
    private String tfcpfix$bedTooHot(String key) {
        return "tile.customBed.tooHot";
    }
}
