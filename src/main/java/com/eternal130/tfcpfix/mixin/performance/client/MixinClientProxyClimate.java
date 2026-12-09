package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.ClientProxy;
import com.eternal130.tfcpfix.client.ClimateColors;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Replaces the proxy's grass and leaf colour multipliers with the shared port
 * that takes the block access separately. Chunk builder workers pass a world
 * slice, so the block lookups must not go through the live world.
 */
@Mixin(value = ClientProxy.class, remap = false)
public abstract class MixinClientProxyClimate {
    @Shadow
    public abstract World getCurrentWorld();

    @Inject(method = "grassColorMultiplier(Lnet/minecraft/world/IBlockAccess;III)I",
            at = @At("HEAD"), cancellable = true)
    private void tfcpfix$grassColorMultiplier(IBlockAccess blocks, int x, int y, int z,
            CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(ClimateColors.grassColorMultiplier(getCurrentWorld(), blocks, x, y, z));
    }

    @Inject(method = "foliageColorMultiplier(Lnet/minecraft/world/IBlockAccess;III)I",
            at = @At("HEAD"), cancellable = true)
    private void tfcpfix$foliageColorMultiplier(IBlockAccess blocks, int x, int y, int z,
            CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(ClimateColors.foliageColorMultiplier(getCurrentWorld(), blocks, x, y, z));
    }
}
