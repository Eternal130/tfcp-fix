package com.eternal130.tfcpfix.gameplay;

import java.util.Random;

import com.dunk.tfc.Core.TFC_Sounds;
import com.dunk.tfc.Handlers.Network.ItemPotterySmashPacket;
import com.dunk.tfc.Items.Tools.ItemCustomBucket;
import com.dunk.tfc.Items.Tools.ItemCustomBucketHoney;
import com.dunk.tfc.Items.Tools.ItemCustomBucketMilk;
import com.dunk.tfc.Items.Tools.ItemPlasterBucket;
import com.dunk.tfc.TerraFirmaCraft;
import com.dunk.tfc.api.TFCBlocks;
import com.dunk.tfc.api.TFCItems;

import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * Shared landing-smash behavior for the ceramic bucket family. Wooden buckets
 * are instances of the same item classes, so the whitelist only accepts the
 * fired clay buckets and leaves every wooden bucket out.
 */
public final class CeramicBucketSmash {
    public static final float SOUND_VOLUME = 1.0f;
    public static final float SOUND_PITCH_MIN = 0.8f;
    public static final float SOUND_PITCH_RANGE = 0.4f;
    public static final int PACKET_RANGE = 32;

    private CeramicBucketSmash() {
    }

    /** Whether the item is one of the nine fired clay buckets. */
    public static boolean isCeramicBucket(Item item) {
        return item == TFCItems.clayBucketEmpty
                || item == TFCItems.clayBucketWater
                || item == TFCItems.clayBucketSaltWater
                || item == TFCItems.clayBucketMilk
                || item == TFCItems.clayBucketPlaster
                || item == TFCItems.clayBucketGypsum
                || item == TFCItems.clayBucketVinegar
                || item == TFCItems.clayBucketPitch
                || item == TFCItems.clayBucketHoney;
    }

    /** Whether the stack is a ceramic bucket that may break on landing. */
    public static boolean canSmash(ItemStack stack) {
        return stack != null && isCeramicBucket(stack.getItem());
    }

    /**
     * Whether the item belongs to one of the four shared bucket classes whose
     * smash interface is added by this feature. Wooden buckets use the same
     * classes, so a class check alone cannot decide whether a bucket smashes.
     */
    public static boolean isBucketItem(Item item) {
        return item instanceof ItemCustomBucket
                || item instanceof ItemCustomBucketMilk
                || item instanceof ItemCustomBucketHoney
                || item instanceof ItemPlasterBucket;
    }

    /**
     * Plays the ceramic break sound, sends the pottery smash packet and lets
     * the client spawn the clay dust.
     */
    public static void onSmashed(ItemStack stack, World world, double x, double y, double z) {
        if (!canSmash(stack)) {
            return;
        }
        world.playSoundEffect(x, y, z, TFC_Sounds.CERAMICBREAK, SOUND_VOLUME, smashPitch(world.rand));
        ItemPotterySmashPacket smashPkt = smashPacket(stack, x, y, z);
        TargetPoint tp = new TargetPoint(world.provider.dimensionId, x, y, z, PACKET_RANGE);
        TerraFirmaCraft.PACKET_PIPELINE.sendToAllAround(smashPkt, tp);
    }

    /** Spawns the clay dust ring used by the pottery smash animation. */
    public static void smashAnimate(World world, double x, double y, double z) {
        for (double i = 0; i < Math.PI * 2; i += Math.PI / 4) {
            world.spawnParticle("blockdust_" + Block.getIdFromBlock(TFCBlocks.pottery) + "_15", x, y, z,
                    Math.cos(i) * 0.2D, 0.15D + world.rand.nextDouble() * 0.1D, Math.sin(i) * 0.2D);
        }
    }

    /** The ceramic break pitch spread. */
    public static float smashPitch(Random random) {
        return SOUND_PITCH_MIN + random.nextFloat() * SOUND_PITCH_RANGE;
    }

    /** Builds the smash packet for the bucket item and its landing point. */
    public static ItemPotterySmashPacket smashPacket(ItemStack stack, double x, double y, double z) {
        return new ItemPotterySmashPacket(Item.getIdFromItem(stack.getItem()), x, y, z);
    }
}
