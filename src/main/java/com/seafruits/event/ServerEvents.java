package com.seafruits.event;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.seafruits.SeaFruitsMod;
import com.seafruits.fruit.Fruit;
import com.seafruits.fruit.FruitData;
import com.seafruits.net.ModNetwork;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Arrays;

@Mod.EventBusSubscriber(modid = SeaFruitsMod.MODID)
public final class ServerEvents {
    private ServerEvents() {}

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p)) return;
        Fruit f = FruitData.get(p);
        if (f == null) return;

        // The sea steals the power of Devil Fruit users.
        if (p.tickCount % 10 == 0 && p.isInWater()) {
            p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 1, false, false));
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1, false, false));
            if (p.tickCount % 40 == 0) p.displayClientMessage(Component.translatable("msg.seafruits.sea"), true);
        }

        // Passive powers.
        if (p.tickCount % 20 == 0) {
            switch (f) {
                case EMBER, LAVA -> p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, false, false));
                case RADIANT -> p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, false, false));
                case DUNE -> {
                    if (p.level().getBiome(p.blockPosition()).is(net.minecraft.tags.BiomeTags.IS_BADLANDS)
                            || p.level().getBlockState(p.blockPosition().below()).is(net.minecraft.tags.BlockTags.SAND))
                        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, false, false));
                }
                default -> { }
            }
        }
    }

    @SubscribeEvent
    public static void onAttack(LivingAttackEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        Fruit f = FruitData.get(p);
        if (f == null) return;
        DamageSource src = e.getSource();
        boolean cancel = switch (f) {
            case ELASTIC -> src.is(DamageTypeTags.IS_LIGHTNING) || src.is(DamageTypeTags.IS_FALL);
            case STORM -> src.is(DamageTypeTags.IS_LIGHTNING);
            case FROST -> src.is(DamageTypeTags.IS_FREEZING);
            case EMBER, LAVA -> src.is(DamageTypeTags.IS_FIRE)
                    || (src.is(DamageTypeTags.IS_EXPLOSION) && src.getEntity() == p);
            default -> false;
        };
        if (cancel) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) ModNetwork.sync(p);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        FruitData.forget(e.getEntity());
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) ModNetwork.sync(p);
    }

    @SubscribeEvent
    public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) ModNetwork.sync(p);
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone e) {
        // Fruit powers survive death (the fruit is reborn), so carry the saved choice over.
        Fruit f = FruitData.get(e.getOriginal());
        if (f != null) FruitData.set(e.getEntity(), f);
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("devilfruit")
                .requires(s -> s.hasPermission(2))
                .then(Commands.literal("set")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .then(Commands.argument("fruit", StringArgumentType.word())
                                        .suggests((c, b) -> SharedSuggestionProvider.suggest(
                                                Arrays.stream(Fruit.values()).map(x -> x.id), b))
                                        .executes(ServerEvents::set))))
                .then(Commands.literal("clear")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(ServerEvents::clear))));
    }

    private static int set(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        Fruit f = Fruit.byId(StringArgumentType.getString(c, "fruit"));
        if (f == null) {
            c.getSource().sendFailure(Component.translatable("msg.seafruits.unknown"));
            return 0;
        }
        int n = 0;
        for (ServerPlayer p : EntityArgument.getPlayers(c, "targets")) {
            FruitData.set(p, f);
            ModNetwork.sync(p);
            n++;
        }
        c.getSource().sendSuccess(() -> Component.literal("OK: " + f.displayName), true);
        return n;
    }

    private static int clear(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        int n = 0;
        for (ServerPlayer p : EntityArgument.getPlayers(c, "targets")) {
            FruitData.set(p, null);
            ModNetwork.sync(p);
            n++;
        }
        return n;
    }
}
