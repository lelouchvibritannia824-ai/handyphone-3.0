package de.taschenhandy;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Das Handy rechts in der Hand, waehrend man normal spielt. */
public final class SidePhone {
    private SidePhone() {}

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!Handy.held || mc.player == null || mc.screen != null) return;
        int w = 104, h = 160;
        // leichtes Wippen beim Laufen
        boolean walking = mc.player.getDeltaMovement().horizontalDistanceSqr() > 0.001;
        int bob = walking ? (int) Math.round(Math.sin(System.currentTimeMillis() / 110.0) * 3) : 0;
        int x = g.guiWidth() - w - 24;
        int y = g.guiHeight() - h - 34 + bob;
        int skin = 0xFFC68E6B, shade = 0xFFA87252;

        // Arm und Handflaeche hinter dem Handy
        g.fill(x + 34, y + h - 10, x + 96, g.guiHeight(), 0xFF1D9A9A);
        g.fill(x + 30, y + h - 30, x + 100, y + h + 14, skin);
        g.fill(x + w, y + h - 70, x + w + 16, y + h + 4, shade);

        Ui.phone(g, x, y, w, h);
        for (int i = 0; i < Ui.APPS.length; i++) {
            Ui.icon(g, i, x + 12 + (i % 2) * 46, y + 24 + (i / 2) * 56, i == Handy.selected);
        }
        if (Messages.chats().stream().anyMatch(Messages::isUnread)) {
            Ui.round(g, x + 89, y + 21, 9, 9, 4, 0xFFEF4444);
        }
        g.drawCenteredString(mc.font, "Mausrad / Mitte", x + w / 2, y + h - 18, 0xFFA5B4FC);

        // Daumen und Finger vor dem Handy
        g.fill(x - 14, y + h - 50, x + 4, y + h - 32, skin);
        for (int i = 0; i < 3; i++) {
            g.fill(x + w + 2, y + h - 64 + i * 20, x + w + 12, y + h - 48 + i * 20, skin);
        }
    }
}
