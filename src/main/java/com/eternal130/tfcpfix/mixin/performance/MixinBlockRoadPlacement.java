package com.eternal130.tfcpfix.mixin.performance;

import com.dunk.tfc.Blocks.BlockRoad;
import com.dunk.tfc.Blocks.BlockTerraContainer;
import com.dunk.tfc.TileEntities.TERoad;
import com.dunk.tfc.api.TFCBlocks;
import com.eternal130.tfcpfix.core.RoadSyncAccess;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;

/**
 * A road block item carries no material data, so a directly placed road used
 * to render nothing until it was edited. Give it the first dirt type, or a
 * finished stone road for the stone road block, and sync the result.
 */
@Mixin(value = BlockRoad.class, remap = false)
public abstract class MixinBlockRoadPlacement extends BlockTerraContainer {
    protected MixinBlockRoadPlacement() {
        super();
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        super.onBlockPlacedBy(world, x, y, z, placer, stack);
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TERoad) {
            TERoad road = (TERoad) te;
            if (road.getDirtId() < 0) {
                road.setDirt(0);
                if ((Object) this == TFCBlocks.stoneRoad) {
                    road.setGravel(0);
                    road.setMortar(true);
                    road.setStone(0);
                    road.setHeight(1f);
                }
                ((RoadSyncAccess) road).tfcpfix$sync();
            }
        }
    }
}
