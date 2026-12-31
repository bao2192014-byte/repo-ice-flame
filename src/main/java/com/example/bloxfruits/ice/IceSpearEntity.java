package com.example.bloxfruits.ice;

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

public class IceSpearEntity extends AbilityEntity {
    public IceSpearEntity(EntityType<? extends IceSpearEntity> type, Level level) { super(type, level); }

    @Override
    protected void serverTick(ServerPlayer p) {
        Vec3 dir = velocity.normalize();
        for (double d = 0; d < 2; d += 0.25)
            Combat.particles(p, ParticleTypes.SNOWFLAKE, position().subtract(dir.scale(d)), 1, 0.02, 0);
        Combat.particles(p, ParticleTypes.END_ROD, position(), 1, 0, 0);
        Vec3 impact = fly(p, 0.35, false, e -> {
            Combat.hurt(p, e, 8);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
            e.setTicksFrozen(160);
            IceAbilities.freeze(e, 10);
        });
        if (impact != null) {
            Combat.particles(p, ParticleTypes.ITEM_SNOWBALL, impact, 25, 0.25, 0.15);
            Combat.sound(p, impact, SoundEvents.GLASS_BREAK, 1.2f, 1.2f);
            discard();
        }
    }
}
