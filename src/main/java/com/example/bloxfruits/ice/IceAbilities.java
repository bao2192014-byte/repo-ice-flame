package com.example.bloxfruits.ice;

import com.example.bloxfruits.ModRegistry;
import com.example.bloxfruits.fruit.Combat;
import com.example.bloxfruits.fruit.FruitKit;
import com.example.bloxfruits.fruit.Motions;
import com.example.bloxfruits.fruit.Move;
import com.example.bloxfruits.fruit.TempBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.*;

public class IceAbilities implements FruitKit {
    private static final Move[] MOVES = {
            new Move("Ice Spears", 70, 15), new Move("Ice Surge", 160, 25), new Move("Ice Bird", 240, 35),
            new Move("Glacial Epoch", 500, 60), new Move("Ice Skating", 100, 20)};

    @Override public Move[] moves() { return MOVES; }
    @Override public int color() { return 0xFF66D9FF; }

    public static void freeze(LivingEntity e, int ticks) {
        e.addEffect(new MobEffectInstance(ModRegistry.FROZEN.get(), ticks, 0));
    }

    /** Water walking. Sneak to sink. */
    @Override
    public void passiveTick(ServerPlayer p) {
        if (p.isShiftKeyDown() || p.isInWater() || p.isPassenger() || p.getAbilities().flying) return;
        ServerLevel level = p.serverLevel();
        BlockState floor = ModRegistry.FLOOR.get().defaultBlockState();
        BlockPos feet = BlockPos.containing(p.getX(), p.getY() - 0.1, p.getZ());
        for (BlockPos base : List.of(feet, feet.below()))
            for (int x = -2; x <= 2; x++)
                for (int z = -2; z <= 2; z++) {
                    BlockPos pos = base.offset(x, 0, z);
                    BlockState state = level.getBlockState(pos);
                    boolean water = state.is(Blocks.WATER) && state.getFluidState().is(Fluids.WATER) && state.getFluidState().isSource();
                    if ((water && level.getBlockState(pos.above()).isAir()) || state.is(ModRegistry.FLOOR.get()))
                        TempBlocks.place(level, pos, floor, 100, p.getUUID());
                }
    }

    @Override
    public void cast(ServerPlayer p, int slot) {
        Vec3 look = p.getLookAngle();
        switch (slot) {
            case 0 -> {
                new IceSpearEntity(ModRegistry.SPEAR.get(), p.level())
                        .launch(p, p.getEyePosition().add(look).add(0, -0.2, 0), look.scale(2.6), 25);
                Combat.sound(p, p.position(), SoundEvents.PLAYER_HURT_FREEZE, 1f, 1.4f);
            }
            case 1 -> surge(p);
            case 2 -> {
                new IceBirdEntity(ModRegistry.BIRD.get(), p.level())
                        .launch(p, p.getEyePosition().add(look.scale(1.5)), look.scale(1.2), 35);
                Combat.sound(p, p.position(), SoundEvents.PHANTOM_FLAP, 2f, 1.3f);
            }
            case 3 -> epoch(p);
            case 4 -> skate(p);
        }
    }

    private void surge(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        Vec3 origin = p.position(), dir = Combat.flatLook(p);
        Set<UUID> hit = new HashSet<>();
        Motions.schedule(p, 16, age -> {
            if (age % 2 != 0 || p.serverLevel() != level) return;
            int step = age / 2;
            Vec3 at = origin.add(dir.scale(2 + step * 1.4));
            BlockPos pos = BlockPos.containing(at.x, at.y + 2, at.z);
            for (int i = 0; i < 5 && level.getBlockState(pos.below()).canBeReplaced(); i++) pos = pos.below();
            for (int h = 0; h <= step % 3; h++)
                if (level.getBlockState(pos.above(h)).isAir())
                    TempBlocks.place(level, pos.above(h), ModRegistry.SPIKE.get().defaultBlockState(), 60, p.getUUID());
            Vec3 c = Vec3.atBottomCenterOf(pos);
            Combat.particles(p, ParticleTypes.SNOWFLAKE, c.add(0, 1, 0), 20, 0.6, 0.08);
            Combat.sound(p, c, SoundEvents.GLASS_BREAK, 1f, 0.8f);
            for (LivingEntity e : Combat.targets(p, new AABB(c, c).inflate(1.4, 0, 1.4).expandTowards(0, 3, 0))) {
                if (!hit.add(e.getUUID())) continue;
                Combat.hurt(p, e, 9);
                freeze(e, 40);
                Combat.push(e, new Vec3(0, 0.85, 0));
            }
        });
    }

    private void epoch(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        BlockPos center = p.blockPosition();
        int radius = 8;
        for (int x = -radius; x <= radius; x++)
            for (int z = -radius; z <= radius; z++) {
                if (x * x + z * z > radius * radius) continue;
                for (int y = 2; y >= -4; y--) {
                    BlockPos pos = center.offset(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    boolean surface = state.isSolidRender(level, pos) || state.is(Blocks.WATER);
                    if (!surface || !level.getBlockState(pos.above()).isAir()) continue;
                    if (state.getDestroySpeed(level, pos) >= 0 || state.is(Blocks.WATER))
                        TempBlocks.place(level, pos, ModRegistry.FLOOR.get().defaultBlockState(), 120, p.getUUID());
                    break;
                }
            }
        List<LivingEntity> victims = Combat.targets(p, p.getBoundingBox().inflate(radius, 4, radius));
        if (victims.size() > 12) victims = victims.subList(0, 12);
        List<LivingEntity> caged = victims;
        List<BlockPos> cage = new ArrayList<>();
        for (LivingEntity e : caged) {
            freeze(e, 70);
            if (e.getBbWidth() > 3 || e.getBbHeight() > 4) continue;
            AABB box = e.getBoundingBox();
            BlockPos min = BlockPos.containing(box.minX, box.minY, box.minZ);
            BlockPos max = BlockPos.containing(box.maxX - 0.001, box.maxY - 0.001, box.maxZ - 0.001);
            // Shell only: cells the target occupies stay empty, so nobody suffocates
            for (BlockPos pos : BlockPos.betweenClosed(min.offset(-1, 0, -1), max.offset(1, 1, 1))) {
                boolean inside = pos.getX() >= min.getX() && pos.getX() <= max.getX() && pos.getY() <= max.getY()
                        && pos.getZ() >= min.getZ() && pos.getZ() <= max.getZ();
                if (!inside && level.getBlockState(pos).isAir()
                        && TempBlocks.place(level, pos, ModRegistry.CAGE.get().defaultBlockState(), 70, p.getUUID()))
                    cage.add(pos.immutable());
            }
        }
        Combat.particles(p, ParticleTypes.SNOWFLAKE, p.position().add(0, 1, 0), 300, 4, 0.2);
        Combat.sound(p, p.position(), SoundEvents.PLAYER_HURT_FREEZE, 3f, 0.5f);
        Motions.schedule(p, 61, age -> {
            if (age != 60 || p.serverLevel() != level) return;
            cage.forEach(pos -> TempBlocks.get(level).restore(level, pos));
            for (LivingEntity e : caged) {
                if (!e.isAlive() || e.level() != level) continue;
                Combat.hurt(p, e, 12);
                Vec3 c = e.getBoundingBox().getCenter();
                Combat.particles(p, ParticleTypes.ITEM_SNOWBALL, c, 30, 0.5, 0.2);
                Combat.sound(p, c, SoundEvents.GLASS_BREAK, 1.5f, 0.6f);
            }
        });
    }

    private void skate(ServerPlayer p) {
        Combat.sound(p, p.position(), SoundEvents.GLASS_BREAK, 0.7f, 1.6f);
        Motions.mobility(p, 30, age -> {
            if (p.isShiftKeyDown()) return;
            // Steer with the camera; the last ticks ease out
            double speed = age > 24 ? 0.5 : 0.85;
            Combat.push(p, Combat.flatLook(p).scale(speed).add(0, p.onGround() ? 0 : -0.25, 0));
            Combat.particles(p, ParticleTypes.SNOWFLAKE, p.position().add(0, 0.2, 0), 10, 0.3, 0.02);
        });
    }
}
