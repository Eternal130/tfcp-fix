package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Core.TFC_Core;
import com.dunk.tfc.Items.Pottery.ItemPotteryMold;
import com.dunk.tfc.Items.Pottery.ItemPotterySheetMold;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * The sheet mold used to move its own damage by a hidden five-step row to
 * decide whether the sheet can be taken out. That duplicated and contradicted
 * the base mold's hot/cold shift. The base class now owns the shift, and the
 * sheet readout and metal return use the base unit count.
 */
@Mixin(value = ItemPotterySheetMold.class, remap = false)
public abstract class MixinItemPotterySheetMold extends ItemPotteryMold {
    protected MixinItemPotterySheetMold() {
        super();
    }

    /**
     * Leaves the hot/cold damage shift to the base mold class.
     *
     * @author TFCP Fix
     * @reason The subclass row shift duplicated the base shift and could move
     *         a cold mold into a different unit count.
     */
    @Overwrite(remap = true)
    public void onUpdate(ItemStack is, World world, Entity entity, int i, boolean isSelected) {
        super.onUpdate(is, world, entity, i, isSelected);
    }

    /**
     * Shows the units left in the sheet mold.
     *
     * @author TFCP Fix
     * @reason The damage-to-units conversion belongs to the base mold.
     */
    @Overwrite
    public void addItemInformation(ItemStack is, EntityPlayer player, java.util.List<String> arraylist) {
        int units = getUnits(is);
        if (is.getItemDamage() > 1 && units < getMaxUnits()) {
            arraylist.add(TFC_Core.translate("gui.units") + ": " + units + " / " + getMaxUnits());
        }
    }

    /**
     * Returns the units left in the sheet mold as the smeltable amount.
     *
     * @author TFCP Fix
     * @reason The damage-to-units conversion belongs to the base mold.
     */
    @Overwrite
    public short getMetalReturnAmount(ItemStack is) {
        return (short) getUnits(is);
    }
}
