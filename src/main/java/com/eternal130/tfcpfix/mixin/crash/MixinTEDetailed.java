package com.eternal130.tfcpfix.mixin.crash;

import java.util.BitSet;

import com.dunk.tfc.Blocks.BlockDetailed;
import com.dunk.tfc.Core.Player.PlayerManagerTFC;
import com.dunk.tfc.TileEntities.NetworkTileEntity;
import com.dunk.tfc.TileEntities.TEDetailed;
import com.dunk.tfc.api.TFCBlocks;
import com.eternal130.tfcpfix.core.DetailedPackets;
import com.eternal130.tfcpfix.core.DetailedSelection;
import net.minecraft.nbt.NBTTagCompound;

import org.spongepowered.asm.mixin.Implements;
import org.spongepowered.asm.mixin.Interface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keeps the selected sub-block on the detailed block's tile entity. The tile
 * entity exists on both sides, so a server-side ray trace cannot replace the
 * voxel the client clicked. The selection is runtime state and is not saved.
 */
@Mixin(value = TEDetailed.class, remap = false)
@Implements(@Interface(iface = DetailedSelection.class, prefix = "tfcpfix$selection$"))
public abstract class MixinTEDetailed extends NetworkTileEntity {
    private static final int NO_SELECTION = -10;

    @Shadow
    public BitSet data;

    @Shadow
    protected byte packetType;

    @Unique
    private int tfcpfix$selX = NO_SELECTION;

    @Unique
    private int tfcpfix$selY = NO_SELECTION;

    @Unique
    private int tfcpfix$selZ = NO_SELECTION;

    public int tfcpfix$selection$getSelX() {
        return tfcpfix$selX;
    }

    public int tfcpfix$selection$getSelY() {
        return tfcpfix$selY;
    }

    public int tfcpfix$selection$getSelZ() {
        return tfcpfix$selZ;
    }

    public void tfcpfix$selection$setSelX(int x) {
        tfcpfix$selX = x;
    }

    public void tfcpfix$selection$setSelY(int y) {
        tfcpfix$selY = y;
    }

    public void tfcpfix$selection$setSelZ(int z) {
        tfcpfix$selZ = z;
    }

    public void tfcpfix$selection$resetSelection() {
        tfcpfix$selX = NO_SELECTION;
        tfcpfix$selY = NO_SELECTION;
        tfcpfix$selZ = NO_SELECTION;
    }

    /**
     * The tile entity is rebuilt from a fresh initial packet; any previous
     * selection no longer refers to a valid voxel.
     */
    @Inject(method = "handleInitPacket", at = @At("HEAD"))
    private void tfcpfix$resetSelectionOnInit(NBTTagCompound nbt, CallbackInfo ci) {
        tfcpfix$selection$resetSelection();
    }

    /**
     * Applies the update packets and forwards an activation to the block with
     * the selection read from this tile entity. The selection is cleared again
     * after the activation so it cannot leak into a later click.
     *
     * @author TFCP Fix
     * @reason The selection must be held per tile entity, not on the shared
     *         block instance.
     */
    @Overwrite
    public void handleDataPacket(NBTTagCompound nbt) {
        packetType = nbt.getByte("packetType");
        if (packetType == TEDetailed.PACKET_UPDATE) {
            // Earlier removals already marked their octants, so only this
            // voxel's octant can change.
            tfcpfix$removeVoxel(nbt.getInteger("index"));
            worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
        } else if (packetType == DetailedPackets.PACKET_UPDATE_MANY && worldObj.isRemote) {
            int[] indices = nbt.getIntArray("indices");
            for (int i = 0; i < indices.length; i++) {
                tfcpfix$removeVoxel(indices[i]);
            }
            worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
        } else if (packetType == TEDetailed.PACKET_ACTIVATE && !worldObj.isRemote) {
            PlayerManagerTFC.getInstance().getPlayerInfoFromPlayer(entityplayer).chiselMode = nbt.getByte("chiselMode");
            tfcpfix$selection$setSelX(nbt.getInteger("xSelected"));
            tfcpfix$selection$setSelY(nbt.getInteger("ySelected"));
            tfcpfix$selection$setSelZ(nbt.getInteger("zSelected"));
            ((BlockDetailed) TFCBlocks.detailed).onBlockActivatedServer(worldObj, xCoord, yCoord, zCoord, entityplayer,
                    0, 0, 0, 0);
            tfcpfix$selection$resetSelection();
        }
    }

    /**
     * Removes one voxel and marks its octant as no longer solid. An index
     * outside the block is ignored.
     */
    @Unique
    private void tfcpfix$removeVoxel(int index) {
        if (index < 0 || index >= 512) {
            return;
        }
        data.set(index, false);
        setQuad(index / 64, index % 8, (index / 8) % 8);
    }

    @Shadow
    public abstract void setQuad(int x, int y, int z);
}
