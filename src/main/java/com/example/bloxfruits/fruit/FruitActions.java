package com.example.bloxfruits.fruit;

import com.example.bloxfruits.Config;
import com.example.bloxfruits.network.Network;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import java.util.*;

public final class FruitActions {
    private static final UUID DAMAGE_ID = UUID.fromString("6f1b7c2a-58e1-4c8f-9a55-2b0f4f7d9a01");
    private static final UUID SPEED_ID = UUID.fromString("6f1b7c2a-58e1-4c8f-9a55-2b0f4f7d9a02");

    public static void cast(ServerPlayer p, int slot) {
        if (slot < 0 || slot > 4 || !p.isAlive() || p.isSpectator() || p.isSleeping()) return;
        FruitCapability.get(p).ifPresent(d -> {
            FruitKit kit = FruitKits.get(d.fruit);
            if (kit == null) return;
            Move m = kit.moves()[slot];
            if (d.cooldowns[slot] > 0 || d.energy < m.energy()) return;
            d.energy -= m.energy();
            d.cooldowns[slot] = m.cooldown();
            kit.cast(p, slot);
            Network.sync(p, d);
        });
    }

    public static void tick(ServerPlayer p, FruitData d) {
        for (int i = 0; i < 5; i++) if (d.cooldowns[i] > 0) d.cooldowns[i]--;
        d.energy = Math.min(d.maxEnergy(), d.energy + Config.ENERGY_REGEN.get());
        FruitKit kit = FruitKits.get(d.fruit);
        if (kit != null && p.isAlive() && !p.isSpectator()) kit.passiveTick(p);
        if (p.isAlive()) Motions.tick(p); else Motions.clear(p.getUUID());
        if (p.tickCount % 5 == 0) Network.sync(p, d);
    }

    /** Stops mobility and removes every temporary block and entity this player owns. */
    public static void cleanup(ServerPlayer p) {
        Motions.clear(p.getUUID());
        for (ServerLevel level : p.server.getAllLevels()) {
            TempBlocks.get(level).restoreOwned(level, p.getUUID());
            List<Entity> mine = new ArrayList<>();
            for (Entity e : level.getAllEntities())
                if (e instanceof AbilityEntity a && p.getUUID().equals(a.ownerId())) mine.add(e);
            mine.forEach(Entity::discard);
        }
    }

    public static void setFruit(ServerPlayer p, FruitData d, FruitType type) {
        cleanup(p);
        d.fruit = type;
        Arrays.fill(d.cooldowns, 0);
        Network.sync(p, d);
    }

    /** Remove then add with a fixed UUID, so bonuses can never stack. */
    public static void applyStats(ServerPlayer p) {
        FruitCapability.get(p).ifPresent(d -> {
            modify(p.getAttribute(Attributes.ATTACK_DAMAGE), DAMAGE_ID, "bf_damage",
                    Math.min(Config.MAX_DAMAGE_BONUS.get(), d.strengthPoints * Config.DAMAGE_PER_POINT.get()));
            modify(p.getAttribute(Attributes.MOVEMENT_SPEED), SPEED_ID, "bf_speed",
                    Math.min(Config.MAX_SPEED_BONUS.get(), d.strengthPoints * Config.SPEED_PER_POINT.get()));
            d.energy = Math.min(d.energy, d.maxEnergy());
            Network.sync(p, d);
        });
    }

    private static void modify(AttributeInstance a, UUID id, String name, double amount) {
        if (a == null) return;
        a.removeModifier(id);
        if (amount > 0) a.addTransientModifier(new AttributeModifier(id, name, amount, AttributeModifier.Operation.MULTIPLY_BASE));
    }
}
