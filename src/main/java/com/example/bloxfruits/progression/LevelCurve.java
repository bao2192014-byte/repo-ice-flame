package com.example.bloxfruits.progression;

public final class LevelCurve {
    /** XP needed to go from level to level+1: 2^(level-1), saturating at the cap (never overflows). */
    public static long xpForNext(int level, long cap) {
        int shift = Math.max(0, level - 1);
        if (shift >= 62) return cap;
        return Math.min(cap, 1L << shift);
    }
}
