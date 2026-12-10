package com.eternal130.tfcpfix.mixin.gameplay;

import java.util.List;

import com.dunk.tfc.Core.TFC_Core;
import com.dunk.tfc.Items.ItemMeltedMetal;
import com.dunk.tfc.Items.Pottery.ItemPotteryMoldBase;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * Unshaped metal is a mold with one damage value per unit, so its display and
 * hot/cold handling belong to the base mold class. The subclass used its own
 * damage-based readout and a 0/1 damage shift that could turn a cold unit into
 * a full item; both are removed. The base class owns the hot-full marker and
 * the canonical unit arithmetic.
 */
@Mixin(value = ItemMeltedMetal.class, remap = false)
public abstract class MixinItemMeltedMetal extends ItemPotteryMoldBase {
    protected MixinItemMeltedMetal() {
        super();
    }

    /**
     * Shows the units left in the unshaped item.
     *
     * @author TFCP Fix
     * @reason The damage-to-units conversion belongs to the base mold.
     */
    @Overwrite
    public void addItemInformation(ItemStack is, EntityPlayer player, List<String> arraylist) {
        int units = getUnits(is);
        if (is.getItemDamage() != 0 && units < getMaxUnits()) {
            arraylist.add(TFC_Core.translate("gui.units") + ": " + units + " / " + getMaxUnits());
        }
    }

    /**
     * Leaves the hot-full row and its marker to the base mold class.
     *
     * @author TFCP Fix
     * @reason The old damage shift moved a cold item one unit short into the
     *         full row.
     */
    @Overwrite(remap = true)
    public void onUpdate(ItemStack is, World world, Entity entity, int i, boolean isSelected) {
        super.onUpdate(is, world, entity, i, isSelected);
    }
}
