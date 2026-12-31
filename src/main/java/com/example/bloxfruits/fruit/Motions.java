package com.example.bloxfruits.fruit;

import net.minecraft.server.level.ServerPlayer;
import java.util.*;
import java.util.function.IntConsumer;

/** Server-side timed actions per player: delayed casts, mobility, i-frames and fall protection. */
public final class Motions {
    private static final class Task {
        final int length; final IntConsumer action; final boolean mobility; int age;
        Task(int length, IntConsumer action, boolean mobility) { this.length = length; this.action = action; this.mobility = mobility; }
    }
    private static final Map<UUID, List<Task>> TASKS = new HashMap<>();
    private static final Map<UUID, Integer> IFRAMES = new HashMap<>();
    private static final Map<UUID, Integer> FALL_GUARD = new HashMap<>();

    public static void schedule(ServerPlayer p, int length, IntConsumer action) {
        TASKS.computeIfAbsent(p.getUUID(), k -> new ArrayList<>()).add(new Task(length, action, false));
    }

    public static void mobility(ServerPlayer p, int length, IntConsumer action) {
        List<Task> list = TASKS.computeIfAbsent(p.getUUID(), k -> new ArrayList<>());
        list.removeIf(t -> t.mobility);
        list.add(new Task(length, action, true));
        p.stopRiding();
        FALL_GUARD.put(p.getUUID(), 200);
    }

    public static void iframes(ServerPlayer p, int ticks) { IFRAMES.put(p.getUUID(), ticks); }
    public static boolean invulnerable(UUID id) { return IFRAMES.containsKey(id); }
    public static boolean fallGuarded(UUID id) { return FALL_GUARD.containsKey(id); }

    public static void tick(ServerPlayer p) {
        UUID id = p.getUUID();
        IFRAMES.computeIfPresent(id, (k, v) -> v > 1 ? v - 1 : null);
        List<Task> list = TASKS.get(id);
        boolean moving = false;
        if (list != null) {
            for (Task t : new ArrayList<>(list)) {
                if (!list.contains(t)) continue;
                t.action.accept(t.age++);
                moving |= t.mobility;
                if (t.age >= t.length) list.remove(t);
            }
        }
        if (FALL_GUARD.containsKey(id)) {
            p.fallDistance = 0;
            boolean landed = !moving && (p.onGround() || p.isInWater());
            int left = FALL_GUARD.get(id) - 1;
            if (moving) FALL_GUARD.put(id, 200);
            else if (landed && left < 190 || left <= 0) FALL_GUARD.remove(id);
            else FALL_GUARD.put(id, left);
        }
    }

    public static void clear(UUID id) {
        List<Task> list = TASKS.remove(id);
        if (list != null) list.clear();
        IFRAMES.remove(id);
        FALL_GUARD.remove(id);
    }

    public static void clearAll() { TASKS.clear(); IFRAMES.clear(); FALL_GUARD.clear(); }
}
