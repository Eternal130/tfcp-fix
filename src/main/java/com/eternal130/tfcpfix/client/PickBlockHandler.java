package com.eternal130.tfcpfix.client;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.ForgeHooks;

/**
 * Replacement for the creative middle-click pick-block handling in
 * {@code Minecraft}. The vanilla handler computes the destination container
 * slot as {@code inventorySlots.size() - 9 + currentItem}. TerraFirmaCraft+
 * appends extra slots to the player container, so that expression no longer
 * points at the hotbar. Slot 36 is the first hotbar slot in both the vanilla
 * container and the TFC+ container, and the extra slots are appended after the
 * hotbar, so the fixed offset is correct.
 */
@SideOnly(Side.CLIENT)
public final class PickBlockHandler {
    private PickBlockHandler() {
    }

    public static void handle(Minecraft mc) {
        if (mc.objectMouseOver != null) {
            boolean isCreativeMode = mc.thePlayer.capabilities.isCreativeMode;

            if (!ForgeHooks.onPickBlock(mc.objectMouseOver, mc.thePlayer, mc.theWorld)) {
                return;
            }

            if (isCreativeMode) {
                int slotIndex = 36 + mc.thePlayer.inventory.currentItem;
                mc.playerController.sendSlotPacket(
                        mc.thePlayer.inventory.getStackInSlot(mc.thePlayer.inventory.currentItem),
                        slotIndex);
            }
        }
    }
}
