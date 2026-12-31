package com.example.bloxfruits.client.hud;

import com.example.bloxfruits.BloxFruits;
import com.example.bloxfruits.client.ClientSetup;
import com.example.bloxfruits.fruit.FruitKit;
import com.example.bloxfruits.fruit.FruitKits;
import com.example.bloxfruits.fruit.FruitType;
import com.example.bloxfruits.fruit.Move;
import com.example.bloxfruits.network.Network;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import java.util.Locale;

/** Right-side panel: five skill slots, then energy, XP and strength bars. */
public class FruitHud implements IGuiOverlay {
    private static final int W = 142, SLOT = 26, H = 16 + 5 * SLOT + 62;
    private static final String[] KEYS = {"z", "x", "c", "v", "f"};

    private static ResourceLocation gui(String path) {
        return new ResourceLocation(BloxFruits.ID, "textures/gui/" + path + ".png");
    }

    @Override
    public void render(ForgeGui forgeGui, GuiGraphics g, float partial, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        Network.Sync s = ClientFruitData.state;
        if (s == null || mc.player == null || mc.options.hideGui || mc.player.isSpectator()) return;
        FruitType type = FruitType.byName(s.fruit());
        FruitKit kit = FruitKits.get(type);
        if (type == FruitType.NONE || kit == null) return;

        String theme = type.name().toLowerCase(Locale.ROOT);
        int accent = kit.color();
        Font font = mc.font;
        float scale = Math.min(1f, Math.min((height - 40f) / H, width * 0.34f / W));

        g.pose().pushPose();
        g.pose().translate(width - W * scale - 4, (height - H * scale) / 2f, 0);
        g.pose().scale(scale, scale, 1);
        RenderSystem.enableBlend();

        nineSlice(g, gui("hud_panel_" + theme), 0, 0, W, H, 48, 8);
        g.drawCenteredString(font, (type == FruitType.ICE ? "ICE" : "FLAME") + " FRUIT", W / 2, 5, accent);

        int y = 16;
        for (int i = 0; i < 5; i++, y += SLOT) {
            Move move = kit.moves()[i];
            int cd = i < s.cooldowns().length ? s.cooldowns()[i] : 0;
            boolean low = s.energy() < move.energy();
            nineSlice(g, gui(cd > 0 || low ? "slot_cooldown" : "slot_ready"), 4, y, W - 8, SLOT - 2, 32, 6);
            g.blit(gui("skill/" + theme + "_" + KEYS[i]), 7, y + 2, 20, 20, 0, 0, 32, 32, 32, 32);

            g.drawString(font, move.name(), 31, y + 3, low ? 0xFF8A8A8A : 0xFFFFFFFF);
            String key = "[" + ClientSetup.KEYS[i].getTranslatedKeyMessage().getString() + "]";
            g.drawString(font, key, 31, y + 13, accent);
            String state = cd > 0 ? String.format(Locale.ROOT, "%.1fs", cd / 20f) : low ? "Low energy" : "Ready";
            int color = cd > 0 ? 0xFFFFE066 : low ? 0xFFE07070 : 0xFF9CFF9C;

            if (cd > 0 || low) {
                float left = low && cd == 0 ? 1f : Math.min(1f, cd / (float) move.cooldown());
                int fill = (int) Math.ceil((SLOT - 4) * left);
                g.fill(5, y + SLOT - 3 - fill, W - 5, y + SLOT - 3, 0x90000000);
            }
            g.pose().pushPose();
            g.pose().translate(0, 0, 10);
            g.drawString(font, state, W - 8 - font.width(state), y + 13, color);
            g.pose().popPose();
        }

        double energy = s.energy() / Math.max(1, s.maxEnergy());
        double xp = s.level() >= s.maxLevel() ? 1 : s.xp() / (double) Math.max(1, s.xpNeeded());
        bar(g, font, y + 1, "Energy " + (int) s.energy() + "/" + (int) s.maxEnergy(), energy, accent);
        bar(g, font, y + 20, "Lv. " + s.level() + "/" + s.maxLevel()
                + (s.level() >= s.maxLevel() ? " MAX" : "  XP " + s.xp() + "/" + s.xpNeeded()), xp, 0xFF5CE06A);
        bar(g, font, y + 39, "Strength " + s.points(), s.points() / (double) Math.max(1, s.maxLevel() - 1), 0xFFFFC24A);

        RenderSystem.disableBlend();
        g.pose().popPose();
    }

    private static void bar(GuiGraphics g, Font font, int y, String label, double ratio, int color) {
        g.drawString(font, label, 7, y, 0xFFFFFFFF);
        g.fill(6, y + 10, W - 6, y + 17, 0xFF000000);
        g.fill(7, y + 11, W - 7, y + 16, 0xFF25252F);
        int w = (int) ((W - 14) * Math.max(0, Math.min(1, ratio)));
        g.fill(7, y + 11, 7 + w, y + 16, color);
        g.fill(7, y + 11, 7 + w, y + 12, 0x60FFFFFF);
    }

    /** Vanilla removed blitNineSliced in 1.20.2, so the nine pieces are drawn by hand. */
    private static void nineSlice(GuiGraphics g, ResourceLocation t, int x, int y, int w, int h, int size, int b) {
        int[] dx = {x, x + b, x + w - b}, dw = {b, w - 2 * b, b};
        int[] dy = {y, y + b, y + h - b}, dh = {b, h - 2 * b, b};
        int[] uv = {0, b, size - b}, len = {b, size - 2 * b, b};
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                g.blit(t, dx[i], dy[j], dw[i], dh[j], uv[i], uv[j], len[i], len[j], size, size);
    }
}
