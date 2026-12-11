package com.eternal130.tfcpfix.gameplay;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import com.dunk.tfc.api.Crafting.ClothingManager;
import com.dunk.tfc.api.Crafting.SewingPattern;
import com.dunk.tfc.api.Crafting.SewingRecipe;
import com.dunk.tfc.api.Interfaces.ISewable;
import com.dunk.tfc.api.TFCItems;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

/**
 * Pins the idempotent repair-registration path. The real {@code register()}
 * needs a world seed and clothing canvases, which a headless test JVM cannot
 * provide, so these tests drive the same purge-then-add path with explicit
 * stub recipes and assert on the real repair-spec table for content.
 */
public class SewingRepairsTest {
    private static final int ROUNDS = 200;
    private static final int RACE_REPAIRS = 20;

    private static final class StubCloth extends Item implements ISewable {
        private final boolean[][] alpha;

        StubCloth(int size) {
            alpha = new boolean[size][size];
            for (int x = 0; x < size; x++) {
                Arrays.fill(alpha[x], true);
            }
        }

        public ResourceLocation getFlatTexture() {
            return null;
        }

        public boolean[][] getClothingAlpha() {
            return alpha;
        }

        public Item setRepairCost(int cost) {
            return this;
        }

        public int getRepairCost() {
            return 0;
        }
    }

    private final StubCloth cloth = new StubCloth(32);

    private List<SewingRecipe> savedContents;
    private List<SewingRecipe> savedList;

    @Before
    public void snapshotRecipes() throws Exception {
        savedList = ClothingManager.getInstance().getRecipes();
        savedContents = new ArrayList<SewingRecipe>(savedList);
        savedList.clear();
    }

    @After
    public void restoreRecipes() throws Exception {
        setRecipeList(savedList);
        savedList.clear();
        savedList.addAll(savedContents);
    }

    @Test
    public void repeatedRegistrationKeepsRepairCountStable() {
        ClothingManager manager = ClothingManager.getInstance();
        // Normal recipes are registered once by the clothing setup and are
        // never re-added; only the repair batch is registered repeatedly.
        manager.addRecipe(stubRecipe(false));
        List<SewingRecipe> repairs = Arrays.asList(stubRecipe(true), stubRecipe(true));
        SewingRepairs.reregister(manager, repairs);
        int firstRepairs = countRepairs(manager);
        int firstTotal = manager.getRecipes().size();
        SewingRepairs.reregister(manager, repairs);
        Assert.assertEquals(firstRepairs, countRepairs(manager));
        Assert.assertEquals(firstTotal, manager.getRecipes().size());
        Assert.assertEquals(2, firstRepairs);
        Assert.assertEquals(3, firstTotal);
    }

    @Test
    public void sleevelessAndLeatherRepairsExistWithCorrectMaterials() throws Exception {
        // TFCItems fields stay null until game init, so the specs are keyed
        // by field name; resolving every name proves the outputs exist.
        List<SewingRepairs.RepairSpec> specs = SewingRepairs.repairSpecs();
        Assert.assertEquals(66, specs.size());
        assertRepairSpec(specs, "woolSleevelessShirt", 0);
        assertRepairSpec(specs, "silkSleevelessShirt", 1);
        assertRepairSpec(specs, "linenSleevelessShirt", 3);
        assertRepairSpec(specs, "cottonSleevelessShirt", 6);
        assertRepairSpec(specs, "leatherShorts", 2);
        assertRepairSpec(specs, "leatherCoif", 2);
        assertRepairSpec(specs, "leatherBoots", 2);
        for (SewingRepairs.RepairSpec spec : specs) {
            Assert.assertNotNull("unknown TFCItems field: " + spec.itemName(),
                    TFCItems.class.getField(spec.itemName()));
            Assert.assertTrue("patch out of range: " + spec.patch(),
                    spec.patch() >= 0 && spec.patch() <= 7);
        }
    }

    @Test
    public void concurrentRegisterWhileMatchingThrowsNothingAndConverges() throws Exception {
        final ClothingManager manager = ClothingManager.getInstance();
        // Simulate the post-mixin list so concurrent read-while-write is safe.
        setRecipeList(new CopyOnWriteArrayList<SewingRecipe>());
        manager.addRecipe(stubRecipe(false));
        final ItemStack[] probe = copyPieces(
                manager.getRecipes().get(0).getRequiredPieces());
        final List<SewingRecipe> repairs = new ArrayList<SewingRecipe>();
        for (int i = 0; i < RACE_REPAIRS; i++) {
            repairs.add(stubRecipe(true));
        }
        SewingRepairs.reregister(manager, repairs);

        final CountDownLatch start = new CountDownLatch(1);
        final AtomicReference<Throwable> failure = new AtomicReference<Throwable>();
        final AtomicInteger maxRepairs = new AtomicInteger(0);
        Thread writer = new Thread(new Runnable() {
            public void run() {
                try {
                    start.await();
                    for (int i = 0; i < ROUNDS; i++) {
                        SewingRepairs.reregister(manager, repairs);
                    }
                } catch (Throwable t) {
                    failure.compareAndSet(null, t);
                }
            }
        });
        Thread writerTwo = new Thread(new Runnable() {
            public void run() {
                try {
                    start.await();
                    for (int i = 0; i < ROUNDS; i++) {
                        // Second racing registration: without an atomic
                        // purge-then-add window the two writers interleave
                        // and leave duplicate repair recipes behind.
                        SewingRepairs.reregister(manager, repairs);
                    }
                } catch (Throwable t) {
                    failure.compareAndSet(null, t);
                }
            }
        });
        Thread reader = new Thread(new Runnable() {
            public void run() {
                try {
                    start.await();
                    for (int i = 0; i < ROUNDS; i++) {
                        manager.findMatchingRecipeIndex(copyPieces(probe));
                        manager.getRecipeByIndex(0);
                        manager.getRecipes().size();
                        noteMax(maxRepairs, countRepairs(manager));
                    }
                } catch (Throwable t) {
                    failure.compareAndSet(null, t);
                }
            }
        });
        writer.start();
        writerTwo.start();
        reader.start();
        start.countDown();
        writer.join();
        writerTwo.join();
        reader.join();
        // The reader can finish its fixed sample count before the writers
        // reach the full batch under load. Sample the settled state so the
        // observed max is at least the stable size. This does not prove every
        // transient was observed, but a sampled spike above the stable size
        // still fails.
        noteMax(maxRepairs, countRepairs(manager));
        Assert.assertNull(failure.get());
        Assert.assertEquals(RACE_REPAIRS, countRepairs(manager));
        Assert.assertEquals(RACE_REPAIRS + 1, manager.getRecipes().size());
        // No transient duplicates at any point: without an atomic
        // purge-then-add window the racing writers overlap and the live
        // count spikes above the stable size.
        Assert.assertEquals(RACE_REPAIRS, maxRepairs.get());
        Assert.assertTrue(manager.findMatchingRecipeIndex(copyPieces(probe)) >= 0);
    }

    private SewingRecipe stubRecipe(boolean repair) {
        int[][][] patches = new int[][][] {
            new int[][] { new int[] { 1, 1 }, new int[] { 5, 1 }, new int[] { 5, 5 }, new int[] { 1, 5 } }
        };
        SewingPattern pattern = new SewingPattern(new ItemStack(cloth, 1, 0), patches);
        SewingRecipe recipe = new SewingRecipe(pattern, new ItemStack[] {
            new ItemStack(cloth, 1, 0), new ItemStack(cloth, 1, 1) });
        if (repair) {
            recipe.setRepairRecipe();
        }
        return recipe;
    }

    private static void assertRepairSpec(List<SewingRepairs.RepairSpec> specs, String itemName, int patch) {
        for (SewingRepairs.RepairSpec spec : specs) {
            if (spec.itemName().equals(itemName) && spec.patch() == patch) {
                return;
            }
        }
        Assert.fail("missing repair spec for output " + itemName + " with patch " + patch);
    }

    private static int countRepairs(ClothingManager manager) {
        int count = 0;
        for (SewingRecipe recipe : manager.getRecipes()) {
            if (recipe.getRepairRecipe()) {
                count++;
            }
        }
        return count;
    }

    private static ItemStack[] copyPieces(ItemStack[] pieces) {
        ItemStack[] copy = new ItemStack[pieces.length];
        for (int i = 0; i < pieces.length; i++) {
            copy[i] = pieces[i].copy();
        }
        return copy;
    }

    private static void noteMax(AtomicInteger max, int current) {
        int prev;
        do {
            prev = max.get();
            if (current <= prev) {
                return;
            }
        } while (!max.compareAndSet(prev, current));
    }

    private static void setRecipeList(List<SewingRecipe> list) throws Exception {
        Field field = ClothingManager.class.getDeclaredField("recipes");
        field.setAccessible(true);
        field.set(ClothingManager.getInstance(), list);
    }
}
