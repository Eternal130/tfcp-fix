package com.eternal130.tfcpfix.mixin.crash;

import com.dunk.tfc.TileEntities.TEDetailed;
import com.dunk.tfc.TileEntities.TEPartial;
import com.dunk.tfc.Tools.ChiselMode_Detailed;
import com.dunk.tfc.api.TFCBlocks;
import com.eternal130.tfcpfix.core.StairShape;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The detailed chisel mode refuses stairs before it reads their tile entity.
 * This mixin converts a stair into a detailed block with the stair's shape
 * and material, without carving and without consuming durability.
 */
@Mixin(value = ChiselMode_Detailed.class, remap = false)
public class MixinChiselMode_DetailedStairs {
    @Inject(method = "onUsedHandler", at = @At("HEAD"), cancellable = true)
    private void tfcpfix$convertStair(World world, EntityPlayer player, int x, int y, int z, Block id,
            int meta, int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
        if (id != TFCBlocks.stoneStairs || !(world.getTileEntity(x, y, z) instanceof TEPartial)) {
            return;
        }

        // Read the shape and the material before the block, and with it the
        // tile entity, is replaced.
        TEPartial tep = (TEPartial) world.getTileEntity(x, y, z);
        long shape = tep.extraData;
        short typeID = tep.typeID;
        byte metaID = tep.metaID;

        world.setBlock(x, y, z, TFCBlocks.detailed);
        TEDetailed te = (TEDetailed) world.getTileEntity(x, y, z);
        te.typeID = typeID;
        te.metaID = metaID;

        for (int subX = 0; subX < 8; subX++) {
            for (int subZ = 0; subZ < 8; subZ++) {
                for (int subY = 0; subY < 8; subY++) {
                    if (StairShape.hasVoxel(shape, subX, subY, subZ)) {
                        te.setBlock(subX, subY, subZ);
                        te.setQuad(subX, subY, subZ);
                    }
                }
            }
        }

        cir.setReturnValue(true);
    }
}
