package com.seafruits.net;

import com.seafruits.ClientState;
import com.seafruits.fruit.Fruit;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Server -> client: current fruit and cooldowns. */
public class SyncPacket {
    private final String fruit;
    private final int[] remaining;
    private final int[] total;

    public SyncPacket(String fruit, int[] remaining, int[] total) {
        this.fruit = fruit;
        this.remaining = remaining;
        this.total = total;
    }

    public static void encode(SyncPacket m, FriendlyByteBuf b) {
        b.writeUtf(m.fruit);
        for (int i = 0; i < 3; i++) {
            b.writeVarInt(m.remaining[i]);
            b.writeVarInt(m.total[i]);
        }
    }

    public static SyncPacket decode(FriendlyByteBuf b) {
        String f = b.readUtf();
        int[] r = new int[3], t = new int[3];
        for (int i = 0; i < 3; i++) {
            r[i] = b.readVarInt();
            t[i] = b.readVarInt();
        }
        return new SyncPacket(f, r, t);
    }

    public static void handle(SyncPacket m, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> ClientState.apply(Fruit.byId(m.fruit), m.remaining, m.total));
        ctx.get().setPacketHandled(true);
    }
}
