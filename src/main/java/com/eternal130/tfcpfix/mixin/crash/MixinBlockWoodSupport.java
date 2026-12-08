package com.eternal130.tfcpfix.mixin.crash;

import com.dunk.tfc.Blocks.BlockTerra;
import com.dunk.tfc.Blocks.BlockWoodSupport;
import com.dunk.tfc.api.TFCBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * A horizontal support beam is harvested into the matching vertical beam of
 * the same wood type. The last branch of the target always drops a third
 * vertical beam, so every other support loses its wood type. The fallback
 * branch must drop the harvested block instead.
 */
@Mixin(value = BlockWoodSupport.class, remap = false)
public abstract class MixinBlockWoodSupport extends BlockTerra {
    protected MixinBlockWoodSupport(Material material) {
        super(material);
    }

    /**
     * Drops the matching vertical beam for a horizontal support and the
     * harvested block itself for every other support type.
     *
     * @author TFCP Fix
     * @reason The fallback branch must preserve the harvested wood type.
     */
    @Overwrite(remap = true)
    public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
        Block self = (Block) (Object) this;
        if (self == TFCBlocks.woodSupportH) {
            dropBlockAsItem(world, x, y, z, new ItemStack(TFCBlocks.woodSupportV, 1, meta));
        } else if (self == TFCBlocks.woodSupportH2) {
            dropBlockAsItem(world, x, y, z, new ItemStack(TFCBlocks.woodSupportV2, 1, meta));
        } else {
            dropBlockAsItem(world, x, y, z, new ItemStack(self, 1, meta));
        }
    }
}
