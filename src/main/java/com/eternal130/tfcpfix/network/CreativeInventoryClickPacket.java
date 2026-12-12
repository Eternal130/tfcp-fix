package com.eternal130.tfcpfix.network;

import com.dunk.tfc.Containers.ContainerPlayerTFC;
import com.dunk.tfc.Handlers.Network.AbstractPacket;
import com.dunk.tfc.TerraFirmaCraft;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.entity.player.EntityPlayer;

/**
 * Replays a creative-inventory player-slot click on the server. TFC's creative
 * GUI performs those clicks locally and only sends the clothing array in
 * {@code ExtraItemsPacket}, so the server's main inventory would otherwise
 * keep the equipped item and hand a copy back on the next sync.
 */
public class CreativeInventoryClickPacket extends AbstractPacket {
    private int slot;
    private int button;
    private int mode;

    public CreativeInventoryClickPacket() {
    }

    public CreativeInventoryClickPacket(int slot, int button, int mode) {
        this.slot = slot;
        this.button = button;
        this.mode = mode;
    }

    @Override
    public void encodeInto(ChannelHandlerContext ctx, ByteBuf buffer) {
        buffer.writeInt(slot);
        buffer.writeInt(button);
        buffer.writeInt(mode);
    }

    @Override
    public void decodeInto(ChannelHandlerContext ctx, ByteBuf buffer) {
        slot = buffer.readInt();
        button = buffer.readInt();
        mode = buffer.readInt();
    }

    @Override
    public void handleClientSide(EntityPlayer player) {
        // Client-to-server only.
    }

    @Override
    public void handleServerSide(EntityPlayer player) {
        if (player == null || !(player.inventoryContainer instanceof ContainerPlayerTFC)) {
            return;
        }
        try {
            if (slot >= 0 && slot < player.inventoryContainer.inventorySlots.size()
                    && button >= 0 && button <= 10 && mode >= 0 && mode <= 6) {
                player.inventoryContainer.slotClick(slot, button, mode, player);
                player.inventory.markDirty();
            }
        } catch (RuntimeException e) {
            TerraFirmaCraft.LOG.error("[TFCPFix] creative clothing click failed", e);
        }
    }
}
