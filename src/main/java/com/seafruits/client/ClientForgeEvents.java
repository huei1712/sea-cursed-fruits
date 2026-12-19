package com.seafruits.client;

import com.seafruits.ClientState;
import com.seafruits.SeaFruitsMod;
import com.seafruits.net.ModNetwork;
import com.seafruits.net.UseAbilityPacket;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SeaFruitsMod.MODID, value = Dist.CLIENT)
public final class ClientForgeEvents {
    private ClientForgeEvents() {}

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused()) return;
        ClientState.tick++;
        for (int i = 0; i < 3; i++) {
            while (ModKeys.ABILITY[i].consumeClick()) {
                if (mc.screen == null && ClientState.fruit != null)
                    ModNetwork.CHANNEL.sendToServer(new UseAbilityPacket(i));
            }
        }
    }

    @SubscribeEvent
    public static void onLogout(net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut e) {
        ClientState.fruit = null;
    }
}
