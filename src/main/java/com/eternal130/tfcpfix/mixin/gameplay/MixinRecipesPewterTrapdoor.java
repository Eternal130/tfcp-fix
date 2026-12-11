package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Core.Recipes;
import com.dunk.tfc.api.TFCItems;

import net.minecraft.item.Item;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * The metal trapdoor table lists nickel twice: the 12th and 13th calls both
 * pass nickel and only the metadata differs. Pewter was never registered, so
 * its sheet made no trapdoor. Replace the item argument of the duplicate
 * nickel call with the pewter sheet, leaving the metadata (12) and every other
 * metal row untouched.
 */
@Mixin(value = Recipes.class, remap = false)
public class MixinRecipesPewterTrapdoor {
    @ModifyArg(
            method = "registerAnvilRecipes",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/dunk/tfc/Core/Recipes;addTrapDoor(Lnet/minecraft/item/Item;I)V",
                    ordinal = 12,
                    remap = false),
            index = 0,
            remap = false,
            require = 1)
    private static Item tfcpfix$pewterTrapdoor(Item sheet) {
        return TFCItems.pewterSheet;
    }
}
