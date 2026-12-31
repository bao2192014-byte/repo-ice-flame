package com.example.bloxfruits.flame;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class IgnitedEffect extends MobEffect {
    public IgnitedEffect() { super(MobEffectCategory.HARMFUL, 0xFF6A00); }

    @Override
    public void applyEffectTick(LivingEntity e, int amplifier) {
        if (!(e.level() instanceof ServerLevel level)) return;
        level.sendParticles(ParticleTypes.SMALL_FLAME, e.getX(), e.getY(0.6), e.getZ(), 3,
                e.getBbWidth() / 2, e.getBbHeight() / 3, e.getBbWidth() / 2, 0.01);
        if (e.tickCount % 10 == 0) e.hurt(e.damageSources().onFire(), 1f + amplifier);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) { return duration % 2 == 0; }
}
