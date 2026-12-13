package com.eternal130.tfcpfix.mixin.performance;

import com.dunk.tfc.Blocks.BlockRoad;
import com.eternal130.tfcpfix.core.RoadSyncAccess;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Gravel and stone edits on a road use the shared edit sync, which opens the
 * short per-block description-packet window and marks the chunk for saving.
 */
@Mixin(value = BlockRoad.class, remap = false)
public class MixinBlockRoadSync {
    @Redirect(
            method = "onBlockActivated(Lnet/minecraft/world/World;IIILnet/minecraft/entity/player/EntityPlayer;IFFF)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/World;markBlockForUpdate(III)V"),
            require = 2,
            remap = true)
    private void tfcpfix$syncRoadEdit(World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof RoadSyncAccess) {
            ((RoadSyncAccess) te).tfcpfix$sync();
        } else {
            world.markBlockForUpdate(x, y, z);
        }
    }
}
