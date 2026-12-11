package com.eternal130.tfcpfix.mixin.gameplay;

import java.util.Random;

import com.dunk.tfc.Entities.Mobs.EntityBear;

import net.minecraft.world.World;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The bear constructor computes {@code sizeMod} from {@code sex} before rolling
 * the sex, so every bear used the female size factor and the rolled value only
 * affected later logic. Roll the sex before the size computation reads it and
 * redirect the original roll to keep that same value, leaving the rest of the
 * constructor and the {@code sex == 0} mate condition untouched.
 */
@Mixin(value = EntityBear.class, remap = false)
public abstract class MixinEntityBearDimorphism {
    @Shadow
    private int sex;

    @Shadow
    @Final
    private Random rand;

    @Inject(
            method = "<init>",
            at = @At(
                    value = "FIELD",
                    target = "Lcom/dunk/tfc/Entities/Mobs/EntityBear;sex:I",
                    opcode = Opcodes.GETFIELD,
                    shift = At.Shift.BEFORE),
            remap = false,
            require = 1)
    private void tfcpfix$rollSexBeforeSize(World world, CallbackInfo ci) {
        this.sex = this.rand.nextInt(2);
    }

    @Redirect(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Random;nextInt(I)I",
                    ordinal = 8),
            remap = false,
            require = 1)
    private int tfcpfix$keepRolledSex(Random random, int bound) {
        return this.sex;
    }
}
