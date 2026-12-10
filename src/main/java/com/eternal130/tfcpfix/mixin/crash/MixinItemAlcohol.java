package com.eternal130.tfcpfix.mixin.crash;

import java.util.Random;

import com.dunk.tfc.Core.TFC_Core;
import com.dunk.tfc.Core.TFC_Time;
import com.dunk.tfc.Core.Player.FoodStatsTFC;
import com.dunk.tfc.Items.ItemAlcohol;
import com.dunk.tfc.Items.ItemDrink;
import com.eternal130.tfcpfix.core.DrinkSips;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

/**
 * TFC+ calculates the alcohol amount from the bottle's full volume even when
 * the player only takes a few sips. A single sip of a strong spirit therefore
 * applies the whole bottle's alcohol and can push the player straight past the
 * lethal sober-time threshold. The sip cap is applied before the parent drink
 * so the parent only consumes the sips that may actually be taken, and the
 * alcohol and experience are then scaled by the exact sip count recorded by
 * the drink model.
 */
@Mixin(value = ItemAlcohol.class, remap = false)
public abstract class MixinItemAlcohol extends ItemDrink {
    @Shadow
    private float alcoholContent;

    protected MixinItemAlcohol() {
        super(0);
    }

    /**
     * Drinks a bottle in full or in sips and applies alcohol, experience, and
     * effects for the amount actually consumed.
     *
     * @author TFCP Fix
     * @reason A partial or capped drink must not apply the alcohol of the full
     *         bottle, and the cap must be known before the parent consumes it.
     */
    @Overwrite
    protected ItemStack drinking(ItemStack is, World world, EntityPlayer player, int maxSips) {
        MixinItemDrinkAccess access = (MixinItemDrinkAccess) (Object) this;
        int cap = DrinkSips.cap(alcoholContent, getVolume());
        if (maxSips == -1 || maxSips > cap) {
            maxSips = cap;
        }
        is = super.drinking(is, world, player, maxSips);
        if (!world.isRemote) {
            int sips = 0;
            if (access.tfcpfix$canDrinkInParts()) {
                if (is != null && is.hasTagCompound()
                        && is.stackTagCompound.hasKey("SipsConsumed")) {
                    sips = is.stackTagCompound.getInteger("SipsConsumed");
                }
            } else {
                sips = (int) (getVolume() / 50f);
            }
            if (sips == 0) {
                return is;
            }
            int deltaDrink = sips * 50;
            // Give experience
            if (access.tfcpfix$tier() > 0 && !world.isRemote) {
                float xpCount = (float) (access.tfcpfix$tier() * access.tfcpfix$tier())
                        * (0.5f * (float) sips);
                int i = (int) xpCount;

                while (i > 0) {
                    int j = EntityXPOrb.getXPSplit(i);
                    i -= j;
                    world.spawnEntityInWorld(
                            new EntityXPOrb(world, player.posX, player.posY, player.posZ, j));
                }
            }
            Random rand = new Random();
            FoodStatsTFC fs = TFC_Core.getPlayerFoodStats(player);
            int time = 400 + rand.nextInt(1000);

            fs.consumeAlcohol(alcoholContent * ((float) deltaDrink / 250f));
            if (rand.nextInt(500 / sips) == 0) {
                player.addPotionEffect(new PotionEffect(8, time, 4));
            }
            if (rand.nextInt(500 / sips) == 0) {
                player.addPotionEffect(new PotionEffect(5, time, 4));
            }
            if (rand.nextInt(500 / sips) == 0) {
                player.addPotionEffect(new PotionEffect(8, time, 4));
            }
            if (rand.nextInt(500 / sips) == 0) {
                player.addPotionEffect(new PotionEffect(10, time, 4));
            }
            if (rand.nextInt(500 / sips) == 0) {
                player.addPotionEffect(new PotionEffect(12, time, 4));
            }
            if (rand.nextInt(900 / sips) == 0) {
                player.addPotionEffect(new PotionEffect(13, time, 4));
            }
            int levelMod = 250 * player.experienceLevel;
            if (fs.soberTime > TFC_Time.getTotalTicks() + 6000 + levelMod) {
                if (fs.soberTime > TFC_Time.getTotalTicks() + 10000 + levelMod) {
                    if (rand.nextInt(4) == 0) {
                        player.addPotionEffect(new PotionEffect(18, time, 4));
                    }
                    if (fs.soberTime > TFC_Time.getTotalTicks() + 14000 + levelMod) {
                        if (rand.nextInt(2) == 0) {
                            player.addPotionEffect(new PotionEffect(15, time, 4));
                        }
                        if (fs.soberTime > TFC_Time.getTotalTicks() + 16000 + levelMod) {
                            if (rand.nextInt(10) == 0) {
                                player.addPotionEffect(new PotionEffect(20, time, 4));
                            }
                        }
                        if (fs.soberTime > TFC_Time.getTotalTicks() + 24000 + levelMod
                                && !player.capabilities.isCreativeMode) {
                            fs.soberTime = 0;

                            player.attackEntityFrom(
                                    new DamageSource("alcohol").setDamageBypassesArmor().setDamageIsAbsolute(),
                                    player.getMaxHealth() * 1.1f);
                        }
                    }
                }
            }
            TFC_Core.setPlayerFoodStats(player, fs);
        }
        return is;
    }
}
