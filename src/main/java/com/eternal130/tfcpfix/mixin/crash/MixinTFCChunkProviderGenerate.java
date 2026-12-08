package com.eternal130.tfcpfix.mixin.crash;

import java.util.List;

import com.dunk.tfc.WorldGen.TFCChunkProviderGenerate;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.World;
import net.minecraft.world.gen.ChunkProviderGenerate;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * The target replaces the vanilla creature list with an empty list, so the
 * spawn check never sees a spawnable creature and hostile mobs stop spawning.
 * The overwrite restores the lookup from the generator superclass.
 */
@Mixin(value = TFCChunkProviderGenerate.class, remap = false)
public abstract class MixinTFCChunkProviderGenerate extends ChunkProviderGenerate {
    protected MixinTFCChunkProviderGenerate(World world, long seed, boolean mapFeatures) {
        super(world, seed, mapFeatures);
    }

    /**
     * Returns the vanilla creature list for the biome at the given position.
     *
     * @author TFCP Fix
     * @reason The empty list in the target disables natural hostile spawning.
     */
    @Overwrite(remap = true)
    public List getPossibleCreatures(EnumCreatureType type, int x, int y, int z) {
        return super.getPossibleCreatures(type, x, y, z);
    }
}
