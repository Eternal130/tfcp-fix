package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Entities.Mobs.EntitySkeletonTFC;
import com.dunk.tfc.api.TFCBlocks;

import net.minecraft.util.MathHelper;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The target blocks skeleton spawns below leaves, leaves2 and thatch. Yew uses
 * leaves3, so the canopy check misses it.
 */
@Mixin(value = EntitySkeletonTFC.class, remap = false)
public class MixinEntitySkeletonCanopySpawn {
    @Inject(
            method = "getCanSpawnHere",
            at = @At("RETURN"),
            cancellable = true,
            remap = true,
            require = 1)
    private void tfcpfix$blockYewCanopySpawn(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()) {
            return;
        }
        EntitySkeletonTFC self = (EntitySkeletonTFC) (Object) this;
        int x = MathHelper.floor_double(self.posX);
        int y = MathHelper.floor_double(self.posY);
        int z = MathHelper.floor_double(self.posZ);
        if (self.worldObj.getBlock(x, y, z) == TFCBlocks.leaves3) {
            cir.setReturnValue(false);
        }
    }
}
