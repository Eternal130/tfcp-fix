package com.eternal130.tfcpfix.mixin.crash;

import java.util.Random;

import com.dunk.tfc.Blocks.Terrain.BlockGrass;
import com.dunk.tfc.Core.TFC_Climate;
import com.dunk.tfc.Core.TFC_Core;
import com.dunk.tfc.api.TFCBlocks;
import com.dunk.tfc.api.Constant.Global;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Grass has two conversion cycles that can repeat forever. Grass under a block
 * whose bottom face is solid (leaf litter is one) dies in {@code updateTick},
 * but {@code spreadGrass} can put grass back on the same column, and dry grass
 * below freezing turns back into normal grass only to freeze again on the next
 * random tick. Both cycles send block and render updates on every pass.
 */
@Mixin(value = BlockGrass.class, remap = false)
public class MixinBlockGrass {
    /**
     * Keeps dry grass dry while the temperature is at or below freezing. The
     * first branch of {@code updateTick} turns grass into dry grass in that
     * temperature range (or under snow), so converting it back only re-arms
     * that branch and the block flips on every random tick. The conversion is
     * the only call to {@code getTypeForGrassFromSoil} in {@code updateTick};
     * cancelling it when the temperature is still at or below 0 C leaves every
     * other branch of the method untouched.
     */
    @Inject(
            method = "updateTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/dunk/tfc/Core/TFC_Core;getTypeForGrassFromSoil(Lnet/minecraft/block/Block;)Lnet/minecraft/block/Block;"),
            cancellable = true,
            remap = true)
    private void tfcpfix$keepDryGrassBelowFreezing(World world, int i, int j, int k, Random rand, CallbackInfo ci) {
        if (TFC_Climate.getHeightAdjustedTemp(world, i, j, k) <= 0) {
            ci.cancel();
        }
    }

    /**
     * Spreads grass to nearby dirt, clay and peat. A target column is skipped
     * when grass cannot live there, so the next tick cannot turn the new grass
     * back into dirt.
     *
     * @author TFCP Fix
     * @reason Do not spread grass onto a column where it would immediately die.
     */
    @Overwrite
    public void spreadGrass(World world, int i, int j, int k, Random rand) {
        BlockGrass self = (BlockGrass) (Object) this;
        for (int var6 = 0; var6 < 4; ++var6) {
            int x = i + rand.nextInt(3) - 1;
            int z = k + rand.nextInt(3) - 1;
            if (world.blockExists(x, Global.SEALEVEL, z)) {
                int y = self.getTopSolidBlock(world, x, z);

                if (y > 0 && canGrassLive(world, x, y, z)) {
                    float rain = TFC_Climate.getRainfall(world, x, y, z);
                    Block id = world.getBlock(x, y, z);
                    int meta = world.getBlockMetadata(x, y, z);

                    // Spread to other blocks
                    if (TFC_Core.isDirt(id) && rand.nextInt(10) == 0) {
                        world.setBlock(x, y, z, TFC_Core.getTypeForGrassWithRainByBlock(id, rain), meta, 0x2);
                    } else if (TFC_Core.isClay(id) && rand.nextInt(10) == 0) {
                        world.setBlock(x, y, z, TFC_Core.getTypeForClayGrass(meta), meta, 0x2);
                    } else if (TFC_Core.isPeat(id) && rand.nextInt(10) == 0) {
                        world.setBlock(x, y, z, TFCBlocks.peatGrass, 0, 0x2);
                    }
                }
            }
        }
    }

    /**
     * Whether grass at (x, y, z) survives its own {@code updateTick}: the block
     * above must not be solid on its bottom face, which is the death condition
     * of that method mirrored here.
     */
    @Unique
    private static boolean canGrassLive(World world, int x, int y, int z) {
        return !world.getBlock(x, y + 1, z).isSideSolid(world, x, y + 1, z, ForgeDirection.DOWN);
    }
}
