package com.eternal130.tfcpfix.mixin.gameplay;

import java.util.Random;

import com.dunk.tfc.Core.TFC_Core;
import com.dunk.tfc.Food.ItemFoodTFC;
import com.dunk.tfc.Items.ItemTerra;
import com.dunk.tfc.TileEntities.TEFoodPrep;
import com.dunk.tfc.api.Food;
import com.dunk.tfc.api.Interfaces.IFood;
import com.dunk.tfc.api.TFCItems;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Meal creation adds the configured weight of every valid ingredient but then
 * decides which ingredient stacks to taste and consume from their food group.
 * Sugarcane has no food group ({@code -1}), so its weight entered the meal while
 * the sugarcane stayed in the slot and was never consumed. Track the weight
 * rule in a {@code used[]} array and pass the matching {@code usedInputs[]} to
 * both the taste and the consumption step; a null row still means "not used".
 */
@Mixin(value = TEFoodPrep.class, remap = false)
public abstract class MixinTEFoodPrepWeight {
    @Shadow
    @Final
    private float[] sandwichWeights;

    @Shadow
    @Final
    private float[] saladWeights;

    @Shadow(remap = false)
    public abstract boolean validateSandwich();

    @Shadow(remap = false)
    public abstract boolean validateSalad();

    @Shadow(remap = true)
    public abstract ItemStack getStackInSlot(int index);

    @Shadow(remap = true)
    public abstract void setInventorySlotContents(int index, ItemStack stack);

    @Shadow(remap = false)
    private void setSandwichIcon(ItemStack stack) {
        throw new AssertionError();
    }

    @Shadow(remap = false)
    private void combineTastes(NBTTagCompound tag, float[] weights, ItemStack... inputs) {
        throw new AssertionError();
    }

    @Shadow(remap = false)
    public void consumeFoodWeight(float[] weights, ItemStack... inputs) {
        throw new AssertionError();
    }

    @Shadow(remap = false)
    private long getIconSeed() {
        throw new AssertionError();
    }

    /**
     * @author TFCP Fix
     * @reason Sugarcane contributes weight but has food ID -1, so the old
     *         food-group gate left it unconsumed.
     */
    @Overwrite(remap = false)
    private void createSandwich(EntityPlayer player) {
        if (!validateSandwich()) {
            return;
        }
        ItemStack sandwich = new ItemStack(TFCItems.sandwich, 1);
        ItemStack[] inputs = new ItemStack[5];
        boolean[] used = new boolean[5];
        ItemStack[] usedInputs = new ItemStack[5];
        float weight = 0f;
        for (int i = 0; i < 5; i++) {
            inputs[i] = getStackInSlot(i);
            used[i] = inputs[i] != null && Food.getWeight(inputs[i]) >= sandwichWeights[i];
            if (used[i]) {
                weight += sandwichWeights[i];
            }
            usedInputs[i] = used[i] ? inputs[i] : null;
        }
        ItemFoodTFC.createTag(sandwich, weight);
        Food.setDecayRate(sandwich, 2f);
        int[] foodGroups = new int[] {-1, -1, -1, -1, -1};
        for (int i = 0; i < 5; i++) {
            if (used[i]) {
                foodGroups[i] = ((IFood) inputs[i].getItem()).getFoodID();
            }
        }
        Food.setFoodGroups(sandwich, foodGroups);
        setSandwichIcon(sandwich);
        combineTastes(sandwich.getTagCompound(), sandwichWeights, usedInputs);
        Food.setMealSkill(sandwich,
                TFC_Core.getSkillStats(player).getSkillRank("skill.cooking").ordinal());
        setInventorySlotContents(6, sandwich);
        consumeFoodWeight(sandwichWeights, usedInputs);
    }

    /**
     * @author TFCP Fix
     * @reason The salad used the food-group test to pick consumed inputs, so
     *         sugarcane stayed behind after adding its weight.
     */
    @Overwrite(remap = false)
    private void createSalad(EntityPlayer player) {
        if (!validateSalad()) {
            return;
        }
        ItemStack salad = new ItemStack(TFCItems.salad, 1);
        ItemStack[] inputs = new ItemStack[4];
        boolean[] used = new boolean[4];
        ItemStack[] usedInputs = new ItemStack[4];
        float weight = 0f;
        for (int i = 0; i < 4; i++) {
            inputs[i] = getStackInSlot(i + 1);
            used[i] = inputs[i] != null && Food.getWeight(inputs[i]) >= saladWeights[i];
            if (used[i]) {
                weight += saladWeights[i];
            }
            usedInputs[i] = used[i] ? inputs[i] : null;
        }
        ItemFoodTFC.createTag(salad, weight);
        Food.setDecayRate(salad, 2f);
        int[] foodGroups = new int[] {-1, -1, -1, -1};
        for (int i = 0; i < 4; i++) {
            if (used[i]) {
                foodGroups[i] = ((IFood) inputs[i].getItem()).getFoodID();
            }
        }
        Food.setFoodGroups(salad, foodGroups);
        salad.setItemDamage(new Random(getIconSeed())
                .nextInt(((ItemTerra) TFCItems.salad).metaIcons.length));
        combineTastes(salad.getTagCompound(), saladWeights, usedInputs);
        Food.setMealSkill(salad,
                TFC_Core.getSkillStats(player).getSkillRank("skill.cooking").ordinal());
        setInventorySlotContents(6, salad);
        consumeFoodWeight(saladWeights, usedInputs);
        ItemStack bowl = TFC_Core.getItemInInventory(TFCItems.potteryBowl,
                (IInventory) (Object) this);
        salad.stackTagCompound.setInteger("bowlMeta", bowl.getItemDamage());
        bowl.stackSize--;
    }
}
