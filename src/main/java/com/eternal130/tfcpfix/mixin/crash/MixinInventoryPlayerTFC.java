package com.eternal130.tfcpfix.mixin.crash;

import com.dunk.tfc.TerraFirmaCraft;
import com.dunk.tfc.Core.Player.InventoryPlayerTFC;
import com.dunk.tfc.Core.Player.PlayerManagerTFC;
import com.dunk.tfc.Handlers.Network.AbstractPacket;
import com.dunk.tfc.Handlers.Network.PlayerUpdatePacket;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

/**
 * TFC+ releases the clothing wet-lock in this method before locating the target
 * inventory. Its original code also returned early when a clothing slot was
 * cleared with a null or empty stack, which left the old clothing stack on the
 * server while the client showed an empty slot. This overwrite keeps the
 * wet-lock handshake and always writes the requested stack.
 */
@Mixin(value = InventoryPlayerTFC.class, remap = false)
public abstract class MixinInventoryPlayerTFC extends InventoryPlayer {
    @Shadow
    public ItemStack[] extraEquipInventory;

    protected MixinInventoryPlayerTFC(EntityPlayer player) {
        super(player);
    }

    /**
     * Writes the requested stack into the main, armor, or extra-equipment
     * inventory after handling the clothing wet-lock handshake.
     *
     * @author TFCP Fix
     * @reason Always clear the target slot, including clothing slots.
     */
    @Overwrite(remap = true)
    public void setInventorySlotContents(int par1, ItemStack par2ItemStack) {
        PlayerManagerTFC manager = PlayerManagerTFC.getInstance();
        if (manager.getPlayerInfoFromName(player.getDisplayName()) != null
                && manager.getPlayerInfoFromName(player.getDisplayName()).clothingWetLock) {
            manager.getPlayerInfoFromName(player.getDisplayName()).clothingWetLock = false;
            AbstractPacket pkt1 = new PlayerUpdatePacket(player, 6);
            TerraFirmaCraft.PACKET_PIPELINE.sendToServer(pkt1);
        }

        ItemStack[] aitemstack = this.mainInventory;
        if (par1 >= this.mainInventory.length + this.extraEquipInventory.length) {
            par1 -= this.mainInventory.length + this.extraEquipInventory.length;
            aitemstack = this.armorInventory;
        } else if (par1 >= this.mainInventory.length) {
            par1 -= aitemstack.length;
            aitemstack = this.extraEquipInventory;
        }
        aitemstack[par1] = par2ItemStack;
    }
}
