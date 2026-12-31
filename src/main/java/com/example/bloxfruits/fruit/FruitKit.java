package com.example.bloxfruits.fruit;

import net.minecraft.server.level.ServerPlayer;

/** Implement and register this to add a new fruit. Slots 0..4 map to Z, X, C, V, F. */
public interface FruitKit {
    Move[] moves();
    int color();
    void cast(ServerPlayer player, int slot);
    default void passiveTick(ServerPlayer player) {}
}
