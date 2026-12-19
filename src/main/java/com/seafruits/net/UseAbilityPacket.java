package com.seafruits.net;

import com.seafruits.fruit.Ability;
import com.seafruits.fruit.Fruit;
import com.seafruits.fruit.FruitData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client -> server: the player pressed an ability key. */
public class UseAbilityPacket {
    private final int slot;

    public UseAbilityPacket(int slot) {
        this.slot = slot;
    }

    public static void encode(UseAbilityPacket m, FriendlyByteBuf b) {
        b.writeByte(m.slot);
    }

    public static UseAbilityPacket decode(FriendlyByteBuf b) {
        return new UseAbilityPacket(b.readByte());
    }

    public static void handle(UseAbilityPacket m, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer p = ctx.get().getSender();
        ctx.get().enqueueWork(() -> {
            if (p == null || m.slot < 0 || m.slot > 2 || !p.isAlive() || p.isSpectator()) return;
            Fruit fruit = FruitData.get(p);
            if (fruit == null) return;
            if (p.isInWater()) {
                p.displayClientMessage(Component.translatable("msg.seafruits.sea"), true);
                return;
            }
            long now = p.level().getGameTime();
            long[] cd = FruitData.cooldowns(p);
            if (cd[m.slot] > now) return;
            Ability a = fruit.ability(m.slot);
            if (a.cast().cast(p)) {
                cd[m.slot] = now + a.cooldownTicks();
                ModNetwork.sync(p);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
