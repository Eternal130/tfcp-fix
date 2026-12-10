package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Core.Recipes;
import com.dunk.tfc.Items.ItemClothingPiece.ClothingEnum;
import com.dunk.tfc.api.TFCItems;

import net.minecraft.item.Item;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Corrects three data errors in the no-arg clothing registration. The boots
 * material array lists bear fur before wolf fur while the item array lists the
 * wolf boots first, so the two materials are swapped back; the sleeveless
 * shirt pieces resolve their damage value through the short-sleeve item
 * instead of the shirt body; and the repair-patch row consumes cotton shorts
 * instead of cotton cloth. The surrounding sections already pair each item
 * with its own material, so only these reads are redirected. Ordinals were
 * confirmed against the 0.89.1 bytecode: the boots entries are the second
 * bear/wolf fur reads, the sleeveless receivers are the fifth and sixth
 * short-sleeve reads, and the patch entry is the second cotton-shorts read.
 */
@Mixin(value = Recipes.class, remap = false)
public class MixinRecipesClothingRecipes {
    @Redirect(method = "registerClothingRecipes()V", at = @At(value = "FIELD",
            target = "Lcom/dunk/tfc/Items/ItemClothingPiece$ClothingEnum;BEARFUR:Lcom/dunk/tfc/Items/ItemClothingPiece$ClothingEnum;",
            opcode = Opcodes.GETSTATIC, ordinal = 1, remap = false),
            require = 1, remap = false)
    private static ClothingEnum tfcpfix$bootsBearFurToWolfFur() {
        return ClothingEnum.WOLFFUR;
    }

    @Redirect(method = "registerClothingRecipes()V", at = @At(value = "FIELD",
            target = "Lcom/dunk/tfc/Items/ItemClothingPiece$ClothingEnum;WOLFFUR:Lcom/dunk/tfc/Items/ItemClothingPiece$ClothingEnum;",
            opcode = Opcodes.GETSTATIC, ordinal = 1, remap = false),
            require = 1, remap = false)
    private static ClothingEnum tfcpfix$bootsWolfFurToBearFur() {
        return ClothingEnum.BEARFUR;
    }

    @Redirect(method = "registerClothingRecipes()V", at = @At(value = "FIELD",
            target = "Lcom/dunk/tfc/api/TFCItems;shortShirtSleeves:Lnet/minecraft/item/Item;",
            opcode = Opcodes.GETSTATIC, ordinal = 4, remap = false),
            require = 1, remap = false)
    private static Item tfcpfix$sleevelessFirstPieceToShirtBody() {
        return TFCItems.shirtBody;
    }

    @Redirect(method = "registerClothingRecipes()V", at = @At(value = "FIELD",
            target = "Lcom/dunk/tfc/api/TFCItems;shortShirtSleeves:Lnet/minecraft/item/Item;",
            opcode = Opcodes.GETSTATIC, ordinal = 5, remap = false),
            require = 1, remap = false)
    private static Item tfcpfix$sleevelessSecondPieceToShirtBody() {
        return TFCItems.shirtBody;
    }

    @Redirect(method = "registerClothingRecipes()V", at = @At(value = "FIELD",
            target = "Lcom/dunk/tfc/api/TFCItems;cottonShorts:Lnet/minecraft/item/Item;",
            opcode = Opcodes.GETSTATIC, ordinal = 1, remap = false),
            require = 1, remap = false)
    private static Item tfcpfix$patchCottonShortsToCloth() {
        return TFCItems.cottonCloth;
    }
}
