package com.example.bloxfruits.fruit;

import com.example.bloxfruits.Config;
import com.example.bloxfruits.progression.LevelCurve;
import net.minecraft.nbt.CompoundTag;

public class FruitData {
    public FruitType fruit = FruitType.NONE;
    public int level = 1;
    public long xp;
    public int strengthPoints;
    public double energy = 100;
    public final int[] cooldowns = new int[5];

    public double maxEnergy() {
        return Config.BASE_ENERGY.get()
                + Math.min(Config.MAX_ENERGY_BONUS.get(), Config.ENERGY_PER_LEVEL.get() * strengthPoints);
    }

    public long xpNeeded() {
        return LevelCurve.xpForNext(level, Config.MAX_XP_PER_LEVEL.get());
    }

    /** Returns the number of levels gained. */
    public int addXp(long amount) {
        int max = Config.MAX_LEVEL.get(), gained = 0;
        if (level >= max || amount <= 0) return 0;
        xp = Long.MAX_VALUE - xp < amount ? Long.MAX_VALUE : xp + amount;
        while (level < max && xp >= xpNeeded()) {
            xp -= xpNeeded();
            level++;
            strengthPoints++;
            gained++;
        }
        if (level >= max) xp = 0;
        return gained;
    }

    public CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putString("fruit", fruit.name());
        t.putInt("level", level);
        t.putLong("xp", xp);
        t.putInt("points", strengthPoints);
        t.putDouble("energy", energy);
        t.putIntArray("cooldowns", cooldowns);
        return t;
    }

    public void load(CompoundTag t) {
        fruit = FruitType.byName(t.getString("fruit"));
        level = Math.max(1, t.getInt("level"));
        xp = t.getLong("xp");
        strengthPoints = t.getInt("points");
        energy = t.getDouble("energy");
        int[] c = t.getIntArray("cooldowns");
        for (int i = 0; i < cooldowns.length; i++) cooldowns[i] = i < c.length ? c[i] : 0;
    }
}
