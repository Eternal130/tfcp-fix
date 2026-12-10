package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Items.Tools.ItemCustomBucketMilk;
import com.dunk.tfc.TileEntities.TEBarrel;
import com.dunk.tfc.api.TFCItems;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The barrel only gave milk freshness to the wooden milk bucket. Ceramic milk
 * buckets extend the same item class family, so recognize any milk bucket when
 * filling an empty container and write the default milk tag for both.
 */
@Mixin(value = TEBarrel.class, remap = false)
public class MixinTEBarrelMilk {
    @Redirect(
            method = "updateEntity",
            at = @At(
                    value = "FIELD",
                    target = "Lcom/dunk/tfc/api/TFCItems;woodenBucketMilk:Lnet/minecraft/item/Item;",
                    opcode = Opcodes.GETSTATIC,
                    remap = false),
            remap = true)
    private static Item tfcpfix$milkBucketType(@Local(index = 5) ItemStack fullContainer) {
        return fullContainer.getItem() instanceof ItemCustomBucketMilk
                ? TFCItems.woodenBucketMilk
                : fullContainer.getItem();
    }
}
