package com.seafruits.client;

import com.seafruits.ClientState;
import com.seafruits.fruit.Ability;
import com.seafruits.fruit.Fruit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.gui.overlay.ForgeGui;

/** Cooldown bars drawn in the bottom-right corner of the screen. */
public final class CooldownOverlay {
    private static final int W = 118, ROW = 24, GAP = 3, HEAD = 14, MARGIN = 6;

    private CooldownOverlay() {}

    public static void render(ForgeGui gui, GuiGraphics g, float partial, int sw, int sh) {
        Minecraft mc = Minecraft.getInstance();
        Fruit f = ClientState.fruit;
        if (f == null || mc.options.hideGui || mc.player == null) return;
        Font font = mc.font;

        int totalH = HEAD + 3 * (ROW + GAP);
        int x = sw - W - MARGIN;
        int y = sh - totalH - MARGIN;
        int main = 0xFF000000 | f.color;

        // header
        g.fill(x, y, x + W, y + HEAD - 2, 0xB0000000);
        g.fill(x, y, x + 2, y + HEAD - 2, main);
        g.drawString(font, f.displayName, x + 6, y + 2, main, true);

        for (int i = 0; i < 3; i++) {
            Ability a = f.ability(i);
            int ry = y + HEAD + i * (ROW + GAP);
            double rem = ClientState.remaining(i, partial);
            float progress = 1f - (float) Math.min(1.0, rem / ClientState.total[i]);
            boolean ready = rem <= 0.0001;

            g.fill(x, ry, x + W, ry + ROW, 0xB0000000);
            // left accent + frame
            g.fill(x, ry, x + 2, ry + ROW, ready ? main : 0xFF555555);

            // key label
            String key = ModKeys.ABILITY[i].getTranslatedKeyMessage().getString();
            g.drawString(font, "[" + key + "]", x + 6, ry + 3, ready ? 0xFFFFFFFF : 0xFF9A9A9A, true);
            // ability name
            g.drawString(font, a.name(), x + 26, ry + 3, ready ? 0xFFFFFFFF : 0xFF9A9A9A, true);
            // time / ready text, right aligned
            Component t = ready ? Component.translatable("hud.seafruits.ready")
                    : Component.literal(String.format("%.1fs", rem / 20.0));
            g.drawString(font, t, x + W - 4 - font.width(t), ry + 3, ready ? 0xFF7CFF8A : 0xFFFFD27A, true);

            // cooldown bar
            int bx1 = x + 6, bx2 = x + W - 4, by1 = ry + 15, by2 = ry + 21;
            g.fill(bx1, by1, bx2, by2, 0xFF1A1A1A);
            int fillW = Math.round((bx2 - bx1 - 2) * progress);
            int color = ready ? main : dim(main);
            g.fill(bx1 + 1, by1 + 1, bx1 + 1 + fillW, by2 - 1, color);
            if (ready) g.fill(bx1 + 1, by1 + 1, bx2 - 1, by1 + 2, 0x55FFFFFF);
        }
    }

    private static int dim(int argb) {
        int r = (argb >> 16 & 0xFF) * 6 / 10, gr = (argb >> 8 & 0xFF) * 6 / 10, b = (argb & 0xFF) * 6 / 10;
        return 0xFF000000 | r << 16 | gr << 8 | b;
    }
}
