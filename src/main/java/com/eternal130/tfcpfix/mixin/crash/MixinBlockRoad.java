package com.eternal130.tfcpfix.mixin.crash;

import com.dunk.tfc.Blocks.BlockRoad;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A road reports every non-sneaking right click as handled, even when the held
 * stack cannot be placed. That swallows the click before an item such as straw
 * can open its own interface, so knapping never opens on a road. The reference
 * fix only claims the fall-through click when the held stack is a block item.
 */
@Mixin(value = BlockRoad.class, remap = false)
public class MixinBlockRoad {
    /**
     * The fourth return of the method is the unconditional {@code true} at the
     * end of the non-sneaking branch. The earlier returns belong to road
     * material handling and stay unchanged.
     */
    @Inject(
            method = "onBlockActivated(Lnet/minecraft/world/World;IIILnet/minecraft/entity/player/EntityPlayer;IFFF)Z",
            at = @At(value = "RETURN", ordinal = 3),
            cancellable = true,
            remap = true)
    private void tfcpfix$onlyConsumePlaceableItems(World world, int x, int y, int z, EntityPlayer player, int side,
            float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
        ItemStack held = player.getHeldItem();
        cir.setReturnValue(held != null && held.getItem() instanceof ItemBlock);
    }
}
