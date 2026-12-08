package com.eternal130.tfcpfix.mixin.crash;

import java.util.ArrayList;
import java.util.List;

import com.dunk.tfc.Blocks.BlockDetailed;
import com.dunk.tfc.Core.CollisionRayTraceDetailed;
import com.dunk.tfc.Core.Player.PlayerInfo;
import com.dunk.tfc.Core.Player.PlayerManagerTFC;
import com.dunk.tfc.Items.Tools.ItemChisel;
import com.dunk.tfc.Items.Tools.ItemHammer;
import com.dunk.tfc.TileEntities.TEDetailed;
import com.dunk.tfc.TileEntities.TEWoodConstruct;
import com.eternal130.tfcpfix.core.DetailedPackets;
import com.eternal130.tfcpfix.core.DetailedSelection;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;

/**
 * Keeps detailed-block selection on the tile entity instead of the shared
 * block instance. The client stores the voxel it clicked in its own tile
 * entity and sends it with the activation packet; server-side ray traces no
 * longer touch that value. One chisel operation on a whole octant is reported
 * to clients with a single update packet.
 */
@Mixin(value = BlockDetailed.class, remap = false)
public class MixinBlockDetailed {
    /**
     * Sends the selected voxel with the activation packet. The server reads the
     * selection from its own tile entity after the packet arrives.
     *
     * @author TFCP Fix
     * @reason The selection belongs to the tile entity, not the block.
     */
    @Overwrite(remap = true)
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer entityplayer, int side,
            float hitX, float hitY, float hitZ) {
        boolean hasHammer = false;
        PlayerInfo pi = PlayerManagerTFC.getInstance().getPlayerInfoFromPlayer(entityplayer);
        for (int i = 0; i < 9; i++) {
            if (entityplayer.inventory.mainInventory[i] != null
                    && entityplayer.inventory.mainInventory[i].getItem() instanceof ItemHammer) {
                hasHammer = true;
            }
        }

        if (entityplayer.getCurrentEquippedItem() != null
                && entityplayer.getCurrentEquippedItem().getItem() instanceof ItemChisel
                && hasHammer && world.isRemote && pi.lockMatches(x, y, z)) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (!(tile instanceof TEDetailed)) {
                return false;
            }
            DetailedSelection selection = (DetailedSelection) (Object) tile;
            if (selection.getSelX() < 0 || selection.getSelY() < 0 || selection.getSelZ() < 0) {
                return false;
            }
            BlockDetailed.lockX = x;
            BlockDetailed.lockY = y;
            BlockDetailed.lockZ = z;
            TEDetailed te = (TEDetailed) tile;
            NBTTagCompound nbt = new NBTTagCompound();
            nbt.setByte("packetType", TEDetailed.PACKET_ACTIVATE);
            nbt.setInteger("xSelected", selection.getSelX());
            nbt.setInteger("ySelected", selection.getSelY());
            nbt.setInteger("zSelected", selection.getSelZ());
            te.createDataNBT(nbt);
            te.broadcastPacketInRange(te.createDataPacket(nbt));
        }
        return false;
    }

    /**
     * Carves the voxels at the selection stored on the tile entity. The
     * signature stays the public nine-argument form used by the tile entity's
     * activation packet.
     *
     * @author TFCP Fix
     * @reason Read the selection from the tile entity and report a whole
     *         octant's removal in one packet.
     */
    @Overwrite
    public boolean onBlockActivatedServer(World world, int x, int y, int z, EntityPlayer player, int side,
            float hitX, float hitY, float hitZ) {
        int mode = 0;
        PlayerInfo pi = PlayerManagerTFC.getInstance().getPlayerInfoFromPlayer(player);
        if (pi != null) {
            mode = pi.chiselMode;
        }

        TileEntity tile = world.getTileEntity(x, y, z);
        if (!(tile instanceof TEDetailed)) {
            return false;
        }
        TEDetailed te = (TEDetailed) tile;
        DetailedSelection selection = (DetailedSelection) (Object) te;
        int selX = selection.getSelX();
        int selY = selection.getSelY();
        int selZ = selection.getSelZ();
        if (selX < 0 || selX > 7 || selY < 0 || selY > 7 || selZ < 0 || selZ > 7) {
            return false;
        }

        int selIndex = (selX * 8 + selZ) * 8 + selY;
        if (!te.data.get(selIndex)) {
            return false;
        }

        int hasChisel = -1;
        int hasHammer = -1;
        for (int i = 0; i < 9; i++) {
            if (player.inventory.mainInventory[i] != null
                    && player.inventory.mainInventory[i].getItem() instanceof ItemHammer) {
                hasHammer = i;
            }
            if (player.inventory.mainInventory[i] != null
                    && player.inventory.mainInventory[i].getItem() instanceof ItemChisel) {
                hasChisel = i;
            }
        }

        if (mode == 1) {
            // The 64 voxels of the selected octant are carved one by one so
            // the chisel wears for each of them, but all removals are reported
            // to the clients in one packet.
            int ox = selX > 3 ? 4 : 0;
            int oy = selY > 3 ? 4 : 0;
            int oz = selZ > 3 ? 4 : 0;
            int[] indices = new int[64];
            int n = 0;
            for (int subX = ox; subX < ox + 4; subX++) {
                for (int subZ = oz; subZ < oz + 4; subZ++) {
                    for (int subY = oy; subY < oy + 4; subY++) {
                        indices[n] = (subX * 8 + subZ) * 8 + subY;
                        tfcpfix$carveVoxel(world, x, y, z, player, te, indices[n], hasChisel);
                        n++;
                    }
                }
            }
            tfcpfix$broadcastRemoval(te, indices);
            return true;
        } else if (mode == 3) {
            tfcpfix$deleteBox(world, x, y, z, player, te, selIndex, hasChisel);
            return true;
        }
        return false;
    }

    /**
     * Traces the sub-blocks and stores the nearest hit on the tile entity.
     *
     * @author TFCP Fix
     * @reason The selection must survive for the activation packet instead of
     *         being overwritten by another ray trace on the shared block.
     */
    @Overwrite(remap = true)
    public MovingObjectPosition collisionRayTrace(World world, int x, int y, int z, Vec3 player, Vec3 view) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (!(tile instanceof TEDetailed)) {
            return null;
        }
        TEDetailed te = (TEDetailed) tile;
        DetailedSelection selection = (DetailedSelection) (Object) te;
        BlockDetailed block = (BlockDetailed) (Object) this;

        player = player.addVector(-x, -y, -z);
        view = view.addVector(-x, -y, -z);

        List<Object[]> returns = new ArrayList<Object[]>();
        returns = CollisionRayTraceDetailed.rayTraceSubBlocks(block, player, view, x, y, z, returns, te.data, te);

        if (!returns.isEmpty()) {
            Object[] min = null;
            double distMin = 0;
            for (Object[] ret : returns) {
                double dist = (Double) ret[2];
                if (min == null || dist < distMin) {
                    distMin = dist;
                    min = ret;
                }
            }
            if (min != null) {
                selection.setSelX((Integer) min[3]);
                selection.setSelY((Integer) min[4]);
                selection.setSelZ((Integer) min[5]);

                int index = (selection.getSelX() * 8 + selection.getSelZ()) * 8 + selection.getSelY();
                if (index >= 0 && te.data.get(index)) {
                    int d = TEWoodConstruct.plankDetailLevel;
                    float div = 1f / d;

                    float minX = x + selection.getSelX() * div;
                    float maxX = minX + div;
                    float minY = y + selection.getSelY() * div;
                    float maxY = minY + div;
                    float minZ = z + selection.getSelZ() * div;
                    float maxZ = minZ + div;

                    block.setBlockBounds(minX, minY, minZ, maxX, maxY, maxZ);
                    block.rayTraceBound(AxisAlignedBB.getBoundingBox(minX, minY, minZ, maxX, maxY, maxZ), x, y, z,
                            player, view);
                }
                block.setBlockBoundsBasedOnSelection(world, x, y, z);

                BlockDetailed.lockX = x;
                BlockDetailed.lockY = y;
                BlockDetailed.lockZ = z;

                return new MovingObjectPosition(x, y, z, (Byte) min[1],
                        ((Vec3) min[0]).addVector(x, y, z));
            }
        }
        selection.resetSelection();
        block.setBlockBoundsBasedOnSelection(world, x, y, z);
        return null;
    }

    /**
     * Sets the block bounds to the selected voxel so the outline and collision
     * shape follow the tile entity's selection.
     *
     * @author TFCP Fix
     * @reason The selection is no longer stored in the block's own fields.
     */
    @Overwrite
    public void setBlockBoundsBasedOnSelection(IBlockAccess access, int x, int y, int z) {
        TileEntity tile = access.getTileEntity(x, y, z);
        BlockDetailed block = (BlockDetailed) (Object) this;
        if (!(tile instanceof TEDetailed)) {
            block.setBlockBounds(0f, 0f, 0f, 0f, 0f, 0f);
            return;
        }
        TEDetailed te = (TEDetailed) tile;
        DetailedSelection selection = (DetailedSelection) (Object) te;
        if (selection.getSelX() == -10) {
            block.setBlockBounds(0f, 0f, 0f, 0f, 0f, 0f);
            return;
        }

        int index = (selection.getSelX() * 8 + selection.getSelZ()) * 8 + selection.getSelY();
        if (index >= 0 && te.data.get(index)) {
            int d = 8;
            float div = 1f / d;
            float minX = selection.getSelX() * div;
            float maxX = minX + div;
            float minY = selection.getSelY() * div;
            float maxY = minY + div;
            float minZ = selection.getSelZ() * div;
            float maxZ = minZ + div;

            AxisAlignedBB bound = AxisAlignedBB.getBoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
            block.setBlockBounds((float) bound.minX, (float) bound.minY, (float) bound.minZ, (float) bound.maxX,
                    (float) bound.maxY, (float) bound.maxZ);
        }
    }

    /**
     * Carves one voxel and sends its removal to the clients.
     */
    @Unique
    private void tfcpfix$deleteBox(World world, int x, int y, int z, EntityPlayer player, TEDetailed te, int index,
            int hasChisel) {
        tfcpfix$carveVoxel(world, x, y, z, player, te, index, hasChisel);

        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setByte("packetType", TEDetailed.PACKET_UPDATE);
        nbt.setInteger("index", index);
        te.createDataNBT(nbt);
        te.broadcastPacketInRange(te.createDataPacket(nbt));
    }

    /**
     * Removes one voxel on the server, drops the block once it is empty and
     * wears the chisel. An index outside the block is ignored.
     */
    @Unique
    private void tfcpfix$carveVoxel(World world, int x, int y, int z, EntityPlayer player, TEDetailed te, int index,
            int hasChisel) {
        if (index < 0 || index >= 512) {
            return;
        }
        te.data.clear(index);
        te.clearQuad(index / 64, index % 8, (index / 8) % 8);
        if (te.isBlockEmpty()) {
            world.setBlockToAir(x, y, z);
        }
        if (hasChisel >= 0 && player.inventory.mainInventory[hasChisel] != null) {
            player.inventory.mainInventory[hasChisel].damageItem(1, player);
        }
    }

    /**
     * Tells the clients in range that these voxels of the block are gone, in
     * one packet.
     */
    @Unique
    private void tfcpfix$broadcastRemoval(TEDetailed te, int[] indices) {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setByte("packetType", DetailedPackets.PACKET_UPDATE_MANY);
        nbt.setIntArray("indices", indices);
        te.createDataNBT(nbt);
        te.broadcastPacketInRange(te.createDataPacket(nbt));
    }
}
