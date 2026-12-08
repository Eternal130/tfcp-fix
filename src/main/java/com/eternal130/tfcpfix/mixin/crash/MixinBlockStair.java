package com.eternal130.tfcpfix.mixin.crash;

import java.util.List;

import com.dunk.tfc.Blocks.BlockStair;
import com.dunk.tfc.TileEntities.TEPartial;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A stair stores its shape in a {@code TEPartial}. A saved position can hold a
 * different kind of tile entity, or none at all, so the shape readers must
 * treat anything else as an unknown shape instead of casting it.
 */
@Mixin(value = BlockStair.class, remap = false)
public class MixinBlockStair {
    /**
     * Returns the stair shape owner, or null when the position holds another
     * tile entity or no tile entity.
     */
    @Unique
    private static TEPartial getPartial(IBlockAccess world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(x, y, z);
        return tile instanceof TEPartial ? (TEPartial) tile : null;
    }

    /**
     * Reports an unknown shape as not solid on any side.
     */
    @Inject(
            method = "isSideSolid(Lnet/minecraft/world/IBlockAccess;IIILnet/minecraftforge/common/util/ForgeDirection;)Z",
            at = @At("HEAD"),
            cancellable = true)
    private void tfcpfix$guardSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side,
            CallbackInfoReturnable<Boolean> cir) {
        if (getPartial(world, x, y, z) == null) {
            cir.setReturnValue(false);
        }
    }

    /**
     * Adds no collision boxes for an unknown shape. This five-argument
     * overload is TFC-specific despite sharing the vanilla method name; only
     * the seven-argument override is a vanilla {@code Block} method.
     */
    @Inject(
            method = "addCollisionBoxesToList(Lnet/minecraft/world/World;IIILjava/util/List;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private void tfcpfix$guardCustomCollisionBoxes(World world, int x, int y, int z, List<?> boxes,
            CallbackInfo ci) {
        if (getPartial(world, x, y, z) == null) {
            ci.cancel();
        }
    }

    /**
     * Adds no collision boxes for an unknown shape through the vanilla
     * {@code Block} override.
     */
    @Inject(
            method = "addCollisionBoxesToList(Lnet/minecraft/world/World;IIILnet/minecraft/util/AxisAlignedBB;Ljava/util/List;Lnet/minecraft/entity/Entity;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = true)
    private void tfcpfix$guardCollisionBoxes(World world, int x, int y, int z, AxisAlignedBB bounds,
            List<?> boxes, Entity entity, CallbackInfo ci) {
        if (getPartial(world, x, y, z) == null) {
            ci.cancel();
        }
    }
}
