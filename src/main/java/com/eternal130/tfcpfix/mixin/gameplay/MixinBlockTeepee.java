package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Blocks.BlockTerra;
import com.dunk.tfc.Blocks.Devices.BlockTeepee;

import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;

/**
 * The tent inherits the default rock normal-cube flag even though its collision
 * box is empty. A mob standing in a tent block therefore took in-wall damage
 * every tick. The tent is not a normal cube.
 *
 * <p>The mixin extends the block's own superclass so the compiler resolves the
 * inherited vanilla method and the reobfuscated mixin method takes the SRG name
 * of that override.
 */
@Mixin(value = BlockTeepee.class, remap = false)
public abstract class MixinBlockTeepee extends BlockTerra {
    protected MixinBlockTeepee() {
        super();
    }

    @Override
    public boolean isNormalCube() {
        return false;
    }

    @Override
    public boolean isNormalCube(IBlockAccess world, int x, int y, int z) {
        return false;
    }
}
