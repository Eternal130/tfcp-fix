package com.eternal130.tfcpfix.mixin.gameplay.client;

import com.dunk.tfc.Core.TFC_Core;
import com.dunk.tfc.Items.ItemDrink;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * A filled pottery jug is an {@link ItemDrink}, so it lost the pottery help
 * lines that the empty jug still shows. Append the same drink instruction to
 * the item tooltip when the drink uses the pottery container.
 */
@Mixin(value = ItemDrink.class, remap = false)
public abstract class MixinItemDrinkTooltip {
    @Shadow
    protected boolean pottery;

    @Inject(method = "addInformation", at = @At("TAIL"), remap = true, require = 1)
    private void tfcpfix$showPotteryDrinkTooltip(ItemStack is, EntityPlayer player,
            List arraylist, boolean flag, CallbackInfo ci) {
        if (pottery) {
            if (TFC_Core.showShiftInformation()) {
                arraylist.add(TFC_Core.translate("gui.Help"));
                arraylist.add(TFC_Core.translate("gui.Drink.Inst0"));
            } else {
                arraylist.add(TFC_Core.translate("gui.ShowHelp"));
            }
        }
    }
}
