package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Core.Recipes;
import com.dunk.tfc.api.Crafting.CraftingManagerTFC;
import com.dunk.tfc.api.Crafting.ShapedRecipesTFC;
import com.dunk.tfc.api.TFCItems;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Restores the missing leather scrap entries and drops the duplicate bag
 * pattern. Sleeves, bags, quivers and saddles were absent from the scrap
 * table, so cutting them returned no leather at all. Separately, the vertical
 * bag pattern is identical to the middle boot-sole pattern, and boot soles
 * register first, so the duplicate never reaches a bag. The dead pattern is
 * skipped and the horizontal one remains craftable.
 */
@Mixin(value = Recipes.class, remap = false)
public class MixinRecipesLeatherScraps {
    /**
     * Adds the four missing pieces after the scrap table is populated. The
     * public registration keeps the amounts paired with the items.
     */
    @Inject(method = "registerKnapPatternNames()V", at = @At("TAIL"), remap = false, require = 1)
    private static void tfcpfix$registerMissingScraps(CallbackInfo ci) {
        Recipes.registerClothingScrap(TFCItems.shortShirtSleeves, 2);
        Recipes.registerClothingScrap(TFCItems.bagPiece, 4);
        Recipes.registerClothingScrap(TFCItems.quiverPiece, 5);
        Recipes.registerClothingScrap(TFCItems.saddlePiece, 6);
    }

    /**
     * Filters the bag registrations. Only the vertical pattern with a
     * {@code bagPiece} output (hide and leather variants) is dropped; every
     * other recipe is registered through the original manager.
     */
    @Redirect(
            method = "registerToolRecipes()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/dunk/tfc/api/Crafting/CraftingManagerTFC;addRecipe(Lnet/minecraft/item/ItemStack;[Ljava/lang/Object;)Lcom/dunk/tfc/api/Crafting/ShapedRecipesTFC;",
                    remap = false),
            require = 2,
            remap = false)
    private static ShapedRecipesTFC tfcpfix$skipVerticalBagPattern(CraftingManagerTFC manager, ItemStack output,
            Object[] recipe) {
        if (tfcpfix$isVerticalBagPattern(output, recipe)) {
            return null;
        }
        return manager.addRecipe(output, recipe);
    }

    @Unique
    private static boolean tfcpfix$isVerticalBagPattern(ItemStack output, Object[] recipe) {
        if (output == null || output.getItem() != TFCItems.bagPiece) {
            return false;
        }
        int damage = output.getItemDamage();
        if (damage != 0 && damage != 1) {
            return false;
        }
        return recipe != null
                && "## ##".equals(recipe[1])
                && "## ##".equals(recipe[2])
                && "## ##".equals(recipe[3]);
    }
}
