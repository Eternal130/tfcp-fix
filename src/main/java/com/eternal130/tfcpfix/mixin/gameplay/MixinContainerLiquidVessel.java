package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Containers.ContainerLiquidVessel;
import com.dunk.tfc.Containers.ContainerTFC;
import com.dunk.tfc.Containers.Slots.SlotLiquidVessel;
import com.dunk.tfc.Core.Metal.MetalRegistry;
import com.dunk.tfc.Core.TFC_Achievements;
import com.dunk.tfc.Core.TFC_Time;
import com.dunk.tfc.Items.ItemMeltedMetal;
import com.dunk.tfc.Items.Pottery.ItemPotteryMold;
import com.dunk.tfc.Items.Pottery.ItemPotteryMoldBase;
import com.dunk.tfc.Items.Pottery.ItemPotterySheetMold;
import com.dunk.tfc.api.HeatRegistry;
import com.dunk.tfc.api.Metal;
import com.dunk.tfc.api.TFCItems;
import com.dunk.tfc.api.TFC_ItemHeat;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

/**
 * The liquid vessel's first pour added two units of metal to every new mold
 * while removing only one from the vessel, and the two could disagree when the
 * vessel held a single unit. The pour now adds at most the stored amount and
 * subtracts exactly the same amount, writing the remainder through the unit
 * count.
 */
@Mixin(value = ContainerLiquidVessel.class, remap = false)
public abstract class MixinContainerLiquidVessel extends ContainerTFC {
    @Shadow(remap = false)
    private World world;

    @Shadow(remap = false)
    private EntityPlayer player;

    @Shadow(remap = false)
    public InventoryCrafting containerInv;

    @Shadow(remap = false)
    public int bagsSlotNum;

    @Shadow(remap = false)
    public int metalAmount;

    protected MixinContainerLiquidVessel() {
        super();
    }

    /**
     * Pours stored metal into a mold or an unshaped item.
     *
     * @author TFCP Fix
     * @reason The first pour added more units than it consumed and the old
     *         damage arithmetic left the vessel and the mold out of sync.
     */
    @Overwrite(remap = true)
    public void detectAndSendChanges() {
        ItemStack stack = player.inventory.getStackInSlot(bagsSlotNum);

        NBTTagCompound nbt = stack != null && stack.hasTagCompound() ? stack.getTagCompound() : null;
        if (!world.isRemote && TFC_Time.getTotalHours() - nbt.getLong("TempTimer") >= 11
                && nbt.getString("MetalType").equals("Glass")) {
            ItemStack glass = new ItemStack(Blocks.glass,
                    Math.min(64, nbt.getInteger("MetalAmount") / 1000), 0);
            if (this.inventorySlots.get(0) instanceof SlotLiquidVessel) {
                ((SlotLiquidVessel) this.inventorySlots.get(0)).solid = true;
            }
            nbt.setInteger("MetalAmount", nbt.getInteger("MetalAmount") % 1000);
            if (nbt.getInteger("MetalAmount") == 0) {
                nbt.removeTag("MetalAmount");
                stack.setItemDamage(1);
            }
            if (glass.stackSize > 0) {
                containerInv.setInventorySlotContents(0, glass);
            }

            stack.stackTagCompound = nbt;
        } else if (!world.isRemote && TFC_Time.getTotalHours() - nbt.getLong("TempTimer") >= 11
                && nbt.getString("MetalType").equals("Soda")) {
            ItemStack soda = new ItemStack(TFCItems.soda,
                    Math.min(64, nbt.getInteger("MetalAmount") / 20), 0);
            nbt.removeTag("MetalType");
            nbt.removeTag("MetalAmount");
            nbt.removeTag("TempTimer");
            containerInv.setInventorySlotContents(0, soda);
            stack.stackTagCompound = nbt;
            stack.setItemDamage(1);
        }
        if (nbt != null) {
            if (((SlotLiquidVessel) this.inventorySlots.get(0)).solid) {
                return;
            }
            ItemStack input = containerInv.getStackInSlot(0);

            // Trigger the copper age achievement when a full tool mold is in
            // the input slot.
            if (input != null && input.getItem() instanceof ItemPotteryMold
                    && !(input.getItem() instanceof ItemPotterySheetMold)
                    && input.getItemDamage() > 1 /* Ceramic */
                    && input.getItemDamage() <= 5 /* Full of Metal */) {
                player.triggerAchievement(TFC_Achievements.achCopperAge);
            }

            Metal m = MetalRegistry.instance.getMetalFromString(nbt.getString("MetalType"));
            metalAmount = nbt.getInteger("MetalAmount");

            if (!world.isRemote && m != null && stack != null) {
                if (input != null && input.getItem() instanceof ItemPotteryMoldBase
                        && ((ItemPotteryMoldBase) (input.getItem())).isValidMold(input)
                        && m.isValidMold(input) && input.stackSize == 1 && metalAmount > 0
                        && ((ItemPotteryMoldBase) (input.getItem())).getUnits(input) == 0) {
                    // A single unit must not turn into two: add and consume
                    // the same amount.
                    int added = Math.min(2, metalAmount);
                    ItemStack is = new ItemStack(m.getResultFromMold(input.getItem()), 1, 0);
                    is.setItemDamage(m.getBaseValueForResult(input.getItem()));
                    ((ItemPotteryMoldBase) (is.getItem())).setToMinimumUnits(is);
                    is = ((ItemPotteryMoldBase) (is.getItem())).addUnits(is, added);
                    TFC_ItemHeat.setTemp(is,
                            (short) (HeatRegistry.getInstance().getMeltingPoint(is) * 1.5f));
                    containerInv.setInventorySlotContents(0, is);
                    int remaining = metalAmount - added;
                    if (remaining <= 0) {
                        nbt.removeTag("MetalType");
                        nbt.removeTag("MetalAmount");
                        nbt.removeTag("TempTimer");
                        stack.setItemDamage(1);
                    } else {
                        nbt.setInteger("MetalAmount", remaining);
                    }

                    stack.setTagCompound(nbt);
                } else if (input != null && input.getItem() instanceof ItemPotteryMoldBase
                        && m.isValidMold(input)
                        && ((ItemPotteryMoldBase) (input.getItem())).isValidMold(input)) {
                    input = ((ItemPotteryMoldBase) (input.getItem())).addUnits(input, 1);
                    TFC_ItemHeat.setTemp(input,
                            (short) (HeatRegistry.getInstance().getMeltingPoint(input) * 1.5f));
                    if (metalAmount - 1 <= 0) {
                        nbt.removeTag("MetalType");
                        nbt.removeTag("MetalAmount");
                        nbt.removeTag("TempTimer");
                        stack.setItemDamage(1);
                    } else {
                        nbt.setInteger("MetalAmount", metalAmount - 1);
                    }
                }
            }
        }
        super.detectAndSendChanges();
    }
}
