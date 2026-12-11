package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.TileEntities.TEBarrel;
import com.dunk.tfc.api.Crafting.BarrelManager;
import com.dunk.tfc.api.Crafting.BarrelRecipe;
import com.dunk.tfc.api.TFCFluids;
import com.dunk.tfc.api.TFCItems;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The barrel tannin table stops at the original wood set. Mangrove was added
 * after those recipes were written, so its logs never made tannin. Append the
 * two mangrove metadata rows after the normal registration.
 */
@Mixin(value = TEBarrel.class, remap = false)
public class MixinTEBarrelTannin {
    @Inject(method = "registerRecipes", at = @At("RETURN"), require = 1)
    private static void tfcpfix$addMangroveTannin(CallbackInfo ci) {
        for (int chopped = 0; chopped < 2; chopped++) {
            BarrelManager.getInstance().addRecipe(new BarrelRecipe(
                    new ItemStack(TFCItems.logs, 1, 2 * 27 + chopped),
                    new FluidStack(TFCFluids.FRESHWATER, 1000),
                    null,
                    new FluidStack(TFCFluids.TANNIN, 1000)).setMinTechLevel(0));
        }
    }
}
