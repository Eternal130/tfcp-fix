package com.eternal130.tfcpfix.mixin.crash;

import com.dunk.tfc.Food.ItemFoodTFC;
import com.dunk.tfc.Items.ItemBlocks.ItemLargeVessel;
import com.dunk.tfc.Items.ItemBlocks.ItemTerraBlock;
import com.dunk.tfc.Items.ItemTerra;
import com.dunk.tfc.Items.Pottery.ItemPotteryBase;
import com.dunk.tfc.Items.Tools.ItemCustomAxe;
import com.dunk.tfc.Items.Tools.ItemCustomBow;
import com.dunk.tfc.Items.Tools.ItemCustomFishingRod;
import com.dunk.tfc.Items.Tools.ItemCustomHoe;
import com.dunk.tfc.Items.Tools.ItemCustomPickaxe;
import com.dunk.tfc.Items.Tools.ItemFlintSteel;
import com.dunk.tfc.Items.Tools.ItemTerraTool;
import com.dunk.tfc.Items.Tools.ItemWeapon;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * TFC+ replaces every dropped item with an {@code EntityItemTFC} when the
 * entity joins the world. The client retries a replacement that returns null
 * on every tick, so the original entity never appears and one ghost copy is
 * queued per tick. Keeping the original entity on the client stops that loop;
 * the server still performs the replacement as before.
 */
@Mixin(value = {
        ItemFoodTFC.class,
        ItemLargeVessel.class,
        ItemTerraBlock.class,
        ItemTerra.class,
        ItemPotteryBase.class,
        ItemCustomAxe.class,
        ItemCustomBow.class,
        ItemCustomFishingRod.class,
        ItemCustomHoe.class,
        ItemCustomPickaxe.class,
        ItemFlintSteel.class,
        ItemTerraTool.class,
        ItemWeapon.class
}, remap = false)
public class MixinItemCreateEntity {
    @Inject(method = "createEntity", at = @At("HEAD"), cancellable = true)
    private void tfcpfix$skipClientReplacement(World world, Entity location, ItemStack stack,
                                               CallbackInfoReturnable<Entity> cir) {
        if (world.isRemote) {
            cir.setReturnValue(null);
        }
    }
}
