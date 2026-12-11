package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Core.Recipes;
import com.dunk.tfc.api.TFCItems;
import com.llamalad7.mixinextras.sugar.Local;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.crafting.IRecipe;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The food loop gives every food item a knife recipe that turns it into its
 * own tagged form so the food weight can be halved. The raw (chicken) egg and
 * the cooked egg are not food items in that sense: the recipe would replace
 * the egg with an egg tagged as raw food, which the game then refuses to use.
 * Skip only those two egg items and keep every other knife recipe in place.
 */
@Mixin(value = Recipes.class, remap = false)
public class MixinRecipesKnifeEgg {
    @Redirect(
            method = "registerFoodRecipes()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcpw/mods/fml/common/registry/GameRegistry;"
                            + "addRecipe(Lnet/minecraft/item/crafting/IRecipe;)V",
                    remap = true),
            remap = false,
            require = 1)
    private static void tfcpfix$skipEggKnifeRecipe(IRecipe recipe, @Local(name = "i") Item i) {
        if (i != TFCItems.egg && i != TFCItems.eggCooked) {
            GameRegistry.addRecipe(recipe);
        }
    }
}
