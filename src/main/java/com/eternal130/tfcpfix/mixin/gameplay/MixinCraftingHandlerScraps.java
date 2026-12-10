package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Core.TFC_Core;
import com.dunk.tfc.Handlers.CraftingHandler;
import com.dunk.tfc.api.Interfaces.IClothingScraps;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Stops the scrap return from handing out a repair patch when the clothing
 * material has none. Hide and burlap report a negative scrap damage value,
 * but the 1.7.10 item stack constructor clamps that value to zero, so the
 * constructed patch cannot distinguish them from a real wool patch. The
 * pre-construction value is captured from the scrap lookup and the give is
 * gated on that value instead of the clamped stack damage.
 */
@Mixin(value = CraftingHandler.class, remap = false)
public class MixinCraftingHandlerScraps {
    /**
     * The damage reported by the scrap lookup for the current craft. Both the
     * capture and the gate run straight-line in one {@code onCrafting} call on
     * the server thread.
     */
    @Unique
    private static int tfcpfix$scrapDamage;

    /**
     * Captures the scrap damage before the repair patch is constructed and
     * returns it unchanged so the surrounding registration is untouched.
     */
    @Redirect(
            method = "onCrafting(Lcpw/mods/fml/common/gameevent/PlayerEvent$ItemCraftedEvent;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/dunk/tfc/api/Interfaces/IClothingScraps;getScrapDamageValue(Lnet/minecraft/item/ItemStack;)I",
                    remap = false),
            require = 1,
            remap = false)
    private static int tfcpfix$captureScrapDamage(IClothingScraps piece, ItemStack stack) {
        int damage = piece.getScrapDamageValue(stack);
        tfcpfix$scrapDamage = damage;
        return damage;
    }

    /**
     * Skips the give when the captured scrap damage is negative, which is the
     * hide/burlap case with no matching repair patch.
     */
    @Redirect(
            method = "onCrafting(Lcpw/mods/fml/common/gameevent/PlayerEvent$ItemCraftedEvent;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/dunk/tfc/Core/TFC_Core;giveItemToPlayer(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/player/EntityPlayer;)V",
                    ordinal = 0,
                    remap = false),
            require = 1,
            remap = false)
    private static void tfcpfix$skipMissingRepairPatch(ItemStack patch, EntityPlayer player) {
        if (tfcpfix$scrapDamage >= 0) {
            TFC_Core.giveItemToPlayer(patch, player);
        }
    }
}
