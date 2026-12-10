package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Core.Metal.MetalRegistry;
import com.dunk.tfc.Items.ItemMetalChunk;
import com.dunk.tfc.Items.Pottery.ItemPotterySmallVessel;
import com.dunk.tfc.api.Metal;
import com.dunk.tfc.api.TFCItems;
import com.dunk.tfc.api.Constant.Global;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Alloyed metal in a small vessel lives in its {@code MetalType} and
 * {@code MetalAmount} tags instead of the bag inventory, so the ordinary
 * smash path destroyed it. Smashing now returns the stored metal as a chunk.
 */
@Mixin(value = ItemPotterySmallVessel.class, remap = false)
public class MixinItemPotterySmallVessel {
    @Inject(
            method = "onSmashed(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;DDD)V",
            at = @At("HEAD"),
            remap = false,
            require = 1)
    private void tfcpfix$returnStoredMetal(ItemStack stack, World world, double x, double y, double z,
            CallbackInfo ci) {
        ItemStack chunk = tfcpfix$storedMetalChunk(stack);
        if (chunk != null) {
            world.spawnEntityInWorld(new EntityItem(world, x, y, z, chunk));
        }
    }

    @Unique
    private ItemStack tfcpfix$storedMetalChunk(ItemStack stack) {
        if (stack == null || stack.getItem() == null || stack.stackTagCompound == null
                || !stack.stackTagCompound.hasKey("MetalType")
                || !stack.stackTagCompound.hasKey("MetalAmount")) {
            return null;
        }
        Metal metal = MetalRegistry.instance
                .getMetalFromString(stack.stackTagCompound.getString("MetalType"));
        int amount = stack.stackTagCompound.getInteger("MetalAmount");
        if (metal == null || metal == Global.GLASS || metal == Global.SODA || metal == Global.LIME
                || metal == Global.SILICA || metal == Global.GARBAGE || amount <= 0) {
            return null;
        }
        ItemStack chunk = new ItemStack(TFCItems.metalChunk, 1, 0);
        ItemMetalChunk.setItemMetal(chunk, metal);
        ItemMetalChunk.setItemReturnAmount(chunk, (short) Math.min(amount, Short.MAX_VALUE));
        return chunk;
    }
}
