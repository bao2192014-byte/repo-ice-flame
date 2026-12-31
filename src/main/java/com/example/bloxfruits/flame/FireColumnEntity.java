package com.example.bloxfruits.flame;

import com.example.bloxfruits.fruit.AbilityEntity;
import com.example.bloxfruits.fruit.Combat;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class FireColumnEntity extends AbilityEntity {
    public FireColumnEntity(EntityType<? extends FireColumnEntity> type, Level level) { super(type, level); }

    @Override
    protected void serverTick(ServerPlayer p) {
        if (tickCount == 1) {
            FlameAbilities.scorch(p, position().add(0, -0.5, 0), 2);
            Combat.sound(p, position(), SoundEvents.BLAZE_SHOOT, 1.5f, 0.5f);
        }
        double top = Math.min(7, tickCount * 1.2);
        for (double y = 0; y < top; y += 0.6)
            Combat.particles(p, ParticleTypes.FLAME, position().add(0, y, 0), 8, 0.6, 0.03);
        Combat.particles(p, ParticleTypes.LAVA, position(), 2, 0.8, 0);
        if (tickCount == 3 || tickCount == 12) {
            AABB area = new AABB(position(), position()).inflate(2.5, 0, 2.5).expandTowards(0, 7, 0);
            for (LivingEntity e : Combat.targets(p, area)) {
                Combat.hurt(p, e, tickCount == 3 ? 8 : 3);
                FlameAbilities.ignite(e, 60);
                Combat.push(e, new Vec3(0, tickCount == 3 ? 1.05 : 0.45, 0));
            }
        }
    }
}
