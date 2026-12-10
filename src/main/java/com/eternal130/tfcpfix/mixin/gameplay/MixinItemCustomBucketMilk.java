package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Core.Player.FoodStatsTFC;
import com.dunk.tfc.Core.TFC_Core;
import com.dunk.tfc.Items.ItemTerra;
import com.dunk.tfc.Items.Tools.ItemCustomBucketMilk;
import com.dunk.tfc.api.Food;
import com.dunk.tfc.api.Interfaces.IFood;
import com.dunk.tfc.api.Interfaces.ISmashable;
import com.dunk.tfc.api.TFCItems;
import com.eternal130.tfcpfix.gameplay.CeramicBucketSmash;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * Adds the landing-smash contract to the milk bucket and keeps old milk
 * buckets drinkable. A bucket saved before milk carried freshness has no food
 * tag, so eating it first fills in the default twenty-ounce tag.
 */
@Mixin(value = ItemCustomBucketMilk.class, remap = false)
public abstract class MixinItemCustomBucketMilk extends ItemTerra implements ISmashable {
    protected MixinItemCustomBucketMilk() {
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
     * Fills in the default milk freshness for a bucket saved without its food
     * tag, restores hunger and water like the original method, and returns the
     * empty ceramic bucket at damage 0 so it stacks with other empty buckets.
     *
     * @author TFCP Fix
     * @reason Old milk buckets have no food tag and the old empty bucket was
     *         created at damage 1, which no longer stacks.
     */
    @Overwrite(remap = true)
    public ItemStack onEaten(ItemStack is, World world, EntityPlayer player) {
        if (!is.hasTagCompound() || !is.getTagCompound().hasKey(Food.WEIGHT_TAG)) {
            is = ItemCustomBucketMilk.createTag(is, 20f);
        }

        FoodStatsTFC foodstats = TFC_Core.getPlayerFoodStats(player);
        if (!world.isRemote && foodstats.needFood()) {
            world.playSoundAtEntity(player, "random.burp", 0.5F, world.rand.nextFloat() * 0.1F + 0.9F);

            if (is.hasTagCompound()) {
                float tasteFactor = foodstats.getTasteFactor(is);
                foodstats.addNutrition(((IFood) is.getItem()).getFoodGroup(), 20 * tasteFactor);
            }

            foodstats.restoreWater(player, 16000);
            TFC_Core.setPlayerFoodStats(player, foodstats);

            is = this == TFCItems.woodenBucketMilk
                    ? new ItemStack(TFCItems.woodenBucketEmpty)
                    : new ItemStack(TFCItems.clayBucketEmpty);
            is.stackTagCompound = null;
        }
        return is;
    }
}
