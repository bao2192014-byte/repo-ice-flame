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

public class FlameEmperorEntity extends AbilityEntity {
    private static final int CHARGE = 14;

    public FlameEmperorEntity(EntityType<? extends FlameEmperorEntity> type, Level level) { super(type, level); }

    @Override
    protected void serverTick(ServerPlayer p) {
        sphere(p, Math.min(2.0, 0.3 + tickCount * 0.12));
        if (tickCount < CHARGE) {
            Vec3 above = p.getEyePosition().add(0, 2.5, 0);
            setPos(above.x, above.y, above.z);
            return;
        }
        if (tickCount == CHARGE) {
            Vec3 aim = p.pick(40, 1f, false).getLocation();
            velocity = aim.subtract(position()).normalize().scale(1.1);
            face(velocity);
            Combat.sound(p, position(), SoundEvents.BLAZE_SHOOT, 2f, 0.4f);
        }
        Vec3 impact = fly(p, 1.2, false, e -> {});
        if (impact != null || tickCount >= life - 1) explode(p, impact != null ? impact : position());
    }

    private void sphere(ServerPlayer p, double r) {
        for (int i = 0; i < 40; i++) {
            Vec3 d = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).normalize();
            Combat.particles(p, i % 8 == 0 ? ParticleTypes.LAVA : ParticleTypes.FLAME, position().add(d.scale(r)), 1, 0, 0);
        }
    }

    private void explode(ServerPlayer p, Vec3 at) {
        double radius = 8;
        Combat.particles(p, ParticleTypes.EXPLOSION_EMITTER, at, 3, 1.5, 0);
        Combat.particles(p, ParticleTypes.FLAME, at, 250, 0.5, 0.6);
        Combat.particles(p, ParticleTypes.LARGE_SMOKE, at, 60, 2.5, 0.05);
        Combat.sound(p, at, SoundEvents.GENERIC_EXPLODE, 3f, 0.7f);
        for (LivingEntity e : Combat.targets(p, new AABB(at, at).inflate(radius))) {
            Vec3 off = e.getBoundingBox().getCenter().subtract(at);
            double dist = off.length();
            if (dist > radius) continue;
            double power = 1 - dist / radius * 0.6;
            Combat.hurt(p, e, (float) (20 * power));
            FlameAbilities.ignite(e, 100);
            Vec3 flat = new Vec3(off.x, 0, off.z).normalize();
            Combat.push(e, flat.scale(1.5 * power).add(0, 0.6 * power, 0));
        }
        FlameAbilities.scorch(p, at, 4);
        discard();
    }
}
