package com.seafruits.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public final class ModKeys {
    public static final String CATEGORY = "key.categories.seafruits";
    public static final KeyMapping[] ABILITY = {
            key("key.seafruits.ability1", GLFW.GLFW_KEY_Z),
            key("key.seafruits.ability2", GLFW.GLFW_KEY_X),
            key("key.seafruits.ability3", GLFW.GLFW_KEY_C),
    };

    private ModKeys() {}

    private static KeyMapping key(String name, int code) {
        return new KeyMapping(name, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, code, CATEGORY);
    }
}
