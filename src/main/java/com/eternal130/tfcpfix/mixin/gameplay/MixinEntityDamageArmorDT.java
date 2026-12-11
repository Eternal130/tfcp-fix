package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Core.Player.FoodStatsTFC;
import com.dunk.tfc.Core.TFC_Core;
import com.dunk.tfc.Entities.EntityJavelin;
import com.dunk.tfc.Entities.Mobs.EntityHorseTFC;
import com.dunk.tfc.Handlers.EntityDamageHandler;
import com.dunk.tfc.api.Entities.IAnimal;
import com.dunk.tfc.api.Enums.EnumDamageType;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Cactus damage is not in the damage-type list that runs the TFC armour pass,
 * so it bypassed armour durability entirely. Add it to the list and keep the
 * rest of the handler unchanged. Berry bushes and cacti also have no attacker,
 * so the armour direction calculation needs the victim as a fallback.
 */
@Mixin(value = EntityDamageHandler.class, remap = false)
public abstract class MixinEntityDamageArmorDT {
    @Shadow(remap = false)
    protected abstract void handleAnimalAttacked(EntityLivingBase entity, DamageSource source,
            LivingHurtEvent event);

    @Shadow(remap = false)
    protected abstract int applyArmorCalculations(EntityLivingBase entity, DamageSource source,
            float originalDamage);

    @Shadow(remap = false)
    private void handleWounds(EntityPlayer player, float damage, DamageSource source,
            EnumDamageType damageType) {
        throw new AssertionError();
    }

    /**
     * Runs the TFC armor calculation for cactus damage as well. Every earlier
     * branch and the arrow/javelin handling stay in their original order.
     *
     * @author TFCP Fix
     * @reason Cactus damage skipped the TFC armor durability calculation.
     */
    @SubscribeEvent
    @Overwrite(remap = false)
    public void onEntityHurt(LivingHurtEvent event) {
        EntityLivingBase entity = event.entityLiving;

        if (event.source == DamageSource.fall && entity instanceof EntityHorseTFC
                && entity.fallDistance > 1) {
            entity.fallDistance--;
            if (entity.riddenByEntity != null && entity.riddenByEntity instanceof EntityPlayer
                    && ((EntityPlayer) entity.riddenByEntity).capabilities.isCreativeMode) {
                entity.fallDistance = 0;
            }
        }

        if (entity instanceof EntityPlayer) {
            float curMaxHealth = (float) ((EntityPlayer) entity)
                    .getEntityAttribute(SharedMonsterAttributes.maxHealth).getAttributeValue();
            float newMaxHealth = FoodStatsTFC.getMaxHealth((EntityPlayer) entity);
            float h = ((EntityPlayer) entity).getHealth();
            if (newMaxHealth != curMaxHealth) {
                ((EntityPlayer) entity).getEntityAttribute(SharedMonsterAttributes.maxHealth)
                        .setBaseValue(newMaxHealth);
            }
            if (newMaxHealth < h) {
                ((EntityPlayer) entity).setHealth(newMaxHealth);
            }
        }

        if (entity instanceof IAnimal) {
            handleAnimalAttacked(entity, event.source, event);
        }

        if (event.source == DamageSource.onFire) {
            event.ammount = 50;
        } else if (event.source == DamageSource.fall) {
            float healthMod = TFC_Core.getEntityMaxHealth(entity) / 1000f;
            event.ammount *= 80 * healthMod;
            if (entity instanceof EntityPlayer && !entity.worldObj.isRemote) {
                handleWounds((EntityPlayer) entity, event.ammount, event.source,
                        EnumDamageType.CRUSHING);
            }
        } else if (event.source == DamageSource.drown) {
            event.ammount = 50;
        } else if (event.source == DamageSource.lava) {
            event.ammount = 100;
        } else if (event.source == DamageSource.inWall) {
            event.ammount = 100;
        } else if (event.source == DamageSource.fallingBlock) {
            event.ammount = 100;
        } else if (event.source.isExplosion()) {
            event.ammount *= 30;
        } else if (event.source == DamageSource.magic && entity.getHealth() > 25) {
            event.ammount = 25;
        } else if (("player".equals(event.source.damageType)
                || "mob".equals(event.source.damageType)
                || "arrow".equals(event.source.damageType)
                || "cactus".equals(event.source.damageType)) && !event.source.isUnblockable()) {
            event.ammount = applyArmorCalculations(entity, event.source, event.ammount);
            if ("arrow".equals(event.source.damageType)) {
                Entity e = ((EntityDamageSourceIndirect) event.source).getSourceOfDamage();
                if (e instanceof EntityJavelin) {
                    ((EntityJavelin) e).setDamageTaken((short) (((EntityJavelin) e).damageTaken + 10));
                    if (((EntityJavelin) e).damageTaken >= ((EntityJavelin) e).pickupItem
                            .getMaxDamage()) {
                        e.setDead();
                    }
                }
            }
        }
    }

    /**
     * Berry bushes and cacti produce damage without a source entity. Use the
     * victim as the reference instead of dereferencing null.
     */
    @Redirect(
            method = "applyArmorCalculations",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/DamageSource;getSourceOfDamage()"
                            + "Lnet/minecraft/entity/Entity;",
                    remap = true),
            remap = false,
            require = 1)
    private Entity tfcpfix$fallbackToVictim(DamageSource source, EntityLivingBase entity) {
        Entity attacker = source.getSourceOfDamage();
        return attacker != null ? attacker : entity;
    }
}
