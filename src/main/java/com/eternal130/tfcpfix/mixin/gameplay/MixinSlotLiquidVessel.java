package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Containers.Slots.SlotLiquidVessel;
import com.dunk.tfc.Items.ItemMeltedMetal;
import com.dunk.tfc.Items.Pottery.ItemPotteryMold;
import com.dunk.tfc.Items.Pottery.ItemPotteryMoldBase;
import com.dunk.tfc.api.TFCItems;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

/**
 * The liquid vessel slot used raw damage to decide whether a metal item could
 * take more metal. With the canonical unit arithmetic a cold item one unit
 * short sits at a damage value above the old cutoff, so the slot now compares
 * the stored unit count with the mold capacity instead.
 */
@Mixin(value = SlotLiquidVessel.class, remap = false)
public abstract class MixinSlotLiquidVessel {
    @Shadow(remap = false)
    public boolean solid;

    /**
     * Accepts any partly filled metal item that still has free capacity.
     *
     * @author TFCP Fix
     * @reason A partly filled item was rejected by raw damage even while it
     *         still had free units.
     */
    @Overwrite(remap = true)
    public boolean isItemValid(ItemStack itemstack) {
        return !solid && (itemstack.getItem() instanceof ItemMeltedMetal
                && ((ItemPotteryMoldBase) itemstack.getItem()).getUnits(itemstack)
                        < ((ItemPotteryMoldBase) itemstack.getItem()).getMaxUnits()
                || itemstack.getItem() == TFCItems.ceramicMold && itemstack.getItemDamage() == 1
                || itemstack.getItem() instanceof ItemPotteryMold && itemstack.getItemDamage() > 0);
    }
}
