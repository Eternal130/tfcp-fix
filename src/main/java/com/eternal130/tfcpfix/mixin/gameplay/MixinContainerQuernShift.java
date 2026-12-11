package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Containers.ContainerQuern;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Shift-clicking out of the quern merged the stack from slot 3, a
 * {@code SlotBlocked}, and could then reach slot 4, a {@code SlotForShowOnly};
 * neither belongs to the player inventory. Slot 1 is the other blocked slot
 * and was already below the old start. The player inventory starts at slot 5,
 * so start the first merge there and skip both non-player slots. Starting at
 * the wrong slot duplicated the quern output.
 */
@Mixin(value = ContainerQuern.class, remap = false)
public class MixinContainerQuernShift {
    @ModifyArg(
            method = "transferStackInSlotTFC(Lnet/minecraft/entity/player/EntityPlayer;I)"
                    + "Lnet/minecraft/item/ItemStack;",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/dunk/tfc/Containers/ContainerQuern;"
                            + "mergeItemStack(Lnet/minecraft/item/ItemStack;IIZ)Z",
                    ordinal = 0,
                    remap = true),
            index = 1,
            remap = false,
            require = 1)
    private int tfcpfix$skipBlockedSlots(int start) {
        return 5;
    }
}
