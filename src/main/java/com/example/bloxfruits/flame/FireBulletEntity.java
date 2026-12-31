package com.example.bloxfruits.flame;

import com.example.bloxfruits.fruit.AbilityEntity;
import com.example.bloxfruits.fruit.Combat;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class FireBulletEntity extends AbilityEntity {
    public FireBulletEntity(EntityType<? extends FireBulletEntity> type, Level level) { super(type, level); }

    @Override
    protected void serverTick(ServerPlayer p) {
        Combat.particles(p, ParticleTypes.FLAME, position(), 6, 0.08, 0.01);
        Combat.particles(p, ParticleTypes.SMALL_FLAME, position().subtract(velocity.scale(0.5)), 4, 0.05, 0.01);
        Vec3 impact = fly(p, 0.3, false, e -> {
            Combat.hurt(p, e, 4);
            FlameAbilities.ignite(e, 60);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 12, 3));
        });
        if (impact != null) {
            Combat.particles(p, ParticleTypes.LAVA, impact, 4, 0.2, 0);
            Combat.sound(p, impact, SoundEvents.FIRE_EXTINGUISH, 0.5f, 1.6f);
            discard();
        }
    }
}
