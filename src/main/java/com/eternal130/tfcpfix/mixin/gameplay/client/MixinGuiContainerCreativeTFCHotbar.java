package com.eternal130.tfcpfix.mixin.gameplay.client;

import com.dunk.tfc.GUI.GuiContainerCreativeTFC;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.inventory.Slot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The creative inventory player tab reuses the player's container slots and
 * repositions them for its own layout. The five hidden crafting slots (45-49)
 * fall through to the generic branch and are placed on top of hotbar slots
 * 36-40, covering their highlight and tooltip. Move those five slots offscreen
 * just like the 2x2 crafting grid.
 */
@Mixin(value = GuiContainerCreativeTFC.class, remap = false)
public class MixinGuiContainerCreativeTFCHotbar {
    @Shadow
    private static int selectedTabIndex;

    @Inject(method = "setCurrentCreativeTab", at = @At("RETURN"))
    private void tfcpfix$hideHiddenCraftingSlots(CallbackInfo ci) {
        if (selectedTabIndex != CreativeTabs.tabInventory.getTabIndex()) {
            return;
        }
        java.util.List slots = ((GuiContainer) (Object) this).inventorySlots.inventorySlots;
        for (int i = 45; i < 50 && i < slots.size(); i++) {
            Slot slot = (Slot) slots.get(i);
            slot.xDisplayPosition = -2000;
            slot.yDisplayPosition = -2000;
        }
    }
}
