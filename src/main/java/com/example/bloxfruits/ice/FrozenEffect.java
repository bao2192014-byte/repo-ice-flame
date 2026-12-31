package com.example.bloxfruits.ice;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class FrozenEffect extends MobEffect {
    public FrozenEffect() {
        super(MobEffectCategory.HARMFUL, 0x9FE8FF);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, "6f1b7c2a-58e1-4c8f-9a55-2b0f4f7d9a03",
                -0.9, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    @Override
    public void applyEffectTick(LivingEntity e, int amplifier) {
        e.setTicksFrozen(Math.max(e.getTicksFrozen(), 100));
        if (e instanceof Mob mob) {
            mob.getNavigation().stop();
            var v = mob.getDeltaMovement();
            // Keep vertical motion so launches still work
            mob.setDeltaMovement(v.x * 0.5, v.y, v.z * 0.5);
        }
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) { return true; }
}
