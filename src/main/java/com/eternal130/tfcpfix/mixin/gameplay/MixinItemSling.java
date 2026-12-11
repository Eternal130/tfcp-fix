package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Items.ItemTerra;
import com.dunk.tfc.Items.Tools.ItemSling;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The sling inherits the shared terra-item stacking rule, so a sling stacks
 * even though it is a single-use tool. Turning stacking off keeps each sling on
 * its own slot. The sling also damaged itself to zero on the last shot and left
 * the broken stack in the held slot; clear that slot once the item is gone.
 */
@Mixin(value = ItemSling.class, remap = false)
public abstract class MixinItemSling extends ItemTerra {
    protected MixinItemSling() {
        super();
    }

    /**
     * Keeps slings out of the shared size/weight stacking path.
     */
    @Override
    public boolean canStack() {
        return false;
    }

    /**
     * Drops the held sling after the final shot breaks it.
     */
    @Inject(
            method = "onPlayerStoppedUsing",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/item/ItemStack;damageItem(ILnet/minecraft/entity/EntityLivingBase;)V",
                    shift = At.Shift.AFTER),
            remap = true,
            require = 1)
    private void tfcpfix$clearBrokenSling(ItemStack is, World world, EntityPlayer player,
            int useRemaining, CallbackInfo ci) {
        if (is.stackSize <= 0 && player.getHeldItem() == is) {
            player.destroyCurrentEquippedItem();
        }
    }
}
