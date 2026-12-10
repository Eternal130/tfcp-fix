package com.eternal130.tfcpfix.mixin.gameplay;

import java.util.Map;
import java.util.UUID;

import com.dunk.tfc.Core.Player.FoodStatsTFC;
import com.dunk.tfc.Core.TFC_Core;
import com.dunk.tfc.Core.TFC_Time;
import com.dunk.tfc.Handlers.PlayerInteractHandler;
import com.dunk.tfc.api.Util.Helper;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

/**
 * The drinking-water rate limit compares a stored world tick with the new
 * world's clock. A player who moves to a world with a lower clock was blocked
 * for as long as the old tick stayed ahead of the new one. Drop a stored tick
 * that is newer than the clock instead of treating it as a recent drink; a
 * normal backward step still keeps the twenty-tick limit.
 */
@Mixin(value = PlayerInteractHandler.class, remap = false)
public abstract class MixinPlayerInteractHandler {
    @Shadow(remap = false)
    private Map<UUID, Long> lastDrink;

    /**
     * Applies the original twenty-tick guard only while the stored tick is in
     * the same timeline. A future tick belongs to another world and is reset.
     *
     * @author TFCP Fix
     * @reason A stale tick from a world with a higher clock blocked drinking
     *         after travelling to a world with a lower clock.
     */
    @Overwrite(remap = false)
    private void handleDrinkingWater(EntityPlayer entityPlayer) {
        Long lastCheck = lastDrink.get(entityPlayer.getUniqueID());
        long now = TFC_Time.getTotalTicks();
        if (lastCheck != null) {
            if (lastCheck > now) {
                lastDrink.remove(entityPlayer.getUniqueID());
            } else if (lastCheck + 20 > now) {
                return;
            }
        }
        lastDrink.put(entityPlayer.getUniqueID(), now);
        World world = entityPlayer.worldObj;
        MovingObjectPosition mop = Helper.getMovingObjectPositionFromPlayer(world, entityPlayer, true);
        FoodStatsTFC fs = TFC_Core.getPlayerFoodStats(entityPlayer);
        Boolean canDrink = fs.getMaxWater(entityPlayer) - 500 > fs.waterLevel;

        // if we found a block, and we can drink proceed
        if (mop != null && canDrink && mop.typeOfHit == MovingObjectType.BLOCK) {
            if (TFC_Core.isFreshWater(world.getBlock(mop.blockX, mop.blockY, mop.blockZ))) {
                // recover a portion of players water, this is intentionally slow,
                fs.restoreWater(entityPlayer, 2000);

                // drinking sound..
                world.playSoundAtEntity(entityPlayer, "random.drink", 0.2F,
                        world.rand.nextFloat() * 0.1F + 0.9F);
            }
        }
    }
}
