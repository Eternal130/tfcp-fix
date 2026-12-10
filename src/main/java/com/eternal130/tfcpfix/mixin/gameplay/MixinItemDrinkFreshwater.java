package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Blocks.Devices.BlockBarrel;
import com.dunk.tfc.Core.Player.FoodStatsTFC;
import com.dunk.tfc.Core.TFC_Core;
import com.dunk.tfc.Items.ItemAlcohol;
import com.dunk.tfc.Items.ItemDrink;
import com.dunk.tfc.Items.ItemTerra;
import com.dunk.tfc.api.TFCFluids;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

/**
 * The freshwater refill branch mixed an unparenthesised water test with the
 * held-fluid test. A held freshwater container could refill on any block when
 * the clicked block was not fresh water but the neighbour was, and a
 * non-water container could pass through to the rest of the method in the
 * wrong branch. Evaluate the block water and the held fluid explicitly.
 * {@code onItemRightClick} is a vanilla {@code Item} override, so the
 * overwrite is method-level remapped.
 */
@Mixin(value = ItemDrink.class, remap = false)
public abstract class MixinItemDrinkFreshwater extends ItemTerra {
    @Shadow(remap = false)
    boolean canDrinkInParts;

    @Shadow(remap = false)
    float waterRestore;

    protected MixinItemDrinkFreshwater() {
        super();
    }

    /**
     * Requires fresh water at the clicked block or the adjacent flowing block
     * and a held freshwater container before refilling the drink.
     *
     * @author TFCP Fix
     * @reason The old guard let the held-fluid test bypass the water test and
     *         refill a container away from fresh water.
     */
    @Overwrite(remap = true)
    public ItemStack onItemRightClick(ItemStack itemstack, World world, EntityPlayer player) {
        if (canDrinkInParts && !world.isRemote && itemstack.getItemDamage() > 0) {
            MovingObjectPosition mop = this.getMovingObjectPositionFromPlayer(world, player, true);
            if (mop == null) {

            } else {
                if (mop.typeOfHit == MovingObjectType.BLOCK) {
                    int x = mop.blockX;
                    int y = mop.blockY;
                    int z = mop.blockZ;

                    if (world.getBlock(x, y, z) instanceof BlockBarrel) {
                        return itemstack;
                    }

                    // Handle flowing water
                    int flowX = x;
                    int flowY = y;
                    int flowZ = z;
                    switch (mop.sideHit) {
                    case 0:
                        flowY = y - 1;
                        break;
                    case 1:
                        flowY = y + 1;
                        break;
                    case 2:
                        flowZ = z - 1;
                        break;
                    case 3:
                        flowZ = z + 1;
                        break;
                    case 4:
                        flowX = x - 1;
                        break;
                    case 5:
                        flowX = x + 1;
                        break;
                    }

                    FluidStack heldFluid = FluidContainerRegistry.getFluidForFilledItem(itemstack);
                    boolean freshWater = TFC_Core.isFreshWater(world.getBlock(x, y, z)) || TFC_Core.isFreshWater(world.getBlock(flowX, flowY, flowZ));
                    if (!player.isSneaking() && !world.isRemote && freshWater && heldFluid != null && heldFluid.getFluid() == TFCFluids.FRESHWATER) {

                        if (itemstack.stackSize == 1) {
                            itemstack = new ItemStack(itemstack.getItem());
                            player.inventory.setInventorySlotContents(player.inventory.currentItem, itemstack);
                            return itemstack;
                        } else {
                            itemstack.stackSize--;
                            TFC_Core.giveItemToPlayer(new ItemStack(itemstack.getItem()), player);
                            return itemstack;
                        }
                    }

                    if (!world.canMineBlock(player, x, y, z)) {
                        return itemstack;
                    }

                    if (!player.canPlayerEdit(x, y, z, mop.sideHit, itemstack)) {
                        return itemstack;
                    }

                }
            }
        }

        if (waterRestore > 0) {
            FoodStatsTFC fs = TFC_Core.getPlayerFoodStats(player);
            // The mixin's compile-time superclass is ItemTerra, not the ItemDrink
            // target, so erase this before the runtime alcohol check.
            Boolean canDrink = fs.getMaxWater(player) - 400 > fs.waterLevel || (Object) this instanceof ItemAlcohol;
            if (canDrink) {
                player.setItemInUse(itemstack, this.getMaxItemUseDuration(itemstack));
            }
        } else {
            player.setItemInUse(itemstack, this.getMaxItemUseDuration(itemstack));
        }
        return itemstack;
    }
}
