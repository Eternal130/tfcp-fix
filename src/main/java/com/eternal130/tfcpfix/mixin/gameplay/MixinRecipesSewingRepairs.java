package com.eternal130.tfcpfix.mixin.gameplay;

import java.util.Random;

import com.dunk.tfc.Core.Recipes;
import com.eternal130.tfcpfix.gameplay.SewingRepairs;

import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces the repair-recipe registration with the idempotent helper. The
 * original method appends to the shared list on every world setup without
 * ever clearing it; the helper purges the old repair recipes first and
 * registers the full list including the sleeveless and leather entries.
 */
@Mixin(value = Recipes.class, remap = false)
public class MixinRecipesSewingRepairs {
    @Inject(
            method = "registerSewingRepairRecipes(Ljava/util/Random;Lnet/minecraft/world/World;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1)
    private static void tfcpfix$registerRepairsOnce(Random random, World world, CallbackInfo ci) {
        SewingRepairs.register();
        ci.cancel();
    }
}
