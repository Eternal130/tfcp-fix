package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Items.ItemTerra;
import com.dunk.tfc.Items.Tools.ItemCustomBucketHoney;

import org.spongepowered.asm.mixin.Mixin;

/**
 * The honey bucket inherits the shared terra-item stacking rule, so it stacks
 * with other honey buckets. It is a filled drink container and must not stack.
 */
@Mixin(value = ItemCustomBucketHoney.class, remap = false)
public abstract class MixinItemCustomBucketHoneyStack extends ItemTerra {
    protected MixinItemCustomBucketHoneyStack() {
        super();
    }

    /**
     * Keeps filled honey buckets out of the shared stacking path.
     */
    @Override
    public boolean canStack() {
        return false;
    }
}
