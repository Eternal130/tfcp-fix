package com.eternal130.tfcpfix.mixin.gameplay;

import java.util.List;

import com.dunk.tfc.Core.Metal.MetalRegistry;
import com.dunk.tfc.Core.TFC_Sounds;
import com.dunk.tfc.Handlers.Network.ItemPotterySmashPacket;
import com.dunk.tfc.Items.ItemMetalChunk;
import com.dunk.tfc.Items.ItemMeltedMetal;
import com.dunk.tfc.Items.Pottery.ItemPotteryBase;
import com.dunk.tfc.Items.Pottery.ItemPotteryMoldBase;
import com.dunk.tfc.TerraFirmaCraft;
import com.dunk.tfc.api.HeatRegistry;
import com.dunk.tfc.api.Metal;
import com.dunk.tfc.api.TFCItems;
import com.dunk.tfc.api.Constant.Global;
import com.dunk.tfc.api.Interfaces.ISmashable;

import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.world.World;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * Smashing a mold returns the metal it still holds. A generic ceramic mold and
 * an unshaped metal item carry no metal table, so their metal is resolved from
 * the dropped item instead of being reported as garbage. A full cold unshaped
 * item sits at damage zero and is allowed to smash, and glass is not
 * recoverable.
 */
@Mixin(value = ItemPotteryBase.class, remap = false)
public class MixinItemPotteryBase {
    /**
     * Drops the mold's metal, or the unshaped item's ingot, when the pottery
     * is smashed.
     *
     * @author TFCP Fix
     * @reason Resolve the metal from the item when the mold has no metal table
     *         and keep garbage out of the chunk drop.
     */
    @Overwrite
    public void onSmashed(ItemStack stack, World world, double x, double y, double z) {
        if (stack != null && stack.getItem() != null && stack.getItem() instanceof ISmashable) {
            world.playSoundEffect(x, y, z, TFC_Sounds.CERAMICBREAK, 1.0f,
                    0.8f + world.rand.nextFloat() * 0.4f);
            ItemPotterySmashPacket smashPkt = new ItemPotterySmashPacket(
                    Item.getIdFromItem(stack.getItem()), x, y, z);
            TargetPoint tp = new TargetPoint(world.provider.dimensionId, x, y, z, 32);
            TerraFirmaCraft.PACKET_PIPELINE.sendToAllAround(smashPkt, tp);

            Object self = this;
            if (self instanceof ItemPotteryMoldBase) {
                ItemPotteryMoldBase mold = (ItemPotteryMoldBase) self;
                Metal m = mold.getMetalInMold(stack);
                if (m == Global.GARBAGE) {
                    // The generic mold and unshaped metal have no metals[]
                    // table; their metal is the dropped item's own metal.
                    Metal registered = MetalRegistry.instance.getMetalFromItem(stack.getItem());
                    if (registered != null) {
                        m = registered;
                    }
                }
                int amount = mold.getUnits(stack);
                if (m == Global.GLASS) {
                    // Glass is not recoverable.
                    return;
                }
                if (amount == mold.getMaxUnits()
                        && m != null && !HeatRegistry.getInstance().getIsLiquid(stack)) {
                    ItemStack res = null;
                    // Drop the item the full cold mold was cast from.
                    List rec = CraftingManager.getInstance().getRecipeList();
                    for (Object r : rec) {
                        if (res != null) {
                            continue;
                        }
                        IRecipe recipe = (IRecipe) r;
                        if (recipe instanceof ShapelessRecipes
                                && ((ShapelessRecipes) recipe).recipeItems.size() == 1) {
                            ItemStack rIn = (ItemStack) ((ShapelessRecipes) recipe).recipeItems.get(0);

                            if (rIn.getItem() == stack.getItem() && rIn.stackSize == stack.stackSize
                                    && rIn.getItemDamage() == stack.getItemDamage()) {
                                res = recipe.getRecipeOutput();
                                if (res.stackSize == 0) {
                                    res.stackSize = 1;
                                }
                            }
                        } else if (recipe instanceof ShapelessOreRecipe
                                && ((ShapelessOreRecipe) recipe).getInput().size() == 1
                                && ((ShapelessOreRecipe) recipe).getInput().get(0) instanceof ItemStack) {
                            ItemStack rIn = (ItemStack) ((ShapelessOreRecipe) recipe).getInput().get(0);

                            if (rIn.getItem() == stack.getItem() && rIn.stackSize == stack.stackSize
                                    && rIn.getItemDamage() == stack.getItemDamage()) {
                                res = recipe.getRecipeOutput();
                                if (res.stackSize == 0) {
                                    res.stackSize = 1;
                                }
                            }
                        }
                    }
                    if (res != null) {
                        EntityItem ei = new EntityItem(world, x, y, z, res);
                        world.spawnEntityInWorld(ei);
                    }
                } else if (m != null && m != Global.GARBAGE && amount > 0) {
                    // Drop the remaining units as a metal chunk.
                    ItemStack chunk = new ItemStack(TFCItems.metalChunk, 1, 0);
                    ItemMetalChunk.setItemMetal(chunk, m);
                    ItemMetalChunk.setItemReturnAmount(chunk, (short) amount);
                    EntityItem ei = new EntityItem(world, x, y, z, chunk);
                    world.spawnEntityInWorld(ei);
                }
            }
        }
    }

    /**
     * Allows a full cold unshaped item to smash back into its ingot.
     *
     * @author TFCP Fix
     * @reason A full cold unshaped item sits at damage zero but still holds
     *         one metal unit.
     */
    @Overwrite
    public boolean canSmash(ItemStack item) {
        return item.getItemDamage() > 0 || item.getItem() instanceof ItemMeltedMetal;
    }
}
