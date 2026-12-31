package com.example.bloxfruits.fruit;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class FruitKits {
    private static final Map<FruitType, FruitKit> KITS = new ConcurrentHashMap<>();
    public static void register(FruitType type, FruitKit kit) { KITS.put(type, kit); }
    public static FruitKit get(FruitType type) { return KITS.get(type); }
}
