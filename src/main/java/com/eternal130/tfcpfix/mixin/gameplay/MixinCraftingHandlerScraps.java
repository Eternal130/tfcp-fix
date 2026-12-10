package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Core.TFC_Core;
import com.dunk.tfc.Handlers.CraftingHandler;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Stops the scrap return from handing out a repair patch when the clothing
 * material has none. Hide and burlap report a negative damage value, and the
 * item stack constructor would clamp it to zero, turning those scraps into
 * wool patches.
 */
@Mixin(value = CraftingHandler.class, remap = false)
public class MixinCraftingHandlerScraps {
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
        int damage = patch.getItemDamage();
        if (damage >= 0) {
            TFC_Core.giveItemToPlayer(patch, player);
        }
    }
}
