package com.seafruits.fruit;

import net.minecraft.server.level.ServerPlayer;

/** One castable move. {@code cast} returns true when the move was used (and the cooldown should start). */
public record Ability(String name, int cooldownTicks, Cast cast) {
    @FunctionalInterface
    public interface Cast {
        boolean cast(ServerPlayer player);
    }
}
