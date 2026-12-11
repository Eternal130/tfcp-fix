package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Food.ItemFoodTFC;
import com.dunk.tfc.TileEntities.TEBarrel;
import com.dunk.tfc.api.Crafting.BarrelFireRecipe;
import com.dunk.tfc.api.Food;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A fire recipe scales its input by weight, but it also accepted food lighter
 * than the recipe's own input. An underweight item then matched a full-weight
 * recipe without carrying enough food for the output, and the barrel drained
 * its liquid for a partial result. Reject such an input before the match can
 * consume anything.
 */
@Mixin(value = BarrelFireRecipe.class, remap = false)
public abstract class MixinBarrelFireRecipeWeight {
    @Shadow(remap = false)
    public abstract ItemStack getInItem();

    @Shadow(remap = false)
    public abstract FluidStack getInFluid();

    @Inject(method = "matches", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void tfcpfix$rejectUnderweightInput(ItemStack item, FluidStack fluid, TEBarrel barrel,
            CallbackInfoReturnable<Boolean> cir) {
        ItemStack recipeItem = getInItem();
        if (item != null && recipeItem != null && fluid != null && getInFluid() != null
                && item.getItem() instanceof ItemFoodTFC
                && recipeItem.getItem() instanceof ItemFoodTFC) {
            float weight = Food.getWeight(item);
            float baseWeight = Food.getWeight(recipeItem);
            if (weight < baseWeight) {
                cir.setReturnValue(false);
            }
        }
    }
}
