package com.eternal130.tfcpfix.gameplay;

import java.lang.reflect.Field;
import java.util.Random;

import com.dunk.tfc.Handlers.Network.ItemPotterySmashPacket;
import com.dunk.tfc.Items.Tools.ItemCustomBucket;
import com.dunk.tfc.Items.Tools.ItemCustomBucketHoney;
import com.dunk.tfc.Items.Tools.ItemCustomBucketMilk;
import com.dunk.tfc.Items.Tools.ItemPlasterBucket;
import com.dunk.tfc.api.TFCItems;

import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class CeramicBucketSmashTest {
    private Item[] ceramicBuckets;
    private Item woodenBucket;
    private Item[] originalClayBuckets;
    private Item originalWoodenBucket;

    @Before
    public void installBucketItems() {
        originalClayBuckets = new Item[] {
                TFCItems.clayBucketEmpty, TFCItems.clayBucketWater, TFCItems.clayBucketSaltWater,
                TFCItems.clayBucketMilk, TFCItems.clayBucketPlaster, TFCItems.clayBucketGypsum,
                TFCItems.clayBucketVinegar, TFCItems.clayBucketPitch, TFCItems.clayBucketHoney};
        originalWoodenBucket = TFCItems.woodenBucketEmpty;
        ceramicBuckets = new Item[] {
                new Item(), new Item(), new Item(), new Item(), new Item(),
                new Item(), new Item(), new Item(), new Item()};
        TFCItems.clayBucketEmpty = ceramicBuckets[0];
        TFCItems.clayBucketWater = ceramicBuckets[1];
        TFCItems.clayBucketSaltWater = ceramicBuckets[2];
        TFCItems.clayBucketMilk = ceramicBuckets[3];
        TFCItems.clayBucketPlaster = ceramicBuckets[4];
        TFCItems.clayBucketGypsum = ceramicBuckets[5];
        TFCItems.clayBucketVinegar = ceramicBuckets[6];
        TFCItems.clayBucketPitch = ceramicBuckets[7];
        TFCItems.clayBucketHoney = ceramicBuckets[8];
        woodenBucket = new Item();
        TFCItems.woodenBucketEmpty = woodenBucket;
    }

    @After
    public void clearBucketItems() {
        // Restore the sentinels exactly; null fields would make
        // isCeramicBucket(null) true for a later test.
        TFCItems.clayBucketEmpty = originalClayBuckets[0];
        TFCItems.clayBucketWater = originalClayBuckets[1];
        TFCItems.clayBucketSaltWater = originalClayBuckets[2];
        TFCItems.clayBucketMilk = originalClayBuckets[3];
        TFCItems.clayBucketPlaster = originalClayBuckets[4];
        TFCItems.clayBucketGypsum = originalClayBuckets[5];
        TFCItems.clayBucketVinegar = originalClayBuckets[6];
        TFCItems.clayBucketPitch = originalClayBuckets[7];
        TFCItems.clayBucketHoney = originalClayBuckets[8];
        TFCItems.woodenBucketEmpty = originalWoodenBucket;
    }

    @Test
    public void nineCeramicBucketsAreSmashable() {
        for (Item bucket : ceramicBuckets) {
            Assert.assertTrue("ceramic bucket was rejected", CeramicBucketSmash.isCeramicBucket(bucket));
            Assert.assertTrue("ceramic bucket stack was rejected", CeramicBucketSmash.canSmash(new ItemStack(bucket)));
        }
    }

    @Test
    public void woodenEmptyAndUnknownItemsAreRejected() {
        Assert.assertFalse("wooden bucket must not smash", CeramicBucketSmash.isCeramicBucket(woodenBucket));
        Assert.assertFalse("wooden bucket stack must not smash",
                CeramicBucketSmash.canSmash(new ItemStack(woodenBucket)));
        Assert.assertFalse("null item must not smash", CeramicBucketSmash.isCeramicBucket(null));
        Assert.assertFalse("null stack must not smash", CeramicBucketSmash.canSmash(null));
        Assert.assertFalse("unknown item must not smash", CeramicBucketSmash.isCeramicBucket(new Item()));
    }

    @Test
    public void bucketFamilyCheckCoversTheFourSharedClasses() {
        Assert.assertTrue("shared bucket class",
                CeramicBucketSmash.isBucketItem(new ItemCustomBucket(Blocks.air)));
        Assert.assertTrue("milk bucket class",
                CeramicBucketSmash.isBucketItem(new ItemCustomBucketMilk()));
        Assert.assertTrue("honey bucket class",
                CeramicBucketSmash.isBucketItem(new ItemCustomBucketHoney()));
        Assert.assertTrue("plaster bucket class",
                CeramicBucketSmash.isBucketItem(new ItemPlasterBucket()));
        Assert.assertFalse("plain item is not a bucket",
                CeramicBucketSmash.isBucketItem(new Item()));
        Assert.assertFalse("null item is not a bucket", CeramicBucketSmash.isBucketItem(null));
    }

    @Test
    public void smashPacketCarriesTheItemIdAndLandingPoint() throws Exception {
        Item bucket = ceramicBuckets[0];
        ItemPotterySmashPacket packet = CeramicBucketSmash.smashPacket(new ItemStack(bucket), 1.5, 64.25, -3.75);
        Assert.assertEquals(Item.getIdFromItem(bucket), readInt(packet, "itemId"));
        Assert.assertEquals(1.5, readDouble(packet, "x"), 0.0);
        Assert.assertEquals(64.25, readDouble(packet, "y"), 0.0);
        Assert.assertEquals(-3.75, readDouble(packet, "z"), 0.0);
    }

    @Test
    public void smashSoundUsesTheCeramicPitchRange() {
        Assert.assertEquals(1.0f, CeramicBucketSmash.SOUND_VOLUME, 0.0f);
        Random expected = new Random(1234L);
        Assert.assertEquals(0.8f + expected.nextFloat() * 0.4f,
                CeramicBucketSmash.smashPitch(new Random(1234L)), 0.0f);
        Random random = new Random(99L);
        for (int i = 0; i < 64; i++) {
            float pitch = CeramicBucketSmash.smashPitch(random);
            Assert.assertTrue("pitch below the ceramic range", pitch >= 0.8f);
            Assert.assertTrue("pitch above the ceramic range", pitch <= 1.2f);
        }
    }

    private static int readInt(Object target, String name) throws Exception {
        Field field = ItemPotterySmashPacket.class.getDeclaredField(name);
        field.setAccessible(true);
        return field.getInt(target);
    }

    private static double readDouble(Object target, String name) throws Exception {
        Field field = ItemPotterySmashPacket.class.getDeclaredField(name);
        field.setAccessible(true);
        return field.getDouble(target);
    }
}
