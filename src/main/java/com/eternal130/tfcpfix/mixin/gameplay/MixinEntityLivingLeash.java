package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Entities.Mobs.EntityHorseTFC;
import com.dunk.tfc.Handlers.EntityLivingHandler;

import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A tethered animal that dies leaves the lead attached to its fence knot, so
 * the knot keeps a dangling lead that cannot be recovered. Drop the lead on the
 * server when the dying entity is a living animal tied to a knot. TFC horses
 * keep their own lead drop table and are skipped.
 */
@Mixin(value = EntityLivingHandler.class, remap = false)
public class MixinEntityLivingLeash {
    @Inject(method = "onEntityDeath", at = @At("HEAD"), remap = false, require = 1)
    private void tfcpfix$dropKnotLead(LivingDeathEvent event, CallbackInfo ci) {
        EntityLivingBase entity = event.entityLiving;
        if (entity == null || entity.worldObj == null || entity.worldObj.isRemote) {
            return;
        }
        if (!(entity instanceof EntityLiving) || entity instanceof EntityHorseTFC) {
            return;
        }
        EntityLiving living = (EntityLiving) entity;
        if (living.getLeashed() && living.getLeashedToEntity() instanceof EntityLeashKnot) {
            living.clearLeashed(true, true);
        }
    }
}
