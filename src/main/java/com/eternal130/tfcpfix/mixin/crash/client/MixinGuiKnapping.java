package com.eternal130.tfcpfix.mixin.crash.client;

import com.dunk.tfc.GUI.GuiKnapping;
import com.dunk.tfc.api.TFCItems;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * When the knapping GUI is re-initialized, the reload branch reads the item in
 * the player's {@code specialCraftingType}. That field can be null, which threw
 * a null pointer exception from {@code ItemStack.getItem()} before the GUI
 * could open. A missing stack is treated as flat clay here, which skips the
 * reload-only reset in the same way the original condition does for flat clay.
 */
@Mixin(value = GuiKnapping.class, remap = false)
public class MixinGuiKnapping {
    @Redirect(
            method = "initGui",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/item/ItemStack;getItem()Lnet/minecraft/item/Item;",
                    ordinal = 0,
                    remap = true),
            remap = true)
    private Item tfcpfix$skipReloadWhenTypeMissing(ItemStack specialCraftingType) {
        if (specialCraftingType == null) {
            return TFCItems.flatClay;
        }
        return specialCraftingType.getItem();
    }
}
