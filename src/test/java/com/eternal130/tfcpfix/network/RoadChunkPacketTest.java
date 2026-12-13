package com.eternal130.tfcpfix.network;

import com.dunk.tfc.TileEntities.TERoad;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;

import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pins the compact road-chunk wire format. The packet replaces one S35 per
 * road block, so the packing and the size guard must be exact.
 */
public class RoadChunkPacketTest {
    private static TERoad road(int x, int y, int z, int dirt, int gravel, int stone,
            float height, boolean mortar) {
        TERoad road = new TERoad();
        road.xCoord = x;
        road.yCoord = y;
        road.zCoord = z;
        road.setDirt(dirt);
        road.setGravel(gravel);
        road.setStone(stone);
        road.setHeight(height);
        road.setMortar(mortar);
        return road;
    }

    @Test
    public void entryPacksPositionAndSignedMaterials() {
        ByteBuf buffer = Unpooled.wrappedBuffer(RoadChunkPacket.encodeEntries(
                Collections.singletonList(road(5, 64, 10, 3, -1, 16, 0.5f, true))));

        Assert.assertEquals(1, buffer.readUnsignedShort());
        int position = buffer.readUnsignedShort();
        Assert.assertEquals(5, (position >> 12) & 15);
        Assert.assertEquals(10, (position >> 8) & 15);
        Assert.assertEquals(64, position & 255);
        Assert.assertEquals(3, buffer.readByte());
        Assert.assertEquals(-1, buffer.readByte());
        Assert.assertEquals(16, buffer.readByte());
        Assert.assertEquals(0.5f, buffer.readFloat(), 0f);
        Assert.assertTrue(buffer.readBoolean());
        Assert.assertFalse(buffer.isReadable());
    }

    @Test
    public void oversizedListKeepsTheFirstEntries() {
        List<TERoad> roads = new ArrayList<TERoad>();
        for (int i = 0; i < RoadChunkPacket.MAX_ROADS + 5; i++) {
            roads.add(road(i & 15, 60, (i >> 4) & 15, 0, -1, -1, 1f, false));
        }

        ByteBuf buffer = Unpooled.wrappedBuffer(RoadChunkPacket.encodeEntries(roads));
        Assert.assertEquals(RoadChunkPacket.MAX_ROADS, buffer.readUnsignedShort());
        Assert.assertEquals(RoadChunkPacket.MAX_ROADS * 10, buffer.readableBytes());
    }

    @Test
    public void headerAndEntriesSurviveEncodeDecode() {
        RoadChunkPacket original = new RoadChunkPacket(12, -7, Collections.singletonList(
                road(15, 255, 15, 0, -1, 0, 0.125f, false)));
        ByteBuf wire = Unpooled.buffer();
        original.encodeInto(null, wire);

        RoadChunkPacket decoded = new RoadChunkPacket();
        decoded.decodeInto(null, wire);
        ByteBuf second = Unpooled.buffer();
        decoded.encodeInto(null, second);

        wire.readerIndex(0);
        Assert.assertTrue(ByteBufUtil.equals(wire, second));
    }

    @Test
    public void oversizedDecodedLengthIsRejected() {
        ByteBuf wire = Unpooled.buffer();
        wire.writeInt(0);
        wire.writeInt(0);
        wire.writeInt(RoadChunkPacket.MAX_ENTRY_BYTES + 1);
        wire.writeBytes(new byte[RoadChunkPacket.MAX_ENTRY_BYTES + 1]);

        RoadChunkPacket packet = new RoadChunkPacket();
        packet.decodeInto(null, wire);

        ByteBuf output = Unpooled.buffer();
        packet.encodeInto(null, output);
        Assert.assertEquals(0, output.readInt());
        Assert.assertEquals(0, output.readInt());
        Assert.assertEquals(0, output.readInt());
        Assert.assertFalse(output.isReadable());
    }

    @Test
    public void truncatedDecodedPayloadIsRejected() {
        ByteBuf wire = Unpooled.buffer();
        wire.writeInt(0);
        wire.writeInt(0);
        wire.writeInt(10);
        wire.writeBytes(new byte[4]);

        RoadChunkPacket packet = new RoadChunkPacket();
        packet.decodeInto(null, wire);

        ByteBuf output = Unpooled.buffer();
        packet.encodeInto(null, output);
        Assert.assertEquals(0, output.readInt());
        Assert.assertEquals(0, output.readInt());
        Assert.assertEquals(0, output.readInt());
        Assert.assertFalse(output.isReadable());
    }
}
