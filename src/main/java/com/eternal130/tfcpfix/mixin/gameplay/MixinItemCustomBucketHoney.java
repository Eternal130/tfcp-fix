package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Items.ItemTerra;
import com.dunk.tfc.Items.Tools.ItemCustomBucketHoney;
import com.dunk.tfc.api.Interfaces.ISmashable;
import com.eternal130.tfcpfix.gameplay.CeramicBucketSmash;

import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;

/** Adds the landing-smash contract to the ceramic honey bucket. */
@Mixin(value = ItemCustomBucketHoney.class, remap = false)
public abstract class MixinItemCustomBucketHoney extends ItemTerra implements ISmashable {
    protected MixinItemCustomBucketHoney() {
        super();
    }

    @Override
    public boolean canSmash(ItemStack item) {
        return CeramicBucketSmash.canSmash(item);
    }

    @Override
    public void onSmashed(ItemStack stack, World world, double x, double y, double z) {
        CeramicBucketSmash.onSmashed(stack, world, x, y, z);
    }

    @Override
    public void smashAnimate(World world, double x, double y, double z) {
        CeramicBucketSmash.smashAnimate(world, x, y, z);
    }
}
