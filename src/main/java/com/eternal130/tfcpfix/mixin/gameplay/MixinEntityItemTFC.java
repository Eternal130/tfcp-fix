package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Entities.EntityItemTFC;
import com.dunk.tfc.api.Interfaces.ISmashable;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Entity items became fire immune for every {@link ISmashable} item. Wooden
 * buckets share the bucket item classes and are now smashable types too, so
 * only items that would actually break on landing may keep the immunity.
 */
@Mixin(value = EntityItemTFC.class, remap = false)
public abstract class MixinEntityItemTFC extends EntityItem {
    protected MixinEntityItemTFC() {
        super(null);
    }

    /**
     * Re-evaluates the constructor's fire immunity after the original item
     * check, so a wooden bucket is not protected just because its class is
     * smashable.
     */
    @Inject(
            method = "<init>(Lnet/minecraft/world/World;DDDLnet/minecraft/item/ItemStack;)V",
            at = @At("RETURN"),
            remap = false,
            require = 1)
    private void tfcpfix$gateFireImmunity(World world, double x, double y, double z,
            ItemStack stack, CallbackInfo ci) {
        boolean smashable = stack != null && stack.getItem() != null
                && stack.getItem() instanceof ISmashable;
        if (smashable) {
            this.isImmuneToFire = ((ISmashable) stack.getItem()).canSmash(stack);
        } else {
            this.isImmuneToFire = false;
        }
    }
}
