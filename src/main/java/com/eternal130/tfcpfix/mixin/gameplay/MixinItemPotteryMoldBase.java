package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Items.Pottery.ItemPotteryBase;
import com.dunk.tfc.Items.Pottery.ItemPotteryMoldBase;
import com.dunk.tfc.api.TFC_ItemHeat;
import com.eternal130.tfcpfix.core.MetalUnitMath;

import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * A mold stores one damage row per metal. The row directly above the full row
 * also encodes a cold mold one unit short, so a hot full mold is moved into
 * that row only together with the {@code TFC_HotFull} marker. Unit counts,
 * the minimum-units state and the durability limit all use the shared
 * arithmetic, and the limit leaves room for the per-metal empty row.
 */
@Mixin(value = ItemPotteryMoldBase.class, remap = false)
public abstract class MixinItemPotteryMoldBase extends ItemPotteryBase {
    @Unique
    private static final String HOT_FULL_TAG = "TFC_HotFull";

    @Shadow(remap = false)
    protected int maxUnits;

    @Shadow(remap = false)
    protected int baseDamage;

    @Shadow(remap = false)
    protected int counter;

    protected MixinItemPotteryMoldBase() {
        super();
    }

    /**
     * Moves a hot full mold into the shared hot row and back once it cools.
     * A mold that already sits in the shared row is only moved back when the
     * marker proves it is a hot full mold, never when it is a cold mold one
     * unit short.
     *
     * @author TFCP Fix
     * @reason The hot and cold states share a damage row and need the marker
     *         to be told apart.
     */
    @Overwrite
    public void onUpdate(ItemStack is, World world, Entity entity, int i, boolean isSelected) {
        int damage = is.getItemDamage();
        boolean hot = TFC_ItemHeat.hasTemp(is)
                && TFC_ItemHeat.getTemp(is) >= TFC_ItemHeat.isCookable(is);
        if (damage >= baseDamage && damage < baseDamage + counter) {
            // Only a full mold gets the shifted row, and the marker says so.
            if (hot) {
                is.setItemDamage(damage + counter);
                setHotFull(is, true);
            }
        } else if (MetalUnitMath.isHotRow(damage, baseDamage, counter)) {
            if (!hot && isHotFull(is)) {
                is.setItemDamage(damage - counter);
                setHotFull(is, false);
            }
        }
    }

    /**
     * Returns the units left in the mold, folding the shared row back onto the
     * full row only when the hot-full marker is present.
     *
     * @author TFCP Fix
     * @reason A cold mold one unit short must not read as a full mold.
     */
    @Overwrite
    public int getUnits(ItemStack i) {
        return MetalUnitMath.units(i.getItemDamage(), baseDamage, counter, maxUnits, isHotFull(i));
    }

    /**
     * Writes the canonical empty state for the mold's metal index.
     *
     * @author TFCP Fix
     * @reason The empty row has one damage value per metal index, and the
     *         hot-full marker must not survive the reset.
     */
    @Overwrite
    public ItemStack setToMinimumUnits(ItemStack i) {
        int metal = 0;
        if (i.getItemDamage() >= baseDamage && counter > 0) {
            metal = (i.getItemDamage() - baseDamage) % counter;
        }
        i.setItemDamage(MetalUnitMath.emptyDamage(baseDamage, counter, maxUnits, metal));
        setHotFull(i, false);
        return i;
    }

    /**
     * Adds at most the free units and subtracts exactly the damage they cost.
     *
     * @author TFCP Fix
     * @reason A non-positive request must be a no-op and a partial add must
     *         not move the mold past its capacity.
     */
    @Overwrite
    public ItemStack addUnits(ItemStack i, int u) {
        if (u <= 0) {
            return i;
        }
        int possibleUnits = MetalUnitMath.addedUnits(i.getItemDamage(), baseDamage, counter, maxUnits,
                isHotFull(i), u);
        if (possibleUnits > 0) {
            i.setItemDamage(MetalUnitMath.damageAfterAdd(i.getItemDamage(), counter, possibleUnits));
        }
        return i;
    }

    @Unique
    protected boolean isHotFull(ItemStack is) {
        return is != null && is.stackTagCompound != null
                && is.stackTagCompound.getBoolean(HOT_FULL_TAG);
    }

    @Unique
    protected void setHotFull(ItemStack is, boolean hotFull) {
        if (is == null) {
            return;
        }
        if (hotFull) {
            if (is.stackTagCompound == null) {
                is.stackTagCompound = new NBTTagCompound();
            }
            is.stackTagCompound.setBoolean(HOT_FULL_TAG, true);
        } else if (is.stackTagCompound != null) {
            is.stackTagCompound.removeTag(HOT_FULL_TAG);
            if (is.stackTagCompound.hasNoTags()) {
                is.stackTagCompound = null;
            }
        }
    }

    @Unique
    protected void updateMaxDamage() {
        setMaxDamage(MetalUnitMath.maxDamage(baseDamage, counter, maxUnits));
    }

    /**
     * Sets the base damage and refreshes the durability limit.
     *
     * @author TFCP Fix
     * @reason The limit depends on the metal index room below the base.
     */
    @Overwrite
    public ItemPotteryMoldBase setBaseDamage(int i) {
        this.baseDamage = i;
        updateMaxDamage();
        return (ItemPotteryMoldBase) (Object) this;
    }

    /**
     * Sets the damage step and refreshes the durability limit.
     *
     * @author TFCP Fix
     * @reason The limit depends on the step and the maximum units.
     */
    @Overwrite
    public ItemPotteryMoldBase setCounter(int i) {
        this.counter = i;
        updateMaxDamage();
        return (ItemPotteryMoldBase) (Object) this;
    }

    /**
     * Sets the capacity and refreshes the durability limit.
     *
     * @author TFCP Fix
     * @reason The limit depends on the capacity and the step.
     */
    @Overwrite
    public ItemPotteryMoldBase setMaxUnits(int i) {
        this.maxUnits = i;
        updateMaxDamage();
        return (ItemPotteryMoldBase) (Object) this;
    }
}
