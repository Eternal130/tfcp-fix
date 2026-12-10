package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Core.Recipes;
import com.dunk.tfc.api.Crafting.KilnCraftingManager;
import com.dunk.tfc.api.Crafting.KilnRecipe;
import com.dunk.tfc.api.TFCItems;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The kiln recipe for a fired bucket used to produce the empty ceramic bucket
 * at damage 1. Normalize the result to damage 0 when the recipes are
 * registered, so new buckets stack with the empty bucket row.
 */
@Mixin(value = Recipes.class, remap = false)
public class MixinRecipesKilnBucket {
    @Redirect(
            method = "registerKilnRecipes",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/dunk/tfc/api/Crafting/KilnCraftingManager;addRecipe(Lcom/dunk/tfc/api/Crafting/KilnRecipe;)V",
                    remap = false),
            remap = false)
    private static void tfcpfix$zeroFiredBucketMeta(KilnCraftingManager manager, KilnRecipe recipe) {
        if (recipe != null && recipe.result != null
                && recipe.result.getItem() == TFCItems.clayBucketEmpty) {
            recipe.result.setItemDamage(0);
        }
        manager.addRecipe(recipe);
    }
}
