package com.eternal130.tfcpfix.mixin.crash;

import java.util.ArrayList;

import com.dunk.tfc.Blocks.Flora.BlockMangroveRoot;
import net.minecraft.util.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * An axe harvest of a mangrove root reads the root path with
 * {@code TEVectorStructure.getVectorStructureStart()} and asks for the list
 * size. The tile entity can return null for that list, which threw a null
 * pointer exception while the block was being removed. The reference change
 * checks the list first and counts zero roots when it is missing, so the
 * normal drop path still runs.
 */
@Mixin(value = BlockMangroveRoot.class, remap = false)
public class MixinBlockMangroveRoot {
    @Redirect(
            method = "harvestBlock(Lnet/minecraft/world/World;Lnet/minecraft/entity/player/EntityPlayer;IIII)V",
            at = @At(value = "INVOKE", target = "Ljava/util/ArrayList;size()I"),
            remap = true)
    private int tfcpfix$countRootStart(ArrayList<Vec3> rootStart) {
        return rootStart == null ? 0 : rootStart.size();
    }
}
