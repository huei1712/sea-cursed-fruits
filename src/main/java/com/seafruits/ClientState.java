package com.seafruits;

import com.seafruits.fruit.Fruit;

import javax.annotation.Nullable;

/** What the client knows about its own player. Plain data, no client-only imports. */
public final class ClientState {
    @Nullable
    public static Fruit fruit;
    public static double tick;
    public static final double[] endTick = new double[3];
    public static final int[] total = new int[3];

    private ClientState() {}

    public static void apply(@Nullable Fruit f, int[] remaining, int[] totals) {
        fruit = f;
        for (int i = 0; i < 3; i++) {
            total[i] = Math.max(1, totals[i]);
            endTick[i] = tick + remaining[i];
        }
    }

    /** Remaining ticks of a slot (0 when ready). */
    public static double remaining(int slot, float partial) {
        return Math.max(0, endTick[slot] - (tick + partial));
    }
}
