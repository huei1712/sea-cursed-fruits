package com.seafruits.fruit;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Server-side storage: which fruit a player ate (saved in the player's persistent data) + cooldowns. */
public final class FruitData {
    private static final String KEY = "seafruits_fruit";
    private static final Map<UUID, long[]> COOLDOWN_END = new HashMap<>();

    private FruitData() {}

    private static CompoundTag persisted(Player p) {
        CompoundTag root = p.getPersistentData();
        if (!root.contains(Player.PERSISTED_NBT_TAG)) root.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        return root.getCompound(Player.PERSISTED_NBT_TAG);
    }

    @Nullable
    public static Fruit get(Player p) {
        return Fruit.byId(persisted(p).getString(KEY));
    }

    public static void set(Player p, @Nullable Fruit f) {
        if (f == null) persisted(p).remove(KEY);
        else persisted(p).putString(KEY, f.id);
        COOLDOWN_END.remove(p.getUUID());
    }

    public static long[] cooldowns(Player p) {
        return COOLDOWN_END.computeIfAbsent(p.getUUID(), k -> new long[3]);
    }

    public static void forget(Player p) {
        COOLDOWN_END.remove(p.getUUID());
    }
}
