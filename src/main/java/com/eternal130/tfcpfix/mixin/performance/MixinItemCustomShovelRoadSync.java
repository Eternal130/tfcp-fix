package com.eternal130.tfcpfix.mixin.performance;

import com.dunk.tfc.Items.Tools.ItemCustomShovel;
import com.eternal130.tfcpfix.core.RoadSyncAccess;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Dirt and height edits from the shovel use the shared road edit sync instead
 * of a raw block update.
 */
@Mixin(value = ItemCustomShovel.class, remap = false)
public class MixinItemCustomShovelRoadSync {
    @Redirect(
            method = "onItemUse(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/player/EntityPlayer;"
                    + "Lnet/minecraft/world/World;IIIIFFF)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/World;markBlockForUpdate(III)V"),
            require = 2,
            remap = true)
    private void tfcpfix$syncShovelEdit(World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof RoadSyncAccess) {
            ((RoadSyncAccess) te).tfcpfix$sync();
        } else {
            world.markBlockForUpdate(x, y, z);
        }
    }
}
