package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Blocks.Devices.BlockBarrel;
import com.dunk.tfc.api.TFCBlocks;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * A large vessel drawn on a firepit renders 0.85 blocks lower than its block
 * position. Dropping it from the block position lets it fall and smash on the
 * ground. Spawn the vessel drop at the drawn height instead, and leave every
 * other barrel and vessel drop at the block position.
 */
@Mixin(value = BlockBarrel.class, remap = false)
public class MixinBlockBarrelDrop {
    @ModifyArg(
            method = "onBlockPreDestroy",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/item/EntityItem;<init>"
                            + "(Lnet/minecraft/world/World;DDDLnet/minecraft/item/ItemStack;)V",
                    remap = true),
            index = 2,
            remap = true,
            require = 2)
    private double tfcpfix$dropAtDrawnHeight(double dropY,
            @Local(index = 1) World world,
            @Local(index = 2) int x,
            @Local(index = 3) int y,
            @Local(index = 4) int z,
            @Local(index = 5) int meta) {
        if ((Block) (Object) this == TFCBlocks.vessel
                && world.getBlock(x, y - 1, z) == TFCBlocks.firepit) {
            return dropY - 0.85D;
        }
        return dropY;
    }
}
