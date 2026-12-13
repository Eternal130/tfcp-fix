package com.eternal130.tfcpfix.mixin.performance;

import com.dunk.tfc.TileEntities.NetworkTileEntity;
import com.dunk.tfc.TileEntities.TERoad;
import com.eternal130.tfcpfix.core.RoadSyncAccess;
import com.eternal130.tfcpfix.core.RoadSyncWindow;

import net.minecraft.network.Packet;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * A road edit opens a short window in which the normal per-block description
 * packet is sent. Outside it, chunk-watch synchronization uses one compact
 * packet for the whole chunk instead of one S35 per road block.
 *
 * <p>The mixin extends the tile entity's superclass so the compiler resolves
 * the inherited description-packet override and the reobfuscated method takes
 * the SRG name.</p>
 */
@Mixin(value = TERoad.class, remap = false)
public abstract class MixinTERoadSync extends NetworkTileEntity implements RoadSyncAccess {
    @Unique
    private long tfcpfix$lastSyncTick = -1000L;

    @Override
    public void tfcpfix$sync() {
        if (worldObj == null) {
            return;
        }
        if (worldObj.isRemote) {
            worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
            return;
        }
        tfcpfix$lastSyncTick = worldObj.getTotalWorldTime();
        markDirty();
        worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    @Override
    public boolean tfcpfix$isSyncWindowOpen() {
        return worldObj != null && !worldObj.isRemote
                && RoadSyncWindow.isOpen(worldObj.getTotalWorldTime(), tfcpfix$lastSyncTick);
    }

    @Override
    public Packet getDescriptionPacket() {
        if (!tfcpfix$isSyncWindowOpen()) {
            return null;
        }
        return super.getDescriptionPacket();
    }
}
