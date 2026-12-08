package com.eternal130.tfcpfix.mixin.crash;

import com.dunk.tfc.TileEntities.TEPartial;
import com.dunk.tfc.Tools.ChiselMode_Slab;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The slab chisel mode casts the position's tile entity to {@code TEPartial}
 * when it converts a block into a slab and when it reuses a slab. A saved
 * position can hold another tile entity, and a blocked conversion can leave
 * one behind, so both casts need a type check.
 */
@Mixin(value = ChiselMode_Slab.class, remap = false)
public class MixinChiselMode_Slab {
    /**
     * Guards the cast after the block has been converted to a slab.
     */
    @Inject(
            method = "onUsedHandler",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;getTileEntity(III)Lnet/minecraft/tileentity/TileEntity;",
                    ordinal = 0,
                    remap = true),
            cancellable = true)
    private void tfcpfix$guardConvertedSlab(World world, EntityPlayer player, int x, int y, int z, Block id,
            int meta, int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
        if (!(world.getTileEntity(x, y, z) instanceof TEPartial)) {
            cir.setReturnValue(false);
        }
    }

    /**
     * Guards the cast when the click target is already a slab.
     */
    @Inject(
            method = "onUsedHandler",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;getTileEntity(III)Lnet/minecraft/tileentity/TileEntity;",
                    ordinal = 1,
                    remap = true),
            cancellable = true)
    private void tfcpfix$guardExistingSlab(World world, EntityPlayer player, int x, int y, int z, Block id,
            int meta, int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
        if (!(world.getTileEntity(x, y, z) instanceof TEPartial)) {
            cir.setReturnValue(false);
        }
    }
}
