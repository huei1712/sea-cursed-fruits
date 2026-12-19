package com.seafruits.item;

import com.seafruits.SeaFruitsMod;
import com.seafruits.fruit.Fruit;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Map;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, SeaFruitsMod.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SeaFruitsMod.MODID);

    public static final Map<Fruit, RegistryObject<Item>> FRUITS = new EnumMap<>(Fruit.class);
    public static final RegistryObject<Item> MYSTERIOUS = ITEMS.register("mystery_fruit", () -> new DevilFruitItem(null));

    static {
        for (Fruit f : Fruit.values()) FRUITS.put(f, ITEMS.register(f.itemId(), () -> new DevilFruitItem(f)));
    }

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("devil_fruits", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.seafruits"))
            .icon(() -> new ItemStack(FRUITS.get(Fruit.ELASTIC).get()))
            .displayItems((params, out) -> {
                out.accept(MYSTERIOUS.get());
                for (Fruit f : Fruit.values()) out.accept(FRUITS.get(f).get());
            })
            .build());

    private ModItems() {}
}
