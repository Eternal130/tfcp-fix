package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Containers.ContainerMold;
import com.dunk.tfc.Containers.ContainerTFC;
import com.dunk.tfc.Core.Player.PlayerInfo;
import com.dunk.tfc.Core.Player.PlayerManagerTFC;
import com.dunk.tfc.Core.Recipes;
import com.dunk.tfc.Items.ItemMeltedMetal;
import com.dunk.tfc.Items.Pottery.ItemPotteryMold;
import com.dunk.tfc.Items.Pottery.ItemPotteryMoldBase;
import com.dunk.tfc.api.Crafting.CraftingManagerTFC;
import com.dunk.tfc.api.TFCItems;
import com.dunk.tfc.api.TFC_ItemHeat;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

/**
 * The mold container moved metal by changing damage by one and seeded a new
 * mold at a fixed damage value. That only works while every mold has one damage
 * step per unit and a full row at that fixed value, which the canonical molds
 * no longer share. The container now reads the source and target unit counts
 * through the mold API, moves exactly one unit, replaces an emptied source with
 * a ceramic mold, and returns recipe leftovers by unit count.
 */
@Mixin(value = ContainerMold.class, remap = false)
public abstract class MixinContainerMold extends ContainerTFC {
    @Shadow(remap = false)
    private World world;

    @Shadow(remap = false)
    private EntityPlayer player;

    @Shadow(remap = false)
    public InventoryCrafting containerInv;

    @Shadow(remap = false)
    public IInventory craftResult;

    @Shadow(remap = false)
    private boolean lockChanges;

    protected MixinContainerMold() {
        super();
    }

    /**
     * Moves metal between two molds, or pours a liquid metal item into the
     * mold, using the stored unit counts.
     *
     * @author TFCP Fix
     * @reason Damage offsets differ per mold and per metal, so a damage step is
     *         not a unit step. The canonical empty row is written through the
     *         mold API before any remainder is added.
     */
    @Overwrite(remap = true)
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        if (lockChanges) {
            return;
        }
        if (craftResult.getStackInSlot(0) == null) {
            PlayerInfo pi = PlayerManagerTFC.getInstance().getPlayerInfoFromPlayer(player);
            short oldTransferTimer = pi.moldTransferTimer;
            ItemStack sourceStack = containerInv.getStackInSlot(0);
            ItemStack inputStack = containerInv.getStackInSlot(1);
            ItemStack baseMold = null;
            ItemStack sourceBaseMold = null;

            if (sourceStack != null && inputStack != null) {
                Item sourceItem = sourceStack.getItem();
                Item inputItem = inputStack.getItem();
                int inputDamage = inputStack.getItemDamage();

                if (sourceItem instanceof ItemMeltedMetal && inputItem == TFCItems.ceramicMold
                        && inputDamage == 1 && TFC_ItemHeat.getIsLiquid(sourceStack)) {
                    ItemStack is = sourceStack.copy();
                    // Start at zero units so the transfer below moves every
                    // unit from the source instead of creating an extra one.
                    ((ItemPotteryMoldBase) is.getItem()).setToMinimumUnits(is);
                    containerInv.setInventorySlotContents(1, is);
                    pi.moldTransferTimer = 100;
                } else if (sourceItem instanceof ItemMeltedMetal && inputItem instanceof ItemMeltedMetal
                        && sourceItem == inputItem && inputDamage != 0) {
                    pi.moldTransferTimer = 100;
                }

                if (inputStack.getItem() instanceof ItemPotteryMold
                        && ((ItemPotteryMold) inputStack.getItem()).getUnits(inputStack) > 0) {
                    if (inputStack.getItem() instanceof ItemPotteryMold
                            && ((ItemPotteryMold) inputStack.getItem()).getPossibleUnits(inputStack) < 1) {
                        // A full mold has nothing to match against.
                    } else {
                        baseMold = inputStack.copy();
                        baseMold = Recipes.setMoldTo1Unit(baseMold);
                    }
                }
                if (sourceStack.getItem() instanceof ItemMeltedMetal) {
                    sourceBaseMold = sourceStack.copy();
                    sourceBaseMold.setItemDamage(1);
                }
            }

            if (baseMold != null) {
                lockChanges = true;
                // Expose the mold through the unit API while matching recipes.
                containerInv.setInventorySlotContents(1, baseMold);
                lockChanges = false;
            }

            if (sourceBaseMold != null) {
                lockChanges = true;
                // Expose the source through the unit API while matching recipes.
                containerInv.setInventorySlotContents(0, sourceBaseMold);
                lockChanges = false;
            }

            if (inputStack != null && pi.moldTransferTimer < 100
                    && CraftingManagerTFC.getInstance().findMatchingRecipe(this.containerInv,
                            (int) this.player.posX, (int) this.player.posY, (int) this.player.posZ,
                            world) != null) {
                pi.moldTransferTimer++;
            }
            if (baseMold != null && pi.moldTransferTimer != 100) {
                lockChanges = true;
                containerInv.setInventorySlotContents(1, inputStack);
                lockChanges = false;
            }

            if (sourceBaseMold != null && pi.moldTransferTimer != 100) {
                lockChanges = true;
                containerInv.setInventorySlotContents(0, sourceStack);
                lockChanges = false;
            }
            if (sourceStack != null && inputStack != null && pi.moldTransferTimer == 1000) {
                pi.moldTransferTimer = 0;
            }

            if (sourceStack == null || inputStack == null) {
                pi.moldTransferTimer = 1000;
            }

            if (sourceStack != null && inputStack != null && pi.moldTransferTimer == 100) {
                Item sourceItem = sourceStack.getItem();
                Item inputItem = inputStack.getItem();
                ItemStack recipeOutput = CraftingManagerTFC.getInstance().findMatchingRecipe(
                        this.containerInv, (int) this.player.posX, (int) this.player.posY,
                        (int) this.player.posZ, world);

                if (sourceBaseMold != null) {
                    lockChanges = true;
                    containerInv.setInventorySlotContents(0, sourceStack);
                    lockChanges = false;
                }
                if (sourceItem instanceof ItemMeltedMetal && inputItem instanceof ItemMeltedMetal
                        && sourceItem == inputItem) {
                    if (sourceItem instanceof ItemPotteryMoldBase && inputItem instanceof ItemPotteryMoldBase) {
                        ItemPotteryMoldBase sourceMold = (ItemPotteryMoldBase) sourceItem;
                        ItemPotteryMoldBase inputMold = (ItemPotteryMoldBase) inputItem;
                        int sourceUnits = sourceMold.getUnits(sourceStack);
                        int inputUnits = inputMold.getUnits(inputStack);
                        if (sourceUnits > 0 && inputUnits < inputMold.getMaxUnits()) {
                            sourceMold.setToMinimumUnits(sourceStack);
                            sourceMold.addUnits(sourceStack, sourceUnits - 1);
                            inputMold.setToMinimumUnits(inputStack);
                            inputMold.addUnits(inputStack, inputUnits + 1);
                            lockChanges = true;
                            containerInv.setInventorySlotContents(1, inputStack);
                            lockChanges = false;
                            if (sourceUnits - 1 <= 0) {
                                containerInv.setInventorySlotContents(0,
                                        new ItemStack(TFCItems.ceramicMold, 1, 1));
                            }
                        }
                    }
                } else if (recipeOutput != null) {
                    recipeOutput.setTagCompound(inputStack.stackTagCompound);
                    int sourceUnits = sourceItem instanceof ItemPotteryMoldBase
                            ? ((ItemPotteryMoldBase) sourceItem).getUnits(sourceStack) : 0;
                    int unitsAdded = sourceUnits;
                    if (recipeOutput.getItem() instanceof ItemPotteryMold) {
                        int units = 0;
                        if (inputItem instanceof ItemPotteryMold) {
                            units = ((ItemPotteryMold) inputItem).getUnits(inputStack);
                        }
                        ((ItemPotteryMold) recipeOutput.getItem()).setToMinimumUnits(recipeOutput);
                        ((ItemPotteryMold) recipeOutput.getItem()).addUnits(recipeOutput, units);

                        unitsAdded = Math.min(unitsAdded,
                                ((ItemPotteryMold) recipeOutput.getItem()).getPossibleUnits(recipeOutput));
                        ((ItemPotteryMold) recipeOutput.getItem()).addUnits(recipeOutput, unitsAdded);
                    }
                    lockChanges = true;
                    craftResult.setInventorySlotContents(0, recipeOutput);
                    containerInv.setInventorySlotContents(1, null);
                    lockChanges = false;
                    if (unitsAdded == sourceUnits) {
                        containerInv.setInventorySlotContents(1,
                                new ItemStack(TFCItems.ceramicMold, 1, 1));
                    } else {
                        int leftover = sourceUnits - unitsAdded;
                        ((ItemPotteryMoldBase) sourceItem).setToMinimumUnits(sourceStack);
                        ((ItemPotteryMoldBase) sourceItem).addUnits(sourceStack, leftover);
                        containerInv.setInventorySlotContents(1, sourceStack);
                    }
                    containerInv.setInventorySlotContents(0, null);
                }
            }

            for (int i = 0; i < this.crafters.size(); ++i) {
                ICrafting crafting = (ICrafting) this.crafters.get(i);
                if (pi.moldTransferTimer != oldTransferTimer) {
                    crafting.sendProgressBarUpdate(this, 0, pi.moldTransferTimer);
                }
            }
        }
    }
}
