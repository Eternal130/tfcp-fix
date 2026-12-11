package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Entities.Mobs.EntityFishTFC;

import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;

/**
 * TFC fish are spawned as part of coral and then vanish as soon as the chunk
 * unloads because they keep the vanilla despawn rule. Fish are a local
 * resource, so they must stay in the world until they are caught; the coral
 * cleanup still removes the coral itself.
 */
@Mixin(value = EntityFishTFC.class, remap = false)
public abstract class MixinEntityFishDespawn extends EntitySquid {
    protected MixinEntityFishDespawn() {
        super((World) null);
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }
}
