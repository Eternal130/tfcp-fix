package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Core.TFC_Core;
import com.dunk.tfc.api.Enums.EnumFuelMaterial;
import com.dunk.tfc.api.TFCBlocks;
import com.dunk.tfc.api.TFCItems;
import com.eternal130.tfcpfix.core.WoodFuel;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * TFC's original fuel lookup assigned the wood table by hand and returned ash
 * for wood index zero. That index is oak, so oak logs got the ash profile and
 * the newer trees had no profile at all. The explicit branches stay the same;
 * logs now use the shared wood table.
 */
@Mixin(value = TFC_Core.class, remap = false)
public class MixinTFC_CoreFuel {
    /**
     * @author TFCP Fix
     * @reason Resolve log fuel materials through the shared wood table.
     */
    @Overwrite(remap = false)
    public static EnumFuelMaterial getFuelMaterial(ItemStack is) {
        if (is.getItem() == TFCItems.stick) {
            return EnumFuelMaterial.STICK;
        }
        if (is.getItem() == TFCItems.stickBundle) {
            return EnumFuelMaterial.STICKBUNDLE;
        }
        if (is.getItem() == Item.getItemFromBlock(TFCBlocks.peat)) {
            return EnumFuelMaterial.PEAT;
        }
        if (is.getItem() == TFCItems.coal && is.getItemDamage() == 0) {
            return EnumFuelMaterial.COAL;
        }
        if (is.getItem() == TFCItems.coal && is.getItemDamage() == 1) {
            return EnumFuelMaterial.CHARCOAL;
        }
        return WoodFuel.forWood(is.getItemDamage() / 2);
    }
}
