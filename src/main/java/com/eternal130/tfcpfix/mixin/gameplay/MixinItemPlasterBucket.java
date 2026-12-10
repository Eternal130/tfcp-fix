package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Items.ItemTerra;
import com.dunk.tfc.Items.Tools.ItemPlasterBucket;
import com.dunk.tfc.api.Interfaces.ISmashable;
import com.eternal130.tfcpfix.gameplay.CeramicBucketSmash;

import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;

/** Adds the landing-smash contract to the plaster and gypsum ceramic buckets. */
@Mixin(value = ItemPlasterBucket.class, remap = false)
public abstract class MixinItemPlasterBucket extends ItemTerra implements ISmashable {
    protected MixinItemPlasterBucket() {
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
