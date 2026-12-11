package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Containers.ContainerQuern;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Shift-clicking out of the quern merged the stack into slot 3, the first
 * blocked slot. The blocked slot accepted the stack but not the pickup, so the
 * output stayed visible while the same items were also moved onwards, which
 * duplicated the quern result. The player inventory starts at slot 5; start
 * the first merge there so the two blocked and one display-only slots are
 * skipped.
 */
@Mixin(value = ContainerQuern.class, remap = false)
public class MixinContainerQuernShift {
    @ModifyArg(
            method = "transferStackInSlotTFC(Lnet/minecraft/entity/player/EntityPlayer;I)"
                    + "Lnet/minecraft/item/ItemStack;",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/dunk/tfc/Containers/ContainerTFC;"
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
