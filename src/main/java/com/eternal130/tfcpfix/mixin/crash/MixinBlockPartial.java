package com.eternal130.tfcpfix.mixin.crash;

import com.dunk.tfc.Blocks.BlockPartial;
import com.dunk.tfc.TileEntities.TEPartial;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * A partial block stores its material in a {@code TEPartial}. A saved position
 * can hold a different tile entity, so the fire lookups must not cast it.
 */
@Mixin(value = BlockPartial.class, remap = false)
public class MixinBlockPartial {
    /**
     * Reads flammability only from a stair or slab shape.
     *
     * @author TFCP Fix
     * @reason A position with another tile entity must report no flammability
     *         instead of throwing a class-cast exception.
     */
    @Overwrite
    public int getFlammability(IBlockAccess world, int x, int y, int z, ForgeDirection face) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TEPartial) {
            TEPartial te = (TEPartial) tile;
            if (te.typeID >= 0) {
                return Blocks.fire.getFlammability(Block.getBlockById(te.typeID));
            }
        }
        return 0;
    }

    /**
     * Reads fire spread only from a stair or slab shape.
     *
     * @author TFCP Fix
     * @reason A position with another tile entity must report no fire spread
     *         instead of throwing a class-cast exception.
     */
    @Overwrite
    public int getFireSpreadSpeed(IBlockAccess world, int x, int y, int z, ForgeDirection face) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TEPartial) {
            TEPartial te = (TEPartial) tile;
            if (te.typeID >= 0) {
                return Blocks.fire.getEncouragement(Block.getBlockById(te.typeID));
            }
        }
        return 0;
    }
}
