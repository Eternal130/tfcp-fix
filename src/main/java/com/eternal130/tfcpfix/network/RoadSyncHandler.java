package com.eternal130.tfcpfix.network;

import com.dunk.tfc.TerraFirmaCraft;
import com.dunk.tfc.TileEntities.TERoad;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.event.world.ChunkWatchEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Sends one road batch packet per watched chunk. Roads deliberately stop
 * sending a per-block description packet outside the short edit window, so
 * this handler is the normal client-side data source for existing roads.
 */
public class RoadSyncHandler {
    @SubscribeEvent
    public void onChunkWatch(ChunkWatchEvent.Watch event) {
        if (event.player == null || event.player.worldObj == null || event.player.worldObj.isRemote) {
            return;
        }

        Chunk chunk = event.player.worldObj.getChunkFromChunkCoords(
                event.chunk.chunkXPos, event.chunk.chunkZPos);
        if (chunk == null) {
            return;
        }

        List<TERoad> roads = null;
        for (TileEntity te : chunk.chunkTileEntityMap.values()) {
            if (te instanceof TERoad && !te.isInvalid()) {
                if (roads == null) {
                    roads = new ArrayList<TERoad>();
                }
                roads.add((TERoad) te);
            }
        }

        if (roads != null) {
            TerraFirmaCraft.PACKET_PIPELINE.sendTo(
                    new RoadChunkPacket(event.chunk.chunkXPos, event.chunk.chunkZPos, roads),
                    event.player);
        }
    }
}
