package com.eternal130.tfcpfix.gameplay;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.dunk.tfc.api.Crafting.ClothingManager;
import com.dunk.tfc.api.Crafting.SewingPattern;
import com.dunk.tfc.api.Crafting.SewingRecipe;
import com.dunk.tfc.api.TFCItems;
import com.eternal130.tfcpfix.core.RepairRecipeRegistry;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Idempotent replacement for the sewing repair registration. Every call first
 * purges the previously registered repair recipes and then adds the full
 * repair list, so repeated world setups cannot grow the list or lock it to an
 * old seed. The sleeveless shirts and the leather shorts, coif and boots,
 * which have no repair recipe otherwise, are part of the list.
 *
 * <p>The table is keyed by {@code TFCItems} field name: those fields stay null
 * until game init, so a headless test cannot compare item instances, but it
 * can resolve every name to a real field and check the patch mapping.</p>
 */
public final class SewingRepairs {
    /** Metadata of the matching entry on the repair-patch item. */
    static final int WOOL_PATCH = 0;
    static final int SILK_PATCH = 1;
    static final int LEATHER_PATCH = 2;
    static final int LINEN_PATCH = 3;
    static final int WOLF_PATCH = 4;
    static final int BEAR_PATCH = 5;
    static final int COTTON_PATCH = 6;
    static final int FUR_PATCH = 7;

    private SewingRepairs() {
    }

    /**
     * One repair entry: the name of the clothing output field on
     * {@code TFCItems} and the repair-patch metadata it is stitched with. The
     * clothing input always uses the wildcard damage.
     */
    static final class RepairSpec {
        private final String itemName;
        private final int patch;

        RepairSpec(String itemName, int patch) {
            this.itemName = itemName;
            this.patch = patch;
        }

        String itemName() {
            return itemName;
        }

        int patch() {
            return patch;
        }

        Item output() {
            try {
                return (Item) TFCItems.class.getField(itemName).get(null);
            } catch (Exception e) {
                throw new IllegalStateException("Unknown TFCItems field: " + itemName, e);
            }
        }

        SewingRecipe toRecipe() {
            Item output = output();
            return new SewingRecipe(new SewingPattern(new ItemStack(output, 1), true),
                    new ItemStack[] {
                            new ItemStack(output, 1, OreDictionary.WILDCARD_VALUE),
                            new ItemStack(TFCItems.repairPatch, 1, patch) }).setRepairRecipe();
        }
    }

    /**
     * Registers the full repair list. Purges first so the call is idempotent.
     * Synchronized so two racing registrations (client vs. integrated-server
     * thread) cannot interleave their purge-then-add windows and duplicate
     * entries; the copy-on-write list alone only protects concurrent readers.
     */
    public static synchronized void register() {
        ClothingManager manager = ClothingManager.getInstance();
        List<SewingRecipe> recipes = new ArrayList<SewingRecipe>();
        for (RepairSpec spec : repairSpecs()) {
            recipes.add(spec.toRecipe());
        }
        reregister(manager, recipes);
    }

    /**
     * Purges the repair recipes of the manager and adds the given ones. The
     * production list comes from {@link #repairSpecs()}; tests pass explicit
     * stub lists because the real patterns need a world seed and canvases.
     * Shares the class lock with {@link #register()} so the purge-then-add
     * window stays atomic on every entry path.
     */
    static synchronized void reregister(ClothingManager manager, List<SewingRecipe> recipes) {
        purge(manager);
        for (SewingRecipe recipe : recipes) {
            manager.addRecipe(recipe);
        }
    }

    /**
     * Removes every repair recipe from the manager. Uses the mixin-supplied
     * registry when it is present and falls back to the public recipe list
     * otherwise (the Mixin is not applied in unit tests).
     */
    static void purge(ClothingManager manager) {
        if (manager instanceof RepairRecipeRegistry) {
            ((RepairRecipeRegistry) manager).removeRepairRecipes();
            return;
        }
        removeRepairRecipesFrom(manager.getRecipes());
    }

    /**
     * Iterator-based purge over a snapshot copy, so it is safe on plain and
     * on copy-on-write lists alike. Shared implementation: the clothing
     * manager Mixin delegates its registry method here, and the no-mixin
     * fallback below uses it directly.
     */
    public static void removeRepairRecipesFrom(List<SewingRecipe> recipes) {
        List<SewingRecipe> snapshot = new ArrayList<SewingRecipe>(recipes);
        for (Iterator<SewingRecipe> it = snapshot.iterator(); it.hasNext();) {
            SewingRecipe recipe = it.next();
            if (recipe.getRepairRecipe()) {
                recipes.remove(recipe);
            }
        }
    }

    /**
     * The full repair list in registration order. Kept lazy so that merely
     * loading this class does not resolve the item registry.
     */
    static List<RepairSpec> repairSpecs() {
        List<RepairSpec> specs = new ArrayList<RepairSpec>();
        // Coats
        add(specs, "woolCoat", WOOL_PATCH);
        add(specs, "linenCoat", LINEN_PATCH);
        add(specs, "silkCoat", SILK_PATCH);
        add(specs, "cottonCoat", COTTON_PATCH);
        add(specs, "bearFurCoat", BEAR_PATCH);
        add(specs, "wolfFurCoat", WOLF_PATCH);
        add(specs, "furCoat", FUR_PATCH);
        // Cloaks
        add(specs, "woolCloak", WOOL_PATCH);
        add(specs, "linenCloak", LINEN_PATCH);
        add(specs, "silkCloak", SILK_PATCH);
        add(specs, "cottonCloak", COTTON_PATCH);
        add(specs, "bearFurCloak", BEAR_PATCH);
        add(specs, "wolfFurCloak", WOLF_PATCH);
        add(specs, "furCloak", FUR_PATCH);
        // Shirts
        add(specs, "woolShirt", WOOL_PATCH);
        add(specs, "silkShirt", SILK_PATCH);
        add(specs, "linenShirt", LINEN_PATCH);
        add(specs, "cottonShirt", COTTON_PATCH);
        // T-Shirts
        add(specs, "woolTShirt", WOOL_PATCH);
        add(specs, "silkTShirt", SILK_PATCH);
        add(specs, "linenTShirt", LINEN_PATCH);
        add(specs, "cottonTShirt", COTTON_PATCH);
        add(specs, "leatherShirt", LEATHER_PATCH);
        // Pants
        add(specs, "woolPants", WOOL_PATCH);
        add(specs, "silkPants", SILK_PATCH);
        add(specs, "linenPants", LINEN_PATCH);
        add(specs, "cottonPants", COTTON_PATCH);
        add(specs, "bearFurPants", BEAR_PATCH);
        add(specs, "wolfFurPants", WOLF_PATCH);
        add(specs, "furPants", FUR_PATCH);
        add(specs, "leatherLeggings", LEATHER_PATCH);
        // Shorts
        add(specs, "woolShorts", WOOL_PATCH);
        add(specs, "silkShorts", SILK_PATCH);
        add(specs, "linenShorts", LINEN_PATCH);
        add(specs, "cottonShorts", COTTON_PATCH);
        // Robes
        add(specs, "woolRobe", WOOL_PATCH);
        add(specs, "linenRobe", LINEN_PATCH);
        add(specs, "silkRobe", SILK_PATCH);
        add(specs, "cottonRobe", COTTON_PATCH);
        // Hats
        add(specs, "woolHat", WOOL_PATCH);
        add(specs, "silkHat", SILK_PATCH);
        add(specs, "linenHat", LINEN_PATCH);
        add(specs, "cottonHat", COTTON_PATCH);
        add(specs, "bearFurGenericHat", BEAR_PATCH);
        add(specs, "wolfFurGenericHat", WOLF_PATCH);
        add(specs, "furHat", FUR_PATCH);
        // Socks and boots
        add(specs, "woolSocks", WOOL_PATCH);
        add(specs, "silkSocks", SILK_PATCH);
        add(specs, "linenSocks", LINEN_PATCH);
        add(specs, "cottonSocks", COTTON_PATCH);
        add(specs, "bearFurBoots", BEAR_PATCH);
        add(specs, "wolfFurBoots", WOLF_PATCH);
        add(specs, "furBoots", FUR_PATCH);
        // Skirts
        add(specs, "woolSkirt", WOOL_PATCH);
        add(specs, "silkSkirt", SILK_PATCH);
        add(specs, "linenSkirt", LINEN_PATCH);
        add(specs, "cottonSkirt", COTTON_PATCH);
        // Sandals and bags
        add(specs, "leatherSandals", LEATHER_PATCH);
        add(specs, "leatherBag", LEATHER_PATCH);
        // Sleeveless shirts, which otherwise have no repair recipe
        add(specs, "woolSleevelessShirt", WOOL_PATCH);
        add(specs, "silkSleevelessShirt", SILK_PATCH);
        add(specs, "linenSleevelessShirt", LINEN_PATCH);
        add(specs, "cottonSleevelessShirt", COTTON_PATCH);
        // Leather clothes, which are otherwise missing from the list
        add(specs, "leatherShorts", LEATHER_PATCH);
        add(specs, "leatherCoif", LEATHER_PATCH);
        add(specs, "leatherBoots", LEATHER_PATCH);
        return specs;
    }

    private static void add(List<RepairSpec> specs, String itemName, int patch) {
        specs.add(new RepairSpec(itemName, patch));
    }
}
