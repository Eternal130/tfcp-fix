package com.eternal130.tfcpfix.mixin.crash;

import com.dunk.tfc.Food.ItemFoodTFC;
import com.dunk.tfc.TileEntities.TEFoodPrep;
import com.dunk.tfc.api.Food;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A food ingredient can decay to zero weight while it still sits in a food
 * preparation slot, and other stacks can arrive with a non-positive size.
 * Those invalid stacks stay in the inventory and block the slot: meal
 * creation keeps consuming a container from them, which duplicates bowls.
 * Clear invalid contents after the normal tick.
 */
@Mixin(value = TEFoodPrep.class, remap = false)
public abstract class MixinTEFoodPrep {
    @Shadow
    public ItemStack[] storage;

    /**
     * Removes empty food and non-positive stacks from the food preparation
     * inventory.
     *
     * @author TFCP Fix
     * @reason Invalid contents block their slot and duplicate containers when
     *         a meal is created.
     */
    @Inject(method = "updateEntity", at = @At("TAIL"), remap = true)
    private void tfcpfix$clearInvalidContents(CallbackInfo ci) {
        if (storage == null) {
            return;
        }
        for (int i = 0; i < storage.length; i++) {
            ItemStack stack = storage[i];
            if (stack == null) {
                continue;
            }
            if (stack.getItem() instanceof ItemFoodTFC) {
                float weight = Food.getWeight(stack);
                if (weight <= 0 || weight <= Food.getDecay(stack)) {
                    storage[i] = null;
                }
            } else if (stack.stackSize <= 0) {
                storage[i] = null;
            }
        }
    }
}
