package com.seafruits.item;

import com.seafruits.ClientState;
import com.seafruits.fruit.Fruit;
import com.seafruits.fruit.FruitData;
import com.seafruits.net.ModNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** A Devil Fruit. {@code fruit == null} means the mysterious fruit that grants a random power. */
public class DevilFruitItem extends Item {
    @Nullable
    private final Fruit fruit;

    public DevilFruitItem(@Nullable Fruit fruit) {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));
        this.fruit = fruit;
    }

    @Nullable
    public Fruit fruit() {
        return fruit;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean has = level.isClientSide ? ClientState.fruit != null : FruitData.get(player) != null;
        if (has) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("msg.seafruits.already"), true);
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.EAT;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 40;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof ServerPlayer p && FruitData.get(p) == null) {
            Fruit granted = fruit != null ? fruit : Fruit.values()[p.getRandom().nextInt(Fruit.values().length)];
            FruitData.set(p, granted);
            ModNetwork.sync(p);
            level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 1f, 1f);
            p.displayClientMessage(Component.translatable("msg.seafruits.eaten", granted.displayName)
                    .withStyle(Style.EMPTY.withColor(granted.color)), false);
            p.displayClientMessage(Component.translatable("msg.seafruits.curse"), false);
            if (!p.getAbilities().instabuild) stack.shrink(1);
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tip, TooltipFlag flag) {
        if (fruit == null) {
            tip.add(Component.translatable("tooltip.seafruits.random").withStyle(ChatFormatting.GRAY));
            return;
        }
        String[] keys = {"Z", "X", "C"};
        for (int i = 0; i < 3; i++)
            tip.add(Component.literal("[" + keys[i] + "] " + fruit.ability(i).name())
                    .withStyle(Style.EMPTY.withColor(fruit.color)));
        tip.add(Component.translatable("tooltip.seafruits.one_only").withStyle(ChatFormatting.DARK_GRAY));
    }
}
