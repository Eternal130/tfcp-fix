package com.eternal130.tfcpfix.network;

import com.dunk.tfc.Handlers.Network.AbstractPacket;
import com.dunk.tfc.TerraFirmaCraft;
import com.dunk.tfc.TileEntities.TERoad;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import java.util.List;

/**
 * One compact packet per watched road chunk. It replaces the per-block S35
 * description packets that made approaching a large road network expensive.
 *
 * <p>Entry layout: 2 bytes local x/z/y, 1 byte dirt, 1 byte gravel, 1 byte
 * stone, 4 bytes height and 1 byte mortar.</p>
 */
public class RoadChunkPacket extends AbstractPacket {
    static final int MAX_ENTRY_BYTES = 8192;
    static final int MAX_ROADS = (MAX_ENTRY_BYTES - 2) / 10;

    private int chunkX;
    private int chunkZ;
    private byte[] entries = new byte[0];

    public RoadChunkPacket() {
    }

    public RoadChunkPacket(int chunkX, int chunkZ, List<TERoad> roads) {
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        if (roads.size() > MAX_ROADS) {
            TerraFirmaCraft.LOG.warn("Road chunk " + chunkX + "," + chunkZ + " has " + roads.size()
                    + " road blocks; syncing the first " + MAX_ROADS);
        }
        entries = encodeEntries(roads);
    }

    static byte[] encodeEntries(List<TERoad> roads) {
        int count = Math.min(roads.size(), MAX_ROADS);
        ByteBuf buffer = Unpooled.buffer();
        buffer.writeShort(count);
        for (int i = 0; i < count; i++) {
            TERoad road = roads.get(i);
            int localX = road.xCoord & 15;
            int localZ = road.zCoord & 15;
            buffer.writeShort((localX << 12) | (localZ << 8) | (road.yCoord & 255));
            buffer.writeByte(road.getDirtId());
            buffer.writeByte(road.getGravelId());
            buffer.writeByte(road.getStoneId());
            buffer.writeFloat(road.getHeight());
            buffer.writeBoolean(road.getMortar());
        }
        byte[] bytes = new byte[buffer.readableBytes()];
        buffer.readBytes(bytes);
        return bytes;
    }

    @Override
    public void encodeInto(ChannelHandlerContext ctx, ByteBuf buffer) {
        buffer.writeInt(chunkX);
        buffer.writeInt(chunkZ);
        buffer.writeInt(entries.length);
        buffer.writeBytes(entries);
    }

    @Override
    public void decodeInto(ChannelHandlerContext ctx, ByteBuf buffer) {
        chunkX = buffer.readInt();
        chunkZ = buffer.readInt();
        int length = buffer.readInt();
        if (length < 0 || length > MAX_ENTRY_BYTES || buffer.readableBytes() < length) {
            entries = new byte[0];
            return;
        }
        entries = new byte[length];
        buffer.readBytes(entries);
    }

    @Override
    public void handleClientSide(EntityPlayer player) {
        if (player == null || player.worldObj == null || !player.worldObj.isRemote || entries.length < 2) {
            return;
        }

        World world = player.worldObj;
        ByteBuf buffer = Unpooled.wrappedBuffer(entries);
        int count = buffer.readUnsignedShort();
        int minY = 256;
        int maxY = -1;
        for (int i = 0; i < count && buffer.readableBytes() >= 10; i++) {
            int position = buffer.readUnsignedShort();
            int localX = (position >> 12) & 15;
            int localZ = (position >> 8) & 15;
            int y = position & 255;
            int dirtId = buffer.readByte();
            int gravelId = buffer.readByte();
            int stoneId = buffer.readByte();
            float height = buffer.readFloat();
            boolean mortar = buffer.readBoolean();
            int worldX = (chunkX << 4) + localX;
            int worldZ = (chunkZ << 4) + localZ;
            if (!world.blockExists(worldX, y, worldZ)) {
                continue;
            }
            TileEntity te = world.getTileEntity(worldX, y, worldZ);
            if (te instanceof TERoad) {
                TERoad road = (TERoad) te;
                road.setDirt(dirtId);
                road.setGravel(gravelId);
                road.setStone(stoneId);
                road.setHeight(height);
                road.setMortar(mortar);
                if (y < minY) {
                    minY = y;
                }
                if (y > maxY) {
                    maxY = y;
                }
            }
        }
        if (maxY >= 0) {
            world.markBlockRangeForRenderUpdate(chunkX << 4, minY, chunkZ << 4,
                    (chunkX << 4) + 15, maxY, (chunkZ << 4) + 15);
        }
    }

    @Override
    public void handleServerSide(EntityPlayer player) {
        // Server to client only.
    }
}
