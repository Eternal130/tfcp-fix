package com.eternal130.tfcpfix.mixin.gameplay.client;

import com.dunk.tfc.Blocks.Devices.BlockSluice;
import com.dunk.tfc.api.TFCBlocks;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives the sluice separate solid and translucent render passes. The wood is
 * drawn in pass 0 with its normal top texture and white tint; the water film
 * in SluiceWaterRenderer is drawn in pass 1.
 */
@Mixin(value = BlockSluice.class, remap = false)
public abstract class MixinBlockSluiceWater extends BlockContainer {
    protected MixinBlockSluiceWater() {
        super(Material.wood);
    }

    @Override
    public int getRenderBlockPass() {
        return 1;
    }

    @Override
    public boolean canRenderInPass(int pass) {
        return pass == 0 || pass == 1;
    }

    @Inject(method = "getIcon", at = @At("HEAD"), cancellable = true, remap = true)
    private void tfcpfix$woodTopIcon(int side, int meta, CallbackInfoReturnable<IIcon> cir) {
        if (side == 1 && (meta & 4) != 0) {
            cir.setReturnValue(TFCBlocks.woodSupportH.getIcon(side, 8));
        }
    }

    @Inject(method = "colorMultiplier", at = @At("HEAD"), cancellable = true, remap = true)
    private void tfcpfix$whiteWoodTint(IBlockAccess world, int x, int y, int z,
            CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(16777215);
    }
}
