package com.seafruits;

import com.seafruits.item.ModItems;
import com.seafruits.net.ModNetwork;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(SeaFruitsMod.MODID)
public class SeaFruitsMod {
    public static final String MODID = "seafruits";

    public SeaFruitsMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(bus);
        ModItems.TABS.register(bus);
        bus.addListener((net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent e) -> e.enqueueWork(ModNetwork::register));
    }
}
