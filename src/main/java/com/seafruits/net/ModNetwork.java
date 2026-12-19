package com.seafruits.net;

import com.seafruits.SeaFruitsMod;
import com.seafruits.fruit.Fruit;
import com.seafruits.fruit.FruitData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(SeaFruitsMod.MODID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);

    private ModNetwork() {}

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, UseAbilityPacket.class, UseAbilityPacket::encode, UseAbilityPacket::decode,
                UseAbilityPacket::handle, java.util.Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, SyncPacket.class, SyncPacket::encode, SyncPacket::decode,
                SyncPacket::handle, java.util.Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void sync(ServerPlayer p) {
        Fruit f = FruitData.get(p);
        int[] rem = new int[3], tot = new int[3];
        if (f != null) {
            long now = p.level().getGameTime();
            long[] cd = FruitData.cooldowns(p);
            for (int i = 0; i < 3; i++) {
                rem[i] = (int) Math.max(0, cd[i] - now);
                tot[i] = f.ability(i).cooldownTicks();
            }
        }
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new SyncPacket(f == null ? "" : f.id, rem, tot));
    }
}
