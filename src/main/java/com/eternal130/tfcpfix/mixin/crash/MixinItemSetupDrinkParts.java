package com.eternal130.tfcpfix.mixin.crash;

import com.dunk.tfc.ItemSetup;
import com.dunk.tfc.Items.ItemDrink;
import com.dunk.tfc.api.TFCItems;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * TFC+ registers mead, milk and coconut juice without partial-drink support, so
 * a full bottle is consumed even though their water and alcohol values are
 * tuned for sips. Their stacks are assigned during {@code ItemSetup.setup()};
 * enabling the part-drink flag at the end of that setup gives them the same
 * durability-backed sip count as the other drinks.
 */
@Mixin(value = ItemSetup.class, remap = false)
public class MixinItemSetupDrinkParts {
    @Inject(method = "setup", at = @At("TAIL"))
    private static void tfcpfix$enableDrinkParts(CallbackInfo ci) {
        ((ItemDrink) TFCItems.mead).setCanDrinkInParts(true);
        ((ItemDrink) TFCItems.milk).setCanDrinkInParts(true);
        ((ItemDrink) TFCItems.coconutJuice).setCanDrinkInParts(true);
    }
}
