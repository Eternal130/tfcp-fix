package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Blocks.BlockInvisible;
import com.dunk.tfc.Blocks.BlockWorldItem;
import com.dunk.tfc.Blocks.Flora.BlockBranch;
import com.dunk.tfc.Blocks.Flora.BlockLeafLitter;
import com.dunk.tfc.Blocks.Vanilla.BlockCustomSnow;
import com.dunk.tfc.api.TFCBlocks;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * TFC snow misses yew leaves, treats invisible tent blocks as valid supports,
 * follows replaceable water down to a lake bed and pins the snow next to
 * branches, loose items and leaf litter at one layer. The small predicates are
 * overwritten and the two support decisions in {@code updateTick} are
 * redirected, leaving the random tick logic untouched.
 */
@Mixin(value = BlockCustomSnow.class, remap = false)
public class MixinBlockCustomSnow {
    /**
     * Allows snow on yew leaves and rejects the invisible blocks used by tents
     * as a support.
     *
     * @author TFCP Fix
     * @reason The target omits yew leaves and accepts invisible tent blocks.
     */
    @Overwrite(remap = true)
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y - 1, z);

        if (block == TFCBlocks.pottery) {
            return false;
        }
        if (block instanceof BlockInvisible) {
            return false;
        }
        if (block == TFCBlocks.leaves || block == TFCBlocks.leaves2 || block == TFCBlocks.leaves3
                || block == TFCBlocks.thatch || block instanceof BlockBranch
                || block == TFCBlocks.ice || block == TFCBlocks.shrub) {
            return true;
        }
        return World.doesBlockHaveSolidTopSurface(world, x, y - 1, z);
    }

    /**
     * Water is replaceable, so the falling branch snow loop would walk down a
     * water column and replace the lake bed. Liquid blocks are no longer valid
     * targets.
     */
    @Redirect(
            method = "updateTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/block/Block;isReplaceable("
                            + "Lnet/minecraft/world/IBlockAccess;III)Z",
                    remap = false),
            remap = true,
            require = 1)
    private static boolean tfcpfix$skipLiquidReplacement(Block block, IBlockAccess access,
            int x, int y, int z) {
        return !block.getMaterial().isLiquid() && block.isReplaceable(access, x, y, z);
    }

    /**
     * Invisible tent blocks report every face as solid. Both the falling-snow
     * loop and the lateral spread loop must ignore such a support.
     */
    @Redirect(
            method = "updateTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;isSideSolid("
                            + "IIILnet/minecraftforge/common/util/ForgeDirection;)Z",
                    remap = false),
            remap = true,
            require = 2)
    private static boolean tfcpfix$rejectInvisibleSupport(World world, int x, int y, int z,
            ForgeDirection side) {
        return !(world.getBlock(x, y, z) instanceof BlockInvisible)
                && world.isSideSolid(x, y, z, side);
    }

    /**
     * Yew leaves grow snow like the other leaves. Branches, loose items and
     * leaf litter are not normal cubes but should not pin adjacent snow to one
     * layer.
     *
     * @author TFCP Fix
     * @reason The target omits yew leaves and rejects non-cube neighbours.
     */
    @Overwrite(remap = false)
    private boolean canAddSnowCheckNeighbors(World world, int x, int y, int z, int meta) {
        Block block = world.getBlock(x, y, z);

        if (block instanceof BlockInvisible) {
            return false;
        }
        if (block.getMaterial() == Material.snow) {
            return meta <= (world.getBlockMetadata(x, y, z) & 7);
        } else if (block == TFCBlocks.leaves || block == TFCBlocks.leaves2
                || block == TFCBlocks.leaves3) {
            return meta < 3;
        } else if (block instanceof BlockBranch || block instanceof BlockWorldItem
                || block instanceof BlockLeafLitter) {
            return meta < 3;
        } else if (block.isNormalCube()) {
            return meta < 6;
        } else {
            return false;
        }
    }
}
