package com.eternal130.tfcpfix.mixin.crash;

import com.dunk.tfc.Blocks.Terrain.BlockStone;
import net.minecraft.block.Block;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keeps stone icon lookups from indexing the variant name array with metadata
 * that is outside the array. This can happen while a roof is rendered over
 * stone and the render position does not describe a valid stone variant.
 */
@Mixin(value = BlockStone.class, remap = false)
public abstract class MixinBlockStone {
    @Shadow
    protected String[] names;

    @Inject(
            method = "getIcon(Lnet/minecraft/world/IBlockAccess;IIII)Lnet/minecraft/util/IIcon;",
            at = @At("HEAD"),
            cancellable = true,
            remap = true)
    private void tfcpfix$guardIconLookup(IBlockAccess world, int x, int y, int z, int side,
            CallbackInfoReturnable<IIcon> cir) {
        int meta = world.getBlockMetadata(x, y, z);
        if (meta < 0 || meta >= this.names.length) {
            // Call through Block so the released jar maps the vanilla override.
            cir.setReturnValue(((Block) (Object) this).getIcon(side, meta));
        }
    }
}
