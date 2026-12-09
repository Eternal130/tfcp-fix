package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.Blocks.Vanilla.BlockCustomLeaves;
import com.dunk.tfc.TerraFirmaCraft;
import com.eternal130.tfcpfix.core.FancyLeafJitter;
import net.minecraft.client.Minecraft;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * Fancy graphics gives every leaf position a small brightness offset so the
 * canopy does not look flat. The offset is derived from the coordinates
 * without allocating or seeding Random objects.
 */
@Mixin(value = BlockCustomLeaves.class, remap = false)
public class MixinBlockCustomLeavesColor {
    /**
     * @author TFCP Fix
     * @reason Fancy leaf colour jitter must not allocate two Random objects per lookup.
     */
    @Overwrite(remap = true)
    public int colorMultiplier(IBlockAccess bAccess, int x, int y, int z) {
        int colour = TerraFirmaCraft.proxy.foliageColorMultiplier(bAccess, x, y, z);
        if (Minecraft.getMinecraft().gameSettings.fancyGraphics) {
            return FancyLeafJitter.apply(colour, x, y, z);
        }
        return colour;
    }
}
