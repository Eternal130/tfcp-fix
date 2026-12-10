package com.eternal130.tfcpfix.mixin.gameplay;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.dunk.tfc.api.Crafting.ClothingManager;
import com.dunk.tfc.api.Crafting.SewingRecipe;
import com.eternal130.tfcpfix.core.RepairRecipeRegistry;

import org.spongepowered.asm.mixin.Implements;
import org.spongepowered.asm.mixin.Interface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Makes the clothing recipe list safe to rebuild while it is being read. The
 * client thread and the integrated-server thread register and match recipes
 * concurrently, so the plain list is replaced with a copy-on-write one and
 * the purge iterates over a snapshot copy.
 */
@Mixin(value = ClothingManager.class, remap = false)
@Implements(@Interface(iface = RepairRecipeRegistry.class, prefix = "tfcpfix$repairs$"))
public class MixinClothingManagerRepairs {
    @Shadow
    private List<SewingRecipe> recipes;

    /**
     * Keeps the existing entries but stores them in a copy-on-write list, so
     * the purge-then-add window in the repair registration no longer races
     * with concurrent readers.
     */
    @Inject(method = "<init>", at = @At("TAIL"), remap = false, require = 1)
    private void tfcpfix$useCopyOnWriteRecipes(CallbackInfo ci) {
        recipes = new CopyOnWriteArrayList<SewingRecipe>(recipes);
    }

    /**
     * Removes every recipe with the repair flag set and keeps the normal
     * sewing recipes. Iterates over a snapshot copy because the live list is
     * copy-on-write.
     */
    @Unique
    public void tfcpfix$repairs$removeRepairRecipes() {
        List<SewingRecipe> snapshot = new ArrayList<SewingRecipe>(recipes);
        for (Iterator<SewingRecipe> it = snapshot.iterator(); it.hasNext();) {
            SewingRecipe recipe = it.next();
            if (recipe.getRepairRecipe()) {
                recipes.remove(recipe);
            }
        }
    }
}
