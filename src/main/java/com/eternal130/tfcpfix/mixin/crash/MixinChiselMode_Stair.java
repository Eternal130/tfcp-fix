package com.eternal130.tfcpfix.mixin.crash;

import com.dunk.tfc.TileEntities.TEPartial;
import com.dunk.tfc.Tools.ChiselMode_Stair;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The stair chisel mode casts the position's tile entity to {@code TEPartial}
 * when it converts a block into a stair and when it reuses a stair. A saved
 * position can hold another tile entity, and a blocked conversion can leave
 * one behind, so both casts need a type check.
 */
@Mixin(value = ChiselMode_Stair.class, remap = false)
public class MixinChiselMode_Stair {
    /**
     * Guards the cast after the block has been converted to a stair.
     */
    @Inject(
            method = "onUsedHandler",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;getTileEntity(III)Lnet/minecraft/tileentity/TileEntity;",
                    ordinal = 0,
                    remap = true),
            cancellable = true)
    private void tfcpfix$guardConvertedStair(World world, EntityPlayer player, int x, int y, int z, Block id,
            int meta, int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
        if (!(world.getTileEntity(x, y, z) instanceof TEPartial)) {
            cir.setReturnValue(false);
        }
    }

    /**
     * Guards the cast when the click target is already a stair.
     */
    @Inject(
            method = "onUsedHandler",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;getTileEntity(III)Lnet/minecraft/tileentity/TileEntity;",
                    ordinal = 1,
                    remap = true),
            cancellable = true)
    private void tfcpfix$guardExistingStair(World world, EntityPlayer player, int x, int y, int z, Block id,
            int meta, int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
        if (!(world.getTileEntity(x, y, z) instanceof TEPartial)) {
            cir.setReturnValue(false);
        }
    }
}
