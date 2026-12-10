package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.TileEntities.TEBarrel;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidContainerItem;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * {@code TEBarrel.addLiquid(FluidStack)} consumes the part of the container's
 * fluid that fits and rewrites the stack amount to the leftover. The barrel
 * then drained a fixed capacity from the container, so a partly filled barrel
 * removed the whole lamp load even though it accepted only a few units. The
 * amount before the add is captured and the drain uses the difference to the
 * leftover, at both the container-slot path and the barrel update path.
 */
@Mixin(value = TEBarrel.class, remap = false)
public class MixinTEBarrelDrain {
    // In 0.89.1 addLiquid(ItemStack) calls addLiquid(FluidStack) twice: the
    // filled-container branch first and the IFluidContainerItem branch second.
    // Slot 2 is isfs in the fluid-item call, so capture only that call.
    @Inject(
            method = "addLiquid(Lnet/minecraft/item/ItemStack;)Lnet/minecraft/item/ItemStack;",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/dunk/tfc/TileEntities/TEBarrel;addLiquid(Lnet/minecraftforge/fluids/FluidStack;)Z",
                    ordinal = 1,
                    remap = false),
            remap = false)
    private void tfcpfix$captureContainerAmount(CallbackInfoReturnable<ItemStack> ci,
            @Local(index = 2) FluidStack isfs,
            @Share("drainAmount") LocalIntRef amount) {
        amount.set(isfs.amount);
    }

    // The only IFluidContainerItem.drain in addLiquid(ItemStack). isfs (slot 2)
    // is the same stack addLiquid rewrote to the leftover amount.
    @Redirect(
            method = "addLiquid(Lnet/minecraft/item/ItemStack;)Lnet/minecraft/item/ItemStack;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraftforge/fluids/IFluidContainerItem;drain(Lnet/minecraft/item/ItemStack;IZ)Lnet/minecraftforge/fluids/FluidStack;",
                    remap = false),
            remap = false)
    private static FluidStack tfcpfix$drainContainerActual(IFluidContainerItem item,
            ItemStack is, int requested, boolean doDrain,
            @Local(index = 2) FluidStack isfs,
            @Share("drainAmount") LocalIntRef sharedAmount) {
        int amount = sharedAmount.get();
        return item.drain(is, amount - isfs.amount, doDrain);
    }

    // updateEntity also calls addLiquid(FluidStack) twice in MODE_IN. Ordinal 0
    // is the IFluidContainerItem branch, where slot 6 is isfs; ordinal 1 is the
    // separate FluidContainerRegistry filled-container path and is not drained
    // here. The later MODE_OUT branch calls fill, which this addLiquid
    // descriptor cannot match.
    @Inject(
            method = "updateEntity",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/dunk/tfc/TileEntities/TEBarrel;addLiquid(Lnet/minecraftforge/fluids/FluidStack;)Z",
                    ordinal = 0,
                    remap = false),
            remap = true)
    private void tfcpfix$captureUpdateAmount(CallbackInfo ci,
            @Local(index = 6) FluidStack isfs,
            @Share("drainAmount") LocalIntRef amount) {
        amount.set(isfs.amount);
    }

    // The only IFluidContainerItem.drain in updateEntity; slot 6 is isfs.
    @Redirect(
            method = "updateEntity",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraftforge/fluids/IFluidContainerItem;drain(Lnet/minecraft/item/ItemStack;IZ)Lnet/minecraftforge/fluids/FluidStack;",
                    remap = false),
            remap = true)
    private static FluidStack tfcpfix$drainUpdateActual(IFluidContainerItem item,
            ItemStack container, int requested, boolean doDrain,
            @Local(index = 6) FluidStack isfs,
            @Share("drainAmount") LocalIntRef sharedAmount) {
        int amount = sharedAmount.get();
        return item.drain(container, amount - isfs.amount, doDrain);
    }
}
