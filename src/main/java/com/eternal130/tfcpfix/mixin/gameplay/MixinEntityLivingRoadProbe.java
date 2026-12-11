package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Handlers.EntityLivingHandler;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The road support material was probed a block below the feet and one block
 * north, so a road read the block next to it instead of the road underfoot.
 * Read the block just below the player instead; non-player entities keep the
 * original lookup.
 */
@Mixin(value = EntityLivingHandler.class, remap = false)
public class MixinEntityLivingRoadProbe {
    @Redirect(
            method = "onEntityLivingUpdate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;getBlock(III)Lnet/minecraft/block/Block;",
                    ordinal = 1,
                    remap = true),
            remap = false,
            require = 1)
    private Block tfcpfix$probeUnderfoot(World world, int x, int y, int z,
            LivingUpdateEvent event) {
        EntityLivingBase entity = event.entityLiving;
        if (entity instanceof EntityPlayer) {
            return world.getBlock(MathHelper.floor_double(entity.posX),
                    MathHelper.floor_double(entity.posY - 0.05D),
                    MathHelper.floor_double(entity.posZ));
        }
        return world.getBlock(x, y, z);
    }
}
