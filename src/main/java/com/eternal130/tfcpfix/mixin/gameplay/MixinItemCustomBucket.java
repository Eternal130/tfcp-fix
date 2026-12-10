package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Items.ItemTerra;
import com.dunk.tfc.Items.Tools.ItemCustomBucket;
import com.dunk.tfc.api.Interfaces.ISmashable;
import com.eternal130.tfcpfix.gameplay.CeramicBucketSmash;

import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;

/**
 * Adds the landing-smash contract to the shared bucket class used by both the
 * ceramic and the wooden bucket families. The shared helper whitelists the
 * fired clay buckets, so wooden buckets still do not smash.
 */
@Mixin(value = ItemCustomBucket.class, remap = false)
public abstract class MixinItemCustomBucket extends ItemTerra implements ISmashable {
    protected MixinItemCustomBucket() {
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

    /**
     * Normalizes the legacy damage-1 empty bucket to the damage-0 row so old
     * and new empty buckets stack again. ItemTerra inherits the vanilla update
     * hook, so this plain override is remapped with the class hierarchy.
     */
    @Override
    public void onUpdate(ItemStack is, World world, Entity entity, int slot, boolean selected) {
        if (CeramicBucketSmash.canSmash(is) && is.getItemDamage() != 0) {
            is.setItemDamage(0);
        }
    }
}
