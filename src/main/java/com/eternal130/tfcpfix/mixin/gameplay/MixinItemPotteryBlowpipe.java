package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Core.TFC_Core;
import com.dunk.tfc.Items.Pottery.ItemPotteryBlowpipe;
import com.dunk.tfc.Items.Pottery.ItemPotteryMold;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * The blowpipe's readout subtracted its damage from a hard-coded 100, which
 * misreported hot and cold rows. Reading the base unit count keeps the display
 * consistent with the mold's actual contents.
 */
@Mixin(value = ItemPotteryBlowpipe.class, remap = false)
public abstract class MixinItemPotteryBlowpipe extends ItemPotteryMold {
    protected MixinItemPotteryBlowpipe() {
        super();
    }

    /**
     * Shows the units left in the blowpipe.
     *
     * @author TFCP Fix
     * @reason The damage-based readout ignored the hot/cold row and the
     *         configured capacity.
     */
    @Overwrite
    public void addItemInformation(ItemStack is, EntityPlayer player, java.util.List<String> arraylist) {
        int units = getUnits(is);
        if (is.getItemDamage() > 1 && units < getMaxUnits()) {
            arraylist.add(TFC_Core.translate("gui.units") + ": " + units + " / " + getMaxUnits());
        }
    }
}
