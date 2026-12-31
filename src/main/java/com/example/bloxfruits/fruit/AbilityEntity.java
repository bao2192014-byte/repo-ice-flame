package com.example.bloxfruits.fruit;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import java.util.*;

/** Invisible, never saved, always expires. All visuals are server particles. */
public abstract class AbilityEntity extends Entity {
    protected UUID owner;
    protected int life = 40;
    protected Vec3 velocity = Vec3.ZERO;
    private final Set<UUID> alreadyHit = new HashSet<>();

    protected AbilityEntity(EntityType<?> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public void launch(ServerPlayer p, Vec3 from, Vec3 vel, int ticks) {
        owner = p.getUUID();
        velocity = vel;
        life = ticks;
        setPos(from.x, from.y, from.z);
        face(vel);
        p.serverLevel().addFreshEntity(this);
    }

    /** Model forward is +Z; rotation is included in the spawn and tracking packets. */
    protected void face(Vec3 dir) {
        if (dir.lengthSqr() < 1.0E-4) return;
        Vec3 n = dir.normalize();
        setYRot((float) Math.toDegrees(Math.atan2(n.x, n.z)));
        setXRot((float) Math.toDegrees(Math.asin(-n.y)));
    }

    public UUID ownerId() { return owner; }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server)) return;
        ServerPlayer p = owner == null ? null : server.getServer().getPlayerList().getPlayer(owner);
        if (p == null || !p.isAlive() || p.level() != level() || tickCount > life) {
            discard();
            return;
        }
        serverTick(p);
    }

    protected abstract void serverTick(ServerPlayer p);

    /** Swept movement. Returns the impact point when stopped by a block or (if not piercing) a target. */
    protected Vec3 fly(ServerPlayer p, double radius, boolean pierce, java.util.function.Consumer<LivingEntity> onHit) {
        Vec3 start = position(), end = start.add(velocity);
        HitResult block = level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        Vec3 stop = block.getType() == HitResult.Type.MISS ? end : block.getLocation();
        for (LivingEntity e : Combat.targets(p, getBoundingBox().expandTowards(velocity).inflate(radius + 1))) {
            var box = e.getBoundingBox().inflate(radius);
            if (!(box.contains(start) || box.clip(start, stop).isPresent()) || !alreadyHit.add(e.getUUID())) continue;
            onHit.accept(e);
            if (!pierce) return e.getBoundingBox().getCenter();
        }
        setPos(stop.x, stop.y, stop.z);
        return block.getType() == HitResult.Type.MISS ? null : stop;
    }

    @Override protected void defineSynchedData() {}
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
}
