package com.example.bloxfruits.fruit;

import com.example.bloxfruits.BloxFruits;
import com.example.bloxfruits.Config;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BloxFruits.ID)
public final class FruitEvents {
    @Mod.EventBusSubscriber(modid = BloxFruits.ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModBus {
        @SubscribeEvent
        public static void caps(RegisterCapabilitiesEvent e) { e.register(FruitData.class); }
    }

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> e) {
        if (e.getObject() instanceof Player)
            e.addCapability(new ResourceLocation(BloxFruits.ID, "fruit_data"), new FruitCapability.Provider());
    }

    @SubscribeEvent
    public static void clone(PlayerEvent.Clone e) {
        e.getOriginal().reviveCaps();
        FruitCapability.get(e.getOriginal()).ifPresent(old -> FruitCapability.get(e.getEntity()).ifPresent(now -> {
            now.load(old.save());
            if (e.isWasDeath() && !Config.KEEP_STATS_ON_DEATH.get()) {
                now.level = 1; now.xp = 0; now.strengthPoints = 0;
            }
        }));
        e.getOriginal().invalidateCaps();
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) FruitActions.applyStats(p);
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) { Motions.clear(p.getUUID()); FruitActions.applyStats(p); }
    }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) { Motions.clear(p.getUUID()); FruitActions.applyStats(p); }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent e) { Motions.clear(e.getEntity().getUUID()); }

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase == TickEvent.Phase.END && e.player instanceof ServerPlayer p)
            FruitCapability.get(p).ifPresent(d -> FruitActions.tick(p, d));
    }

    @SubscribeEvent
    public static void levelTick(TickEvent.LevelTickEvent e) {
        if (e.phase == TickEvent.Phase.END && e.level instanceof ServerLevel s) TempBlocks.get(s).tick(s);
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent e) {
        for (ServerLevel level : e.getServer().getAllLevels()) TempBlocks.get(level).restoreOwned(level, null);
        Motions.clearAll();
    }

    @SubscribeEvent
    public static void chunkUnload(ChunkEvent.Unload e) {
        if (e.getLevel() instanceof ServerLevel s && e.getChunk() instanceof LevelChunk chunk)
            TempBlocks.get(s).restoreChunk(chunk);
    }

    @SubscribeEvent
    public static void breakBlock(BlockEvent.BreakEvent e) {
        if (e.getLevel() instanceof ServerLevel s && TempBlocks.get(s).contains(e.getPos())) {
            e.setCanceled(true);
            TempBlocks.get(s).restore(s, e.getPos());
        }
    }

    @SubscribeEvent
    public static void explosion(ExplosionEvent.Detonate e) {
        if (e.getLevel() instanceof ServerLevel s)
            e.getAffectedBlocks().removeIf((BlockPos pos) -> TempBlocks.get(s).contains(pos));
    }

    @SubscribeEvent
    public static void milk(LivingEntityUseItemEvent.Finish e) {
        if (e.getEntity() instanceof ServerPlayer p && e.getItem().is(Items.MILK_BUCKET))
            FruitCapability.get(p).ifPresent(d -> FruitActions.setFruit(p, d, FruitType.NONE));
    }

    /** I-frames plus the Logia reflex against weak, unenchanted melee. */
    @SubscribeEvent
    public static void attacked(LivingAttackEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        var src = e.getSource();
        if (Motions.invulnerable(p.getUUID()) && src.getEntity() != null) { e.setCanceled(true); return; }
        if (!Config.LOGIA.get() || Combat.dealing || !(src.getDirectEntity() instanceof LivingEntity a)
                || a != src.getEntity() || a.getMainHandItem().isEnchanted()
                || e.getAmount() > Config.LOGIA_MAX_DAMAGE.get()) return;
        boolean fruit = FruitCapability.get(p).map(d -> d.fruit != FruitType.NONE).orElse(false);
        if (fruit && p.getRandom().nextDouble() < Config.LOGIA_CHANCE.get()) {
            Motions.iframes(p, 10);
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void fall(LivingFallEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && Motions.fallGuarded(p.getUUID())) e.setCanceled(true);
    }
}
