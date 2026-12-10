package com.eternal130.tfcpfix.mixin.gameplay;

import java.util.ArrayList;

import com.dunk.tfc.Containers.ContainerSewing;
import com.dunk.tfc.Containers.ContainerTFC;
import com.dunk.tfc.Containers.Slots.SlotSewing;
import com.dunk.tfc.Core.TFC_Time;
import com.dunk.tfc.Core.Player.PlayerManagerTFC;
import com.dunk.tfc.GUI.GuiSewing;
import com.dunk.tfc.Items.ItemClothingPiece;
import com.dunk.tfc.api.TFCItems;
import com.dunk.tfc.api.Crafting.ClothingManager;
import com.dunk.tfc.api.Crafting.SewingRecipe;
import com.dunk.tfc.api.Interfaces.ISewable;
import com.dunk.tfc.api.Interfaces.IString;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.oredict.OreDictionary;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Guards the sewing container against missing recipes and cleared cursors. A
 * craft that consumed its own inputs leaves no matching recipe, so the
 * lookups bail out on the {@code -1} index instead of indexing the recipe
 * list with it; queued needle clicks arriving after the cursor was cleared
 * are ignored; and a spent needle is re-strung (iron needles become unstrung
 * iron needles) instead of dying on the next stitch.
 */
@Mixin(value = ContainerSewing.class, remap = false)
public abstract class MixinContainerSewing extends ContainerTFC {
    @Shadow(remap = false)
    public InventoryCrafting containerInv;

    @Shadow(remap = false)
    public InventoryCrafting outputInv;

    @Shadow(remap = false)
    private GuiSewing clientGUI;

    @Shadow(remap = false)
    @Final
    private int ITEM_BREAK;

    protected MixinContainerSewing() {
        super();
    }

    @Shadow(remap = false)
    private int checkForRecipeSelf() {
        return -1;
    }

    @Shadow(remap = false)
    public int checkForString() {
        return -1;
    }

    /**
     * Reports the matching recipe index to the crafting listeners. Nothing is
     * sent while the client GUI is open because the client drives the recipe
     * through window clicks instead.
     *
     * @author TFCP Fix
     * @reason Guard the recipe lookup so a missing recipe cannot crash the craft.
     */
    @Overwrite
    public void checkForRecipe() {
        if (clientGUI == null) {
            // This is specialized. We know that string doesn't count as an item
            // in the recipe, it's used foItemStackurposes.
            ArrayList<ItemStack> items = new ArrayList<ItemStack>();
            for (int i = 0; i < 8; i++) {
                ItemStack e = (ItemStack) this.inventoryItemStacks.get(i);
                if (e != null && (e.getItem() instanceof ItemClothingPiece || e.getItem() instanceof ISewable)) {
                    items.add(e);
                }
            }

            int index = ClothingManager.getInstance()
                    .findMatchingRecipeIndex(items.toArray(new Object[items.size()]));
            for (Object ic : crafters) {
                ((ICrafting) ic).sendProgressBarUpdate(this, 0, index);
            }
        }
    }

    /**
     * Builds the sewing output for the current inputs, or null when nothing
     * matches (for example after the previous craft consumed the inputs).
     *
     * @author TFCP Fix
     * @reason A -1 recipe index means nothing matches and must not reach the recipe list.
     */
    @Overwrite
    public ItemStack getRecipe() {
        ArrayList<ItemStack> items = new ArrayList<ItemStack>();
        for (int i = 0; i < 8; i++) {
            ItemStack e = (ItemStack) this.inventoryItemStacks.get(i);
            if (e != null && (e.getItem() instanceof ItemClothingPiece || e.getItem() instanceof ISewable)) {
                items.add(e);
            }
        }
        Object[] inputs = items.toArray(new Object[items.size()]);
        int index = ClothingManager.getInstance().findMatchingRecipeIndex(inputs);
        if (index < 0) {
            return null;
        }
        SewingRecipe recipe = ClothingManager.getInstance().getRecipeByIndex(index);
        return recipe.getSewingPattern().getOutput(recipe, inputs);
    }

    /**
     * Handles the sewing window clicks: completing the recipe, locking the
     * input slots, damaging the needle, and re-stringing an unstrung needle.
     * Clicks that arrive after the recipe vanished or the cursor cleared are
     * ignored, and a broken needle no longer eats a yarn.
     *
     * @author TFCP Fix
     * @reason Guard the -5023/-5025/-5026 paths against missing recipes and null cursors.
     */
    @Overwrite(remap = true)
    public ItemStack slotClick(int p_75144_1_, int p_75144_2_, int p_75144_3_, EntityPlayer p_75144_4_) {
        if (p_75144_1_ > -1 && p_75144_2_ > -1 && p_75144_3_ > -1) {
            return super.slotClick(p_75144_1_, p_75144_2_, p_75144_3_, p_75144_4_);
        }
        if (p_75144_1_ == -1) {
            //System.out.println("it was -1!!!");
        }
        // This means we successfully crafted our thing.
        if (p_75144_1_ == -5023) {
            if (this.clientGUI != null /*&& this.sr.getRepairRecipe()*/) {
                PlayerManagerTFC.getInstance().getClientPlayer().repairMode = (PlayerManagerTFC.getInstance()
                        .getClientPlayer().repairMode + 1) % 16;
            }
            ItemStack result = getRecipe();
            if (result == null) {
                return null;
            }
            // If the output is currently empty
            if (outputInv.getStackInSlot(0) == null) {
                // Set the ouput to the output of the recipe
                outputInv.setInventorySlotContents(0, result);
            }
            // If the output is not empty but the items are the same and the
            // size of the current output is less than its maximum
            else if (outputInv.getStackInSlot(0).getItem() == result.getItem()
                    && outputInv.getStackInSlot(0).stackSize < result.getMaxStackSize()
                    && (outputInv.getStackInSlot(0).stackTagCompound == result.stackTagCompound || outputInv
                            .getStackInSlot(0).stackTagCompound.equals(result.stackTagCompound))) {
                // Increment the size of the stack
                ItemStack e = outputInv.getStackInSlot(0);
                e.stackSize++;
                outputInv.setInventorySlotContents(0, e);
            } else {
                return null;
            }
            int recipeIndex = checkForRecipeSelf();
            SewingRecipe r = recipeIndex < 0 ? null : ClothingManager.getInstance().getRecipeByIndex(recipeIndex);
            if (r != null) {
                ItemStack[] reqs = r.getRequiredPieces();
                for (ItemStack it : reqs) {
                    boolean alreadyChecked = false;
                    for (int i = 0; i < 8 && !alreadyChecked; ++i) {
                        if (this.containerInv.getStackInSlot(i) != null
                                && this.containerInv.getStackInSlot(i).getItem() == it.getItem()
                                && (this.containerInv.getStackInSlot(i).getItemDamage() == it.getItemDamage()
                                        || (r.getRepairRecipe() && it.getItemDamage() == OreDictionary.WILDCARD_VALUE))
                                && !(this.containerInv.getStackInSlot(i).getItem() instanceof IString)) {
                            this.containerInv.decrStackSize(i, 1);
                            alreadyChecked = true;
                        }
                    }
                }
            }
            for (int i = 0; i < 8; ++i) {
                // Unlock the input because we're reseting all the stitches.
                ((SlotSewing) this.inventorySlots.get(i)).unlock();
            }
            if (clientGUI != null) {
                clientGUI.reset();
            }
            // This should ensure that the recipe is back after
            else {
                checkForRecipe();
            }
        } else if (p_75144_1_ == -5024) {
            // This means we're locking the input slots
            if (p_75144_2_ == -1) {
                for (int i = 0; i < 8; i++) {
                    ((SlotSewing) this.inventorySlots.get(i)).lock();
                }
            }
            // This means we're unlocking the input slots
            else if (p_75144_2_ == -2) {
                for (int i = 0; i < 8; i++) {
                    ((SlotSewing) this.inventorySlots.get(i)).unlock();
                }
            }
        } else if (p_75144_1_ == -5025) {
            // Damages the needle.
            ItemStack needle = p_75144_4_.inventory.getItemStack();
            if (needle == null) {
                return null;
            }
            // If the needle is out of health, we need to do a couple things
            if (needle.getItem() == TFCItems.boneNeedleStrung || needle.getItem() == TFCItems.ironNeedleStrung) {
                boolean willBreak = (needle.getItemDamage() + 1 == needle.getMaxDamage());
                needle.damageItem(1, p_75144_4_);
                // This means our item should break
                if (willBreak) {
                    // If the needle is bone, it might break
                    if (needle.getItem() == TFCItems.boneNeedleStrung && clientGUI == null
                            && TFC_Time.getTotalTicks() % 8 == 0) {
                        // We break the needle.
                        p_75144_4_.inventory.setItemStack(null);
                        for (Object ic : crafters) {
                            ((ICrafting) ic).sendProgressBarUpdate(this, ITEM_BREAK, 0);
                        }
                    } else {
                        int yarnSlot = checkForString();
                        if (yarnSlot > -1) {
                            ItemStack itemstack = new ItemStack(needle.getItem(), 1);
                            // Set the string value
                            NBTTagCompound s = new NBTTagCompound();
                            s.setBoolean("stringed", true);
                            s.setString("string", "yarn");
                            itemstack.stackTagCompound = s;
                            p_75144_4_.inventory.setItemStack(itemstack);
                            this.containerInv.decrStackSize(yarnSlot, 1);
                        } else if (needle.getItem() == TFCItems.boneNeedleStrung) {
                            p_75144_4_.inventory.setItemStack(new ItemStack(TFCItems.boneNeedle, 1, 0));
                        } else {
                            p_75144_4_.inventory.setItemStack(new ItemStack(TFCItems.ironNeedle, 1, 0));
                        }
                    }
                }
            }
        } else if (p_75144_1_ == -5026) {
            ItemStack needle = p_75144_4_.inventory.getItemStack();
            if (needle == null) {
                return null;
            }
            // Try to replenish the needle
            int yarnSlot = checkForString();
            if (yarnSlot > -1 && needle.stackSize == 1) {
                Item p = null;
                if (needle.getItem() == TFCItems.boneNeedle) {
                    p = TFCItems.boneNeedleStrung;
                } else if (needle.getItem() == TFCItems.ironNeedle) {
                    p = TFCItems.ironNeedleStrung;
                }
                if (p != null) {
                    ItemStack itemstack = new ItemStack(p, 1);
                    // Set the string value
                    NBTTagCompound s = new NBTTagCompound();
                    s.setBoolean("stringed", true);
                    s.setString("string", "yarn");
                    itemstack.stackTagCompound = s;
                    p_75144_4_.inventory.setItemStack(itemstack);
                    this.containerInv.decrStackSize(yarnSlot, 1);
                }
            }
        }
        return null;
    }
}
