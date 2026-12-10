package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Entities.EntityItemTFC;
import com.dunk.tfc.api.Interfaces.ISmashable;
import com.eternal130.tfcpfix.gameplay.CeramicBucketSmash;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Entity items were fire immune for every {@link ISmashable} item. The bucket
 * Mixins add that interface to the shared wooden/ceramic bucket classes, so
 * wooden buckets would gain immunity too. Only the four bucket classes are
 * gated by canSmash; every other smashable item keeps the blanket immunity.
 */
@Mixin(value = EntityItemTFC.class, remap = false)
public abstract class MixinEntityItemTFC extends EntityItem {
    protected MixinEntityItemTFC() {
        super(null);
    }

    /**
     * Re-evaluates the constructor's fire immunity after the original item
     * check. Non-bucket smashable items stay immune, while the shared bucket
     * classes only stay immune when they can smash.
     */
    @Inject(
            method = "<init>(Lnet/minecraft/world/World;DDDLnet/minecraft/item/ItemStack;)V",
            at = @At("RETURN"),
            remap = false,
            require = 1)
    private void tfcpfix$gateFireImmunity(World world, double x, double y, double z,
            ItemStack stack, CallbackInfo ci) {
        Item item = stack == null ? null : stack.getItem();
        if (item instanceof ISmashable) {
            this.isImmuneToFire = !CeramicBucketSmash.isBucketItem(item)
                    || ((ISmashable) item).canSmash(stack);
        } else {
            this.isImmuneToFire = false;
        }
    }
}
