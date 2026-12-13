package com.eternal130.tfcpfix.mixin.performance;

import com.dunk.tfc.Items.Tools.ItemTrowel;
import com.dunk.tfc.TileEntities.TERoad;
import com.eternal130.tfcpfix.core.RoadSyncAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Finishing a dirt road with mortar used to broadcast a full data packet per
 * edit. The shared edit sync sends the same data through the short
 * description-packet window instead.
 */
@Mixin(value = ItemTrowel.class, remap = false)
public class MixinItemTrowelRoadSync {
    @Redirect(
            method = "onItemUse(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/player/EntityPlayer;"
                    + "Lnet/minecraft/world/World;IIIIFFF)Z",
            at = @At(value = "INVOKE",
                    target = "Lcom/dunk/tfc/TileEntities/TERoad;broadcastPacketInRange()V"),
            require = 1,
            remap = true)
    private void tfcpfix$syncTrowelEdit(TERoad road) {
        ((RoadSyncAccess) road).tfcpfix$sync();
    }
}
