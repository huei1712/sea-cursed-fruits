package com.seafruits.fruit;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

/** Every move in the mod. Cooldowns are in ticks (20 ticks = 1 second). */
public final class Abilities {
    private Abilities() {}

    private static final int S = 20;

    // ------------------------------------------------------------------ MERA MERA (fire)
    public static final Ability BLAZE_FIST = new Ability("Blaze Fist", 8 * S, p -> {
        fireball(p, 2, 1.3);
        sound(p, SoundEvents.BLAZE_SHOOT);
        return true;
    });

    public static final Ability CINDER_RING = new Ability("Cinder Ring", 15 * S, p -> {
        Vec3 c = p.position();
        ring(p, ParticleTypes.FLAME, c.add(0, 0.3, 0), 6, 48);
        ring(p, ParticleTypes.FLAME, c.add(0, 0.8, 0), 4, 32);
        for (LivingEntity e : near(p, c, 6)) {
            e.setSecondsOnFire(6);
            hit(p, e, 5);
            knock(e, e.position().subtract(c), 0.9, 0.3);
        }
        sound(p, SoundEvents.BLAZE_SHOOT);
        return true;
    });

    public static final Ability FLARE_DASH = new Ability("Flare Dash", 6 * S, p -> {
        Vec3 look = p.getLookAngle();
        for (LivingEntity e : near(p, p.position().add(look.scale(2.5)), 3)) {
            e.setSecondsOnFire(5);
            hit(p, e, 5);
        }
        dash(p, look, 1.9);
        particles(p, ParticleTypes.FLAME, p.position().add(0, 1, 0), 40, 0.4, 0.05);
        sound(p, SoundEvents.FIRECHARGE_USE);
        return true;
    });

    // ------------------------------------------------------------------ HIE HIE (ice)
    public static final Ability FROST_LANCE = new Ability("Frost Lance", 8 * S, p -> {
        line(p, ParticleTypes.SNOWFLAKE, p.getEyePosition().add(0, -0.3, 0), aim(p, 25), 0.35);
        for (LivingEntity e : beam(p, 25, 0.6)) {
            hit(p, e, 8);
            freeze(e, 300, 3);
        }
        sound(p, SoundEvents.GLASS_BREAK);
        return true;
    });

    public static final Ability DEEP_FREEZE = new Ability("Deep Freeze", 20 * S, p -> {
        ServerLevel level = p.serverLevel();
        Vec3 c = p.position();
        ring(p, ParticleTypes.SNOWFLAKE, c.add(0, 0.3, 0), 9, 64);
        ring(p, ParticleTypes.SNOWFLAKE, c.add(0, 1.0, 0), 6, 40);
        for (LivingEntity e : near(p, c, 9)) {
            hit(p, e, 4);
            freeze(e, 400, 4);
        }
        BlockPos o = p.blockPosition();
        for (int dx = -9; dx <= 9; dx++)
            for (int dz = -9; dz <= 9; dz++) {
                if (dx * dx + dz * dz > 81) continue;
                for (int dy = -2; dy <= 1; dy++) {
                    BlockPos pos = o.offset(dx, dy, dz);
                    BlockState st = level.getBlockState(pos);
                    if (st.is(Blocks.WATER) && level.getFluidState(pos).isSource() && level.getBlockState(pos.above()).isAir())
                        level.setBlockAndUpdate(pos, Blocks.ICE.defaultBlockState());
                }
            }
        sound(p, SoundEvents.POWDER_SNOW_BREAK);
        return true;
    });

    public static final Ability GLACIER_WALL = new Ability("Glacier Wall", 12 * S, p -> {
        ServerLevel level = p.serverLevel();
        Vec3 f = p.getLookAngle().multiply(1, 0, 1);
        if (f.lengthSqr() < 1.0E-4) f = new Vec3(0, 0, 1);
        f = f.normalize();
        Vec3 side = new Vec3(-f.z, 0, f.x);
        Vec3 base = p.position().add(f.scale(3));
        for (int w = -3; w <= 3; w++)
            for (int h = 0; h < 4; h++) {
                BlockPos pos = BlockPos.containing(base.add(side.scale(w)).add(0, h, 0));
                if (level.getBlockState(pos).canBeReplaced()) level.setBlockAndUpdate(pos, Blocks.ICE.defaultBlockState());
            }
        particles(p, ParticleTypes.SNOWFLAKE, base.add(0, 1.5, 0), 60, 2, 0.05);
        sound(p, SoundEvents.GLASS_PLACE);
        return true;
    });

    // ------------------------------------------------------------------ GORO GORO (lightning)
    public static final Ability THUNDER_CALL = new Ability("Thunder Call", 10 * S, p -> {
        LivingEntity t = target(p, 40);
        Vec3 pos = t != null ? t.position() : aim(p, 40);
        bolt(p, pos);
        return true;
    });

    public static final Ability VOLT_STEP = new Ability("Volt Step", 6 * S, p -> {
        for (LivingEntity e : beam(p, 14, 0.8)) hit(p, e, 7);
        line(p, ParticleTypes.ELECTRIC_SPARK, p.getEyePosition(), aim(p, 14), 0.3);
        boolean ok = blink(p, 14);
        if (ok) sound(p, SoundEvents.LIGHTNING_BOLT_IMPACT);
        return ok;
    });

    public static final Ability STORM_CROWN = new Ability("Storm Crown", 30 * S, p -> {
        p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 200, 0, false, false));
        RandomSource r = p.getRandom();
        for (int i = 0; i < 8; i++) {
            double a = r.nextDouble() * Math.PI * 2, d = 4 + r.nextDouble() * 5;
            bolt(p, p.position().add(Math.cos(a) * d, 0, Math.sin(a) * d));
        }
        return true;
    });

    // ------------------------------------------------------------------ GOMU GOMU (rubber)
    public static final Ability STRETCH_PUNCH = new Ability("Stretch Punch", 4 * S, p -> {
        Vec3 look = p.getLookAngle();
        line(p, ParticleTypes.CLOUD, p.getEyePosition().add(0, -0.4, 0), aim(p, 12), 0.4);
        List<LivingEntity> list = beam(p, 12, 0.5);
        list.sort(Comparator.comparingDouble(e -> e.distanceToSqr(p)));
        if (!list.isEmpty()) {
            LivingEntity e = list.get(0);
            hit(p, e, 10);
            knock(e, look, 2.0, 0.35);
        }
        sound(p, SoundEvents.PLAYER_ATTACK_STRONG);
        return true;
    });

    public static final Ability OVERDRIVE = new Ability("Overdrive", 40 * S, p -> {
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 15 * S, 1));
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 15 * S, 0));
        p.addEffect(new MobEffectInstance(MobEffects.JUMP, 15 * S, 1));
        particles(p, ParticleTypes.CLOUD, p.position().add(0, 1, 0), 50, 0.5, 0.1);
        sound(p, SoundEvents.PUFFER_FISH_BLOW_UP);
        return true;
    });

    public static final Ability SLING_DASH = new Ability("Sling Dash", 7 * S, p -> {
        Vec3 look = p.getLookAngle();
        dash(p, look, 2.6);
        p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 40, 0, false, false));
        for (LivingEntity e : near(p, p.position().add(look.scale(3)), 3)) {
            hit(p, e, 6);
            knock(e, look, 1.2, 0.3);
        }
        particles(p, ParticleTypes.CLOUD, p.position().add(0, 1, 0), 30, 0.3, 0.05);
        sound(p, SoundEvents.PUFFER_FISH_BLOW_OUT);
        return true;
    });

    // ------------------------------------------------------------------ MAGU MAGU (magma)
    public static final Ability ERUPTION = new Ability("Eruption", 15 * S, p -> {
        fireball(p, 4, 1.0);
        sound(p, SoundEvents.GHAST_SHOOT);
        return true;
    });

    public static final Ability METEOR_RAIN = new Ability("Meteor Rain", 25 * S, p -> {
        ServerLevel level = p.serverLevel();
        Vec3 c = aim(p, 40);
        RandomSource r = p.getRandom();
        for (int i = 0; i < 10; i++) {
            LargeFireball f = new LargeFireball(level, p, 0, -1, 0, 1);
            f.setPos(c.x + (r.nextDouble() - 0.5) * 14, c.y + 18 + r.nextInt(8), c.z + (r.nextDouble() - 0.5) * 14);
            f.setDeltaMovement(0, -1.2, 0);
            level.addFreshEntity(f);
        }
        sound(p, SoundEvents.GHAST_SHOOT);
        return true;
    });

    public static final Ability MOLTEN_STEP = new Ability("Molten Step", 15 * S, p -> {
        ServerLevel level = p.serverLevel();
        Vec3 c = p.position();
        ring(p, ParticleTypes.LAVA, c.add(0, 0.3, 0), 5, 40);
        ring(p, ParticleTypes.FLAME, c.add(0, 0.6, 0), 4, 32);
        for (LivingEntity e : near(p, c, 5)) {
            e.setSecondsOnFire(8);
            hit(p, e, 7);
            knock(e, e.position().subtract(c), 0.8, 0.3);
        }
        BlockPos o = p.blockPosition().below();
        for (int dx = -3; dx <= 3; dx++)
            for (int dz = -3; dz <= 3; dz++) {
                if (dx * dx + dz * dz > 9 || (dx == 0 && dz == 0)) continue;
                BlockPos pos = o.offset(dx, 0, dz);
                BlockState st = level.getBlockState(pos);
                if ((st.is(BlockTags.BASE_STONE_OVERWORLD) || st.is(BlockTags.DIRT) || st.is(BlockTags.SAND))
                        && level.getBlockState(pos.above()).isAir() && p.getRandom().nextInt(3) != 0)
                    level.setBlockAndUpdate(pos, Blocks.MAGMA_BLOCK.defaultBlockState());
            }
        sound(p, SoundEvents.LAVA_EXTINGUISH);
        return true;
    });

    // ------------------------------------------------------------------ PIKA PIKA (light)
    public static final Ability PRISM_BEAM = new Ability("Prism Beam", 7 * S, p -> {
        line(p, ParticleTypes.END_ROD, p.getEyePosition().add(0, -0.3, 0), aim(p, 35), 0.25);
        for (LivingEntity e : beam(p, 35, 0.8)) {
            e.hurt(p.damageSources().indirectMagic(p, p), 12);
            e.setSecondsOnFire(2);
        }
        sound(p, SoundEvents.BEACON_ACTIVATE);
        return true;
    });

    public static final Ability PHOTON_STEP = new Ability("Photon Step", 5 * S, p -> {
        line(p, ParticleTypes.END_ROD, p.getEyePosition(), aim(p, 25), 0.3);
        boolean ok = blink(p, 25);
        if (ok) sound(p, SoundEvents.ENDERMAN_TELEPORT);
        return ok;
    });

    public static final Ability DAZZLE = new Ability("Dazzle", 20 * S, p -> {
        particles(p, ParticleTypes.FLASH, p.position().add(0, 1.5, 0), 1, 0, 0);
        particles(p, ParticleTypes.END_ROD, p.position().add(0, 1, 0), 80, 1.5, 0.15);
        for (LivingEntity e : near(p, p.position(), 12)) {
            e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 5 * S, 0));
            e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 10 * S, 0));
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 3 * S, 1));
        }
        sound(p, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST);
        return true;
    });

    // ------------------------------------------------------------------ YAMI YAMI (darkness)
    public static final Ability GRAVITY_WELL = new Ability("Gravity Well", 10 * S, p -> {
        Vec3 c = p.position();
        ring(p, ParticleTypes.PORTAL, c.add(0, 1, 0), 10, 60);
        for (LivingEntity e : near(p, c, 12)) {
            hit(p, e, 4);
            knock(e, c.subtract(e.position()), 1.3, 0.1);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 2 * S, 1));
        }
        sound(p, SoundEvents.ENDERMAN_STARE);
        return true;
    });

    public static final Ability REPULSE = new Ability("Repulse", 12 * S, p -> {
        Vec3 c = p.position();
        ring(p, ParticleTypes.SQUID_INK, c.add(0, 1, 0), 9, 60);
        for (LivingEntity e : near(p, c, 10)) {
            hit(p, e, 6);
            knock(e, e.position().subtract(c), 2.2, 0.6);
        }
        sound(p, SoundEvents.WARDEN_SONIC_BOOM);
        return true;
    });

    public static final Ability SHROUD = new Ability("Shroud", 25 * S, p -> {
        particles(p, ParticleTypes.SQUID_INK, p.position().add(0, 1, 0), 120, 3, 0.1);
        for (LivingEntity e : near(p, p.position(), 10)) {
            e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 6 * S, 0));
            e.addEffect(new MobEffectInstance(MobEffects.WITHER, 5 * S, 1));
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 8 * S, 1));
        }
        sound(p, SoundEvents.WITHER_SPAWN);
        return true;
    });

    // ------------------------------------------------------------------ GURA GURA (quake)
    public static final Ability SHOCKWAVE = new Ability("Shockwave", 8 * S, p -> {
        Vec3 look = p.getLookAngle();
        Vec3 c = p.getEyePosition().add(look.scale(4));
        particles(p, ParticleTypes.EXPLOSION, c, 6, 1, 0);
        particles(p, ParticleTypes.CLOUD, c, 30, 1, 0.1);
        for (LivingEntity e : near(p, c, 4)) {
            hit(p, e, 14);
            knock(e, look, 2.5, 0.4);
        }
        sound(p, SoundEvents.GENERIC_EXPLODE);
        return true;
    });

    public static final Ability GROUND_POUND = new Ability("Ground Pound", 15 * S, p -> {
        Vec3 c = p.position();
        BlockState ground = p.serverLevel().getBlockState(p.blockPosition().below());
        if (ground.isAir()) ground = Blocks.STONE.defaultBlockState();
        ParticleOptions dust = new BlockParticleOption(ParticleTypes.BLOCK, ground);
        ring(p, dust, c.add(0, 0.2, 0), 4, 40);
        ring(p, dust, c.add(0, 0.2, 0), 7, 60);
        ring(p, dust, c.add(0, 0.2, 0), 10, 80);
        for (LivingEntity e : near(p, c, 10)) {
            hit(p, e, 8);
            knock(e, e.position().subtract(c), 0.6, 0.9);
        }
        sound(p, SoundEvents.GENERIC_EXPLODE);
        return true;
    });

    public static final Ability CATACLYSM = new Ability("Cataclysm", 35 * S, p -> {
        Vec3 c = p.position();
        for (int r = 4; r <= 16; r += 4) ring(p, ParticleTypes.EXPLOSION, c.add(0, 0.5, 0), r, r * 3);
        for (LivingEntity e : near(p, c, 16)) {
            hit(p, e, 6);
            knock(e, e.position().subtract(c), 0.5, 0.7);
            e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 8 * S, 0));
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5 * S, 1));
        }
        sound(p, SoundEvents.GENERIC_EXPLODE);
        sound(p, SoundEvents.WARDEN_SONIC_BOOM);
        return true;
    });

    // ------------------------------------------------------------------ SUNA SUNA (sand)
    private static final ParticleOptions SAND = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState());

    public static final Ability SAND_BLADE = new Ability("Sand Blade", 7 * S, p -> {
        line(p, SAND, p.getEyePosition().add(0, -0.3, 0), aim(p, 18), 0.25);
        for (LivingEntity e : beam(p, 18, 0.6)) {
            hit(p, e, 8);
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 5 * S, 1));
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 3 * S, 1));
            p.heal(1);
        }
        sound(p, SoundEvents.SAND_BREAK);
        return true;
    });

    public static final Ability DUST_STORM = new Ability("Dust Storm", 18 * S, p -> {
        Vec3 c = p.position();
        for (int r = 3; r <= 9; r += 3) ring(p, SAND, c.add(0, 1, 0), r, r * 8);
        for (LivingEntity e : near(p, c, 9)) {
            hit(p, e, 4);
            knock(e, e.position().subtract(c), 0.7, 0.3);
            e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 5 * S, 0));
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 4 * S, 1));
        }
        sound(p, SoundEvents.SAND_BREAK);
        return true;
    });

    public static final Ability DUNE_SLIP = new Ability("Dune Slip", 6 * S, p -> {
        particles(p, SAND, p.position().add(0, 1, 0), 60, 0.5, 0.1);
        dash(p, p.getLookAngle(), 1.7);
        p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 3 * S, 0, false, false));
        sound(p, SoundEvents.SAND_STEP);
        return true;
    });

    // ------------------------------------------------------------------ OPE OPE (surgery)
    public static final Ability SWAP = new Ability("Swap", 10 * S, p -> {
        LivingEntity t = target(p, 30);
        if (t == null) {
            p.displayClientMessage(Component.translatable("msg.seafruits.no_target"), true);
            return false;
        }
        Vec3 a = p.position(), b = t.position();
        teleport(t, a);
        teleport(p, b);
        particles(p, ParticleTypes.PORTAL, a.add(0, 1, 0), 40, 0.4, 0.5);
        particles(p, ParticleTypes.PORTAL, b.add(0, 1, 0), 40, 0.4, 0.5);
        sound(p, SoundEvents.ENDERMAN_TELEPORT);
        return true;
    });

    public static final Ability FLOAT_FIELD = new Ability("Float Field", 15 * S, p -> {
        ring(p, ParticleTypes.PORTAL, p.position().add(0, 1, 0), 12, 80);
        for (LivingEntity e : near(p, p.position(), 12)) {
            e.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 2 * S, 2));
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 5 * S, 0));
        }
        sound(p, SoundEvents.BEACON_POWER_SELECT);
        return true;
    });

    public static final Ability PULSE_BLADE = new Ability("Pulse Blade", 10 * S, p -> {
        line(p, ParticleTypes.ENCHANTED_HIT, p.getEyePosition().add(0, -0.3, 0), aim(p, 20), 0.3);
        List<LivingEntity> list = beam(p, 20, 0.5);
        list.sort(Comparator.comparingDouble(e -> e.distanceToSqr(p)));
        if (!list.isEmpty()) {
            LivingEntity e = list.get(0);
            e.hurt(p.damageSources().indirectMagic(p, p), 14);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 6 * S, 2));
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 6 * S, 1));
        }
        sound(p, SoundEvents.TRIDENT_THUNDER);
        return true;
    });

    // ================================================================== helpers

    private static void sound(ServerPlayer p, SoundEvent s) {
        p.level().playSound(null, p.getX(), p.getY(), p.getZ(), s, SoundSource.PLAYERS, 1.0f, 1.0f);
    }

    private static boolean isAlly(ServerPlayer p, Entity e) {
        return (e instanceof TamableAnimal t && t.isOwnedBy(p)) || e.isAlliedTo(p);
    }

    /** Living entities around {@code c}, excluding the caster and their pets. */
    private static List<LivingEntity> near(ServerPlayer p, Vec3 c, double r) {
        return p.level().getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r),
                e -> e != p && e.isAlive() && !e.isSpectator() && !isAlly(p, e) && e.distanceToSqr(c) <= r * r);
    }

    /** First hit position of the look ray (or its end point if nothing is in the way). */
    private static Vec3 aim(ServerPlayer p, double range) {
        Vec3 eye = p.getEyePosition();
        Vec3 end = eye.add(p.getLookAngle().scale(range));
        BlockHitResult h = p.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        return h.getType() == HitResult.Type.MISS ? end : h.getLocation();
    }

    private static LivingEntity target(ServerPlayer p, double range) {
        Vec3 eye = p.getEyePosition();
        Vec3 end = aim(p, range);
        AABB box = new AABB(eye, end).inflate(1);
        EntityHitResult r = ProjectileUtil.getEntityHitResult(p.level(), p, eye, end, box,
                e -> e instanceof LivingEntity le && le.isAlive() && !le.isSpectator() && e.isPickable());
        return r != null && r.getEntity() instanceof LivingEntity le ? le : null;
    }

    /** All living entities touched by a thick ray from the player's eyes. */
    private static List<LivingEntity> beam(ServerPlayer p, double range, double width) {
        Vec3 eye = p.getEyePosition();
        Vec3 end = aim(p, range);
        AABB box = new AABB(eye, end).inflate(width + 1);
        return p.level().getEntitiesOfClass(LivingEntity.class, box,
                e -> e != p && e.isAlive() && !e.isSpectator() && !isAlly(p, e)
                        && e.getBoundingBox().inflate(width).clip(eye, end).isPresent());
    }

    private static void hit(ServerPlayer p, LivingEntity e, float dmg) {
        e.hurt(p.damageSources().playerAttack(p), dmg);
    }

    private static void knock(LivingEntity e, Vec3 dir, double strength, double up) {
        Vec3 d = dir.multiply(1, 0, 1);
        if (d.lengthSqr() > 1.0E-6) d = d.normalize().scale(strength);
        e.setDeltaMovement(d.x, up, d.z);
        e.hurtMarked = true;
    }

    private static void freeze(LivingEntity e, int ticks, int slowAmp) {
        e.setTicksFrozen(e.getTicksRequiredToFreeze() + ticks);
        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks / 2, slowAmp));
    }

    private static void dash(ServerPlayer p, Vec3 dir, double speed) {
        p.setDeltaMovement(dir.scale(speed));
        p.hurtMarked = true;
        p.fallDistance = 0;
    }

    private static void teleport(Entity e, Vec3 v) {
        if (e instanceof ServerPlayer sp) sp.connection.teleport(v.x, v.y, v.z, sp.getYRot(), sp.getXRot());
        else e.moveTo(v.x, v.y, v.z, e.getYRot(), e.getXRot());
        e.fallDistance = 0;
    }

    /** Teleport the player along their view direction, stopping before walls. */
    private static boolean blink(ServerPlayer p, double range) {
        Vec3 look = p.getLookAngle();
        Vec3 eye = p.getEyePosition();
        Vec3 hit = aim(p, range);
        boolean blocked = hit.distanceToSqr(eye.add(look.scale(range))) > 0.01;
        Vec3 dest = blocked ? hit.subtract(look.scale(0.9)) : hit;
        Vec3 feet = new Vec3(dest.x, dest.y - p.getEyeHeight(), dest.z);
        for (int i = 0; i < 8; i++) {
            Vec3 f = feet.add(0, i * 0.5, 0);
            AABB box = p.getBoundingBox().move(f.subtract(p.position()));
            if (p.level().noCollision(p, box)) {
                teleport(p, f);
                return true;
            }
        }
        return false;
    }

    private static void fireball(ServerPlayer p, int power, double speed) {
        ServerLevel level = p.serverLevel();
        Vec3 look = p.getLookAngle();
        LargeFireball f = new LargeFireball(level, p, look.x, look.y, look.z, power);
        f.setPos(p.getX() + look.x * 1.5, p.getEyeY() - 0.2 + look.y * 1.5, p.getZ() + look.z * 1.5);
        f.setDeltaMovement(look.scale(speed));
        level.addFreshEntity(f);
    }

    private static void bolt(ServerPlayer p, Vec3 pos) {
        ServerLevel level = p.serverLevel();
        LightningBolt b = EntityType.LIGHTNING_BOLT.create(level);
        if (b == null) return;
        b.moveTo(pos);
        b.setCause(p);
        level.addFreshEntity(b);
    }

    private static void particles(ServerPlayer p, ParticleOptions t, Vec3 c, int n, double spread, double speed) {
        p.serverLevel().sendParticles(t, c.x, c.y, c.z, n, spread, spread, spread, speed);
    }

    private static void ring(ServerPlayer p, ParticleOptions t, Vec3 c, double radius, int n) {
        ServerLevel l = p.serverLevel();
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n;
            l.sendParticles(t, c.x + Math.cos(a) * radius, c.y, c.z + Math.sin(a) * radius, 1, 0.05, 0.05, 0.05, 0.01);
        }
    }

    private static void line(ServerPlayer p, ParticleOptions t, Vec3 a, Vec3 b, double step) {
        Vec3 d = b.subtract(a);
        double len = d.length();
        if (len < 0.01) return;
        Vec3 u = d.scale(1 / len);
        ServerLevel l = p.serverLevel();
        for (double s = 0.8; s < len; s += step) {
            Vec3 v = a.add(u.scale(s));
            l.sendParticles(t, v.x, v.y, v.z, 1, 0.03, 0.03, 0.03, 0.0);
        }
    }
}
