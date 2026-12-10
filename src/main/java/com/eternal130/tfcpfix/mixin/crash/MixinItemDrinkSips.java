package com.eternal130.tfcpfix.mixin.crash;

import com.dunk.tfc.Core.Player.BodyTempStats;
import com.dunk.tfc.Core.Player.FoodStatsTFC;
import com.dunk.tfc.Core.TFC_Core;
import com.dunk.tfc.Items.ItemDrink;
import com.dunk.tfc.Items.ItemTerra;
import com.dunk.tfc.api.Enums.EnumFoodGroup;
import com.eternal130.tfcpfix.core.DrinkSips;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

/**
 * TFC+ remembers a partial drink through the old {@code WaterConsumed} water
 * amount, which only approximated the sips taken. The drink path now records
 * the exact {@code SipsConsumed} count, spends that many damage points when the
 * container is written back, and keeps the water/food restoration proportional
 * to the sips actually drunk. A bottle saved with the old key keeps its
 * remaining volume in its damage; the old key is dropped the first time the
 * new path handles the stack.
 */
@Mixin(value = ItemDrink.class, remap = false)
public abstract class MixinItemDrinkSips extends ItemTerra {
    @Shadow(remap = false)
    boolean canDrinkInParts;

    @Shadow(remap = false)
    float waterRestore;

    @Shadow(remap = false)
    protected float volume;

    @Shadow(remap = false)
    private long heatProtectionDuration;

    @Shadow(remap = false)
    private EnumFoodGroup foodGroup;

    @Shadow(remap = false)
    protected boolean pottery;

    protected MixinItemDrinkSips() {
        super();
    }

    @Shadow(remap = false)
    public abstract int getScaledWaterRestore(ItemStack is);

    @Shadow(remap = false)
    public abstract float getScaledFoodRestore();

    /**
     * Drinks the requested sips, limited by the durability the bottle has left,
     * and records the count for {@link #postDrink} to spend.
     *
     * @author TFCP Fix
     * @reason The old water-amount estimate could not reproduce the exact sip
     *         count and left stale NBT behind.
     */
    @Overwrite
    protected ItemStack drinking(ItemStack is, World world, EntityPlayer player, int maxSips) {
        if (!player.capabilities.isCreativeMode) {
            --is.stackSize;
        }
        int sips = DrinkSips.sips(getMaxDamage(is), is.getItemDamage(), maxSips,
                canDrinkInParts, volume);
        if (sips <= 0) {
            return is;
        }
        if (canDrinkInParts) {
            if (!is.hasTagCompound()) {
                is.stackTagCompound = new NBTTagCompound();
            }
            is.stackTagCompound.removeTag("WaterConsumed");
            is.stackTagCompound.setInteger("SipsConsumed", sips);
        }
        if (waterRestore > 0) {
            FoodStatsTFC fs = TFC_Core.getPlayerFoodStats(player);
            Boolean canDrink = fs.getMaxWater(player) - 400 > fs.waterLevel;
            if (canDrink) {
                int waterToRestore = (int) Math.min(8f * sips * 50 * waterRestore,
                        getScaledWaterRestore(is));
                waterToRestore = (int) Math.min(waterToRestore,
                        fs.getMaxWater(player) - fs.waterLevel);
                float restoreRatio = (float) waterToRestore / (float) getScaledWaterRestore(is);
                TFC_Core.getPlayerFoodStats(player).restoreWater(player,
                        (int) (restoreRatio * getScaledWaterRestore(is)));
                TFC_Core.getPlayerFoodStats(player).restoreHunger(player,
                        restoreRatio * getScaledFoodRestore());
                fs = TFC_Core.getPlayerFoodStats(player);
                if (foodGroup != null) {
                    fs.addNutrition(foodGroup, restoreRatio * 5);
                }
                BodyTempStats bodyTemp = TFC_Core.getBodyTempStats(player);
                if (bodyTemp.temporaryHeatProtection < 1) {
                    bodyTemp.temporaryHeatProtection++;
                }
                if (bodyTemp.tempHeatTimeRemaining < heatProtectionDuration) {
                    bodyTemp.tempHeatTimeRemaining = heatProtectionDuration;
                }
                TFC_Core.setBodyTempStats(player, bodyTemp);
                TFC_Core.setPlayerFoodStats(player, fs);
            }
        }
        return is;
    }

    /**
     * Returns the container with the consumed sips added to its damage so a
     * partly drunk bottle can be finished later.
     *
     * @author TFCP Fix
     * @reason The container must keep the exact remaining sip count.
     */
    @Overwrite
    protected ItemStack postDrink(ItemStack is, World world, EntityPlayer player) {
        if (world.isRemote) {
            return is;
        }
        if (is == null || player == null || world == null) {
            return is;
        }
        ItemStack toGive = getContainerItem(is);
        if (canDrinkInParts && is.hasTagCompound() && is.stackTagCompound.hasKey("WaterConsumed")) {
            is.stackTagCompound.removeTag("WaterConsumed");
            if (is.stackTagCompound.hasNoTags()) {
                is.stackTagCompound = null;
            }
        }
        if (canDrinkInParts && is.hasTagCompound()
                && is.stackTagCompound.hasKey("SipsConsumed")) {
            int newDamage = is.getItemDamage() + is.stackTagCompound.getInteger("SipsConsumed");
            if (newDamage < getMaxDamage(is)) {
                toGive = new ItemStack(this, 1, newDamage);
            }
        }
        FoodStatsTFC fs = TFC_Core.getPlayerFoodStats(player);
        int drunkeness = (int) (fs.soberTime / 100000);
        boolean dropChance = 0 == world.rand.nextInt(Math.max(1, 50 - drunkeness))
                + (!pottery ? 1 : 0) + (player.capabilities.isCreativeMode ? 1 : 0);
        if (is.stackSize <= 0 || (is.stackSize == 1 && player.capabilities.isCreativeMode)) {
            if (dropChance) {
                EntityItem droppedItem = new EntityItem(world, player.posX, player.posY + 1.25,
                        player.posZ, toGive);
                droppedItem.delayBeforeCanPickup = 15;
                world.spawnEntityInWorld(droppedItem);
                return null;
            }

            player.inventory.setInventorySlotContents(player.inventory.currentItem, toGive);
            return toGive;
        } else if ((is.stackSize >= 1 && !player.capabilities.isCreativeMode)
                || (is.stackSize > 1)) {
            ItemStack newStack = is.copy();
            if (player.capabilities.isCreativeMode) {
                newStack.stackSize--;
            }
            if (newStack.hasTagCompound() && newStack.stackTagCompound.hasKey("SipsConsumed")) {
                newStack.stackTagCompound.removeTag("SipsConsumed");
                if (newStack.stackTagCompound.hasNoTags()) {
                    newStack.stackTagCompound = null;
                }
            }
            if (toGive != null && toGive.getItem() == this.getContainerItem()) {

                TFC_Core.giveItemToPlayer(toGive, player);
                if (dropChance) {
                    EntityItem droppedItem = new EntityItem(world, player.posX, player.posY + 1.25,
                            player.posZ, newStack);
                    droppedItem.delayBeforeCanPickup = 15;
                    world.spawnEntityInWorld(droppedItem);
                    return null;
                }
                player.inventory.setInventorySlotContents(player.inventory.currentItem, newStack);
                return newStack;
            } else {
                TFC_Core.giveItemToPlayer(newStack, player);
                if (dropChance) {
                    EntityItem droppedItem = new EntityItem(world, player.posX, player.posY + 1.25,
                            player.posZ, toGive);
                    droppedItem.delayBeforeCanPickup = 15;
                    world.spawnEntityInWorld(droppedItem);
                    return null;
                }
                player.inventory.setInventorySlotContents(player.inventory.currentItem, toGive);
            }

            return toGive;
        } else if (!player.capabilities.isCreativeMode
                && !player.inventory.addItemStackToInventory(toGive)) {
            // If the empty container does not fit in the inventory, keep it in
            // the held slot of an empty hand or drop it for a remaining stack.
            if (is.stackSize == 0) {
                return toGive;
            } else {
                player.dropPlayerItemWithRandomChoice(toGive, false);
            }
        }

        return is;
    }
}
