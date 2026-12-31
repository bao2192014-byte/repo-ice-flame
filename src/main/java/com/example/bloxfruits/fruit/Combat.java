package com.example.bloxfruits.fruit;

import com.example.bloxfruits.Config;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.List;

public final class Combat {
    /** True while ability damage is being applied, so the Logia reflex ignores it. */
    public static boolean dealing;

    public static boolean canTarget(ServerPlayer owner, LivingEntity e) {
        if (e == owner || !e.isAlive() || e.isSpectator() || e instanceof ArmorStand) return false;
        if (e instanceof OwnableEntity pet && owner.getUUID().equals(pet.getOwnerUUID())) return false;
        if (e instanceof Player p && (p.isCreative() || !owner.canHarmPlayer(p))) return false;
        return !owner.isAlliedTo(e);
    }

    public static List<LivingEntity> targets(ServerPlayer owner, AABB box) {
        return owner.serverLevel().getEntitiesOfClass(LivingEntity.class, box, e -> canTarget(owner, e));
    }

    public static void hurt(ServerPlayer owner, LivingEntity target, float base) {
        double bonus = FruitCapability.get(owner).map(d -> Math.min(Config.MAX_DAMAGE_BONUS.get(),
                d.strengthPoints * Config.DAMAGE_PER_POINT.get())).orElse(0.0);
        target.invulnerableTime = 0;
        dealing = true;
        try {
            target.hurt(owner.damageSources().playerAttack(owner), (float) (base * (1 + bonus)));
        } finally {
            dealing = false;
        }
    }

    /** The only way abilities move things: every axis is clamped. */
    public static void push(Entity e, Vec3 v) {
        if (e instanceof LivingEntity l && l.getAttributes().hasAttribute(Attributes.KNOCKBACK_RESISTANCE)
                && !(e instanceof Player) && l.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) >= 1) return;
        double h = Math.sqrt(v.x * v.x + v.z * v.z);
        double s = h > 1.6 ? 1.6 / h : 1;
        e.setDeltaMovement(v.x * s, Mth.clamp(v.y, -1.2, 1.1), v.z * s);
        e.fallDistance = 0;
        e.hurtMarked = true;
    }

    public static void particles(ServerPlayer p, ParticleOptions type, Vec3 at, int count, double spread, double speed) {
        p.serverLevel().sendParticles(type, at.x, at.y, at.z, count, spread, spread, spread, speed);
    }

    public static void sound(ServerPlayer p, Vec3 at, SoundEvent s, float volume, float pitch) {
        p.serverLevel().playSound(null, at.x, at.y, at.z, s, SoundSource.PLAYERS, volume, pitch);
    }

    public static Vec3 flatLook(ServerPlayer p) {
        float yaw = p.getYRot() * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
    }
}
