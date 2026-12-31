package com.example.bloxfruits.ice;

import com.example.bloxfruits.fruit.AbilityEntity;
import com.example.bloxfruits.fruit.Combat;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class IceBirdEntity extends AbilityEntity {
    public IceBirdEntity(EntityType<? extends IceBirdEntity> type, Level level) { super(type, level); }

    @Override
    protected void serverTick(ServerPlayer p) {
        Vec3 dir = velocity.normalize();
        Vec3 side = dir.cross(new Vec3(0, 1, 0));
        side = side.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : side.normalize();
        double flap = Math.sin(tickCount * 0.8);
        for (double w = 0.3; w <= 3; w += 0.3) {
            Vec3 wing = position().add(0, flap * w * 0.4, 0).subtract(dir.scale(w * 0.35));
            Combat.particles(p, ParticleTypes.SNOWFLAKE, wing.add(side.scale(w)), 2, 0.05, 0);
            Combat.particles(p, ParticleTypes.SNOWFLAKE, wing.subtract(side.scale(w)), 2, 0.05, 0);
        }
        Combat.particles(p, ParticleTypes.END_ROD, position().add(dir), 3, 0.1, 0.01);
        Combat.particles(p, ParticleTypes.ITEM_SNOWBALL, position(), 8, 0.3, 0.02);
        Vec3 impact = fly(p, 1.5, true, e -> {
            Combat.hurt(p, e, 13);
            IceAbilities.freeze(e, 50);
            Combat.push(e, dir.scale(1.4).add(0, 0.4, 0));
        });
        if (impact != null) {
            Combat.particles(p, ParticleTypes.SNOWFLAKE, impact, 80, 1, 0.2);
            Combat.sound(p, impact, SoundEvents.GLASS_BREAK, 2f, 0.5f);
            discard();
        }
    }
}
