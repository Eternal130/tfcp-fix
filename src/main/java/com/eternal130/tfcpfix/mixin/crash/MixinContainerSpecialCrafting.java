package com.eternal130.tfcpfix.mixin.crash;

import com.dunk.tfc.Containers.ContainerSpecialCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The special crafting container compares the player's
 * {@code specialCraftingType} against flat clay and flat straw whenever the
 * crafting matrix changes. The field can be null, which threw a null pointer
 * exception before the comparison. Returning null for a missing stack makes
 * both comparisons false, so the method falls through to its normal
 * piece-removed handling, matching the reference null check.
 */
@Mixin(value = ContainerSpecialCrafting.class, remap = false)
public class MixinContainerSpecialCrafting {
    @Redirect(
            method = "onCraftMatrixChanged",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/item/ItemStack;getItem()Lnet/minecraft/item/Item;",
                    ordinal = 1,
                    remap = true),
            remap = true)
    private Item tfcpfix$nullSafeClayType(ItemStack specialCraftingType) {
        return specialCraftingType == null ? null : specialCraftingType.getItem();
    }

    @Redirect(
            method = "onCraftMatrixChanged",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/item/ItemStack;getItem()Lnet/minecraft/item/Item;",
                    ordinal = 2,
                    remap = true),
            remap = true)
    private Item tfcpfix$nullSafeStrawType(ItemStack specialCraftingType) {
        return specialCraftingType == null ? null : specialCraftingType.getItem();
    }
}
