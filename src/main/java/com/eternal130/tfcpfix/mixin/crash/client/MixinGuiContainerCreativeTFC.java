package com.eternal130.tfcpfix.mixin.crash.client;

import com.dunk.tfc.GUI.GuiContainerCreativeTFC;
import com.dunk.tfc.TerraFirmaCraft;
import com.eternal130.tfcpfix.network.CreativeInventoryClickPacket;
import net.minecraft.inventory.Slot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * TFC's creative player-inventory tab performs its slot click locally and only
 * sends the extra-equipment array afterwards. The server therefore never sees
 * the matching main-inventory change; after a shift-click equip the item stays
 * in the server's main inventory and comes back on the next sync. Replay the
 * same click on the server before the existing extra-equipment packet is sent.
 */
@Mixin(value = GuiContainerCreativeTFC.class, remap = false)
public class MixinGuiContainerCreativeTFC {
    private static final boolean SOURCE_HAS_FIX = tfcpfix$sourceHasFix();

    private static boolean tfcpfix$sourceHasFix() {
        try {
            // Presence is enough; do not read the static field here because
            // this probe runs while the target class is being initialized.
            GuiContainerCreativeTFC.class.getDeclaredField("TFC_FIX_CREATIVE_CLOTHING_SYNC");
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Inject(method = "handleMouseClick", remap = true,
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/inventory/Container;slotClick(IIILnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;",
                    ordinal = 0, remap = true))
    private void tfcpfix$syncCreativeClothingClick(Slot par1Slot, int par2, int par3, int par4,
                                                   CallbackInfo ci) {
        // Only shift-clicks equip/unequip through the container transfer. The
        // fixed TFC build marks itself and sends the same click.
        if (SOURCE_HAS_FIX || par4 != 1 || par1Slot == null) {
            return;
        }
        // SlotCreativeInventoryTFC wraps the player-container slot and stores
        // the player-container index as Slot.getSlotIndex().
        TerraFirmaCraft.PACKET_PIPELINE.sendToServer(
                new CreativeInventoryClickPacket(par1Slot.getSlotIndex(), par3, par4));
    }
}
