package com.seafruits.fruit;

import javax.annotation.Nullable;

public enum Fruit {
    EMBER("ember", "Ember Fruit", 0xFF6A1A, 0xFFD23A, Abilities.BLAZE_FIST, Abilities.CINDER_RING, Abilities.FLARE_DASH),
    FROST("frost", "Frost Fruit", 0x7FD8FF, 0xFFFFFF, Abilities.FROST_LANCE, Abilities.DEEP_FREEZE, Abilities.GLACIER_WALL),
    STORM("storm", "Storm Fruit", 0xFFE81F, 0xFFFFFF, Abilities.THUNDER_CALL, Abilities.VOLT_STEP, Abilities.STORM_CROWN),
    ELASTIC("elastic", "Elastic Fruit", 0xD94A8C, 0xFFB3D1, Abilities.STRETCH_PUNCH, Abilities.OVERDRIVE, Abilities.SLING_DASH),
    LAVA("lava", "Lava Fruit", 0xB3200E, 0xFF7A00, Abilities.ERUPTION, Abilities.METEOR_RAIN, Abilities.MOLTEN_STEP),
    RADIANT("radiant", "Radiant Fruit", 0xFFF6A8, 0xFFFFFF, Abilities.PRISM_BEAM, Abilities.PHOTON_STEP, Abilities.DAZZLE),
    VOID("void", "Void Fruit", 0x2A1B4A, 0x8E4BFF, Abilities.GRAVITY_WELL, Abilities.REPULSE, Abilities.SHROUD),
    TREMOR("tremor", "Tremor Fruit", 0xE8E8F0, 0x4A8CFF, Abilities.SHOCKWAVE, Abilities.GROUND_POUND, Abilities.CATACLYSM),
    DUNE("dune", "Dune Fruit", 0xD9B26A, 0x9C7A3C, Abilities.SAND_BLADE, Abilities.DUST_STORM, Abilities.DUNE_SLIP),
    WARP("warp", "Warp Fruit", 0x3FB6A8, 0xBFFFF4, Abilities.SWAP, Abilities.FLOAT_FIELD, Abilities.PULSE_BLADE);

    public final String id;
    public final String displayName;
    public final int color;
    public final int color2;
    private final Ability[] abilities;

    Fruit(String id, String displayName, int color, int color2, Ability a, Ability b, Ability c) {
        this.id = id;
        this.displayName = displayName;
        this.color = color;
        this.color2 = color2;
        this.abilities = new Ability[]{a, b, c};
    }

    public String itemId() {
        return id + "_fruit";
    }

    public Ability ability(int slot) {
        return abilities[slot];
    }

    @Nullable
    public static Fruit byId(@Nullable String id) {
        if (id == null) return null;
        for (Fruit f : values()) if (f.id.equals(id)) return f;
        return null;
    }
}
