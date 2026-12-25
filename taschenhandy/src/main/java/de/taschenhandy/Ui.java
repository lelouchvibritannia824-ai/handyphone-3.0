package de.taschenhandy;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Gemeinsame Zeichenfunktionen fuer das Handy. */
public final class Ui {
    public static final String[] APPS = {"Kontakte", "Chats", "Ort", "Discord"};
    private static final int[] TOP = {0xFF60A5FA, 0xFF4ADE80, 0xFFFB7185, 0xFF818CF8};
    private static final int[] BOTTOM = {0xFF2563EB, 0xFF16A34A, 0xFFE11D48, 0xFF4F46E5};
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private Ui() {}

    public static void round(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        for (int i = 0; i < r; i++) {
            int inset = r - (int) Math.round(Math.sqrt(r * r - (r - i - 0.5) * (r - i - 0.5)));
            g.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            g.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
        g.fill(x, y + r, x + w, y + h - r, color);
    }

    public static void phone(GuiGraphics g, int x, int y, int w, int h) {
        Font font = Minecraft.getInstance().font;
        round(g, x - 6, y - 6, w + 12, h + 12, 12, 0xFF52525B);
        round(g, x - 5, y - 5, w + 10, h + 10, 11, 0xFF09090B);
        g.fill(x + w + 6, y + 30, x + w + 8, y + 60, 0xFF52525B);
        g.fillGradient(x, y + 6, x + w, y + h - 6, 0xFF312E81, 0xFF0F172A);
        round(g, x, y, w, 12, 6, 0xFF312E81);
        round(g, x, y + h - 12, w, 12, 6, 0xFF0F172A);
        round(g, x + w / 2 - 16, y + 3, 32, 8, 4, 0xFF000000);
        g.drawString(font, LocalTime.now().format(TIME), x + 6, y + 4, 0xFFFFFFFF);
        g.fill(x + w - 18, y + 5, x + w - 7, y + 10, 0xFF4ADE80);
        g.fill(x + w - 7, y + 6, x + w - 6, y + 9, 0xFF4ADE80);
        round(g, x + w / 2 - 22, y + h - 5, 44, 3, 1, 0x99FFFFFF);
    }

    /** App-Symbol 34x34 mit Namen darunter. */
    public static void icon(GuiGraphics g, int app, int x, int y, boolean marked) {
        Font font = Minecraft.getInstance().font;
        if (marked) round(g, x - 3, y - 3, 40, 40, 11, 0xFFFFFFFF);
        round(g, x, y, 34, 34, 9, BOTTOM[app]);
        round(g, x + 2, y + 1, 30, 16, 7, TOP[app]);
        int c = 0xFFFFFFFF;
        switch (app) {
            case 0 -> {
                round(g, x + 12, y + 7, 10, 10, 5, c);
                round(g, x + 8, y + 19, 18, 9, 4, c);
            }
            case 1 -> {
                round(g, x + 6, y + 8, 22, 15, 6, c);
                g.fill(x + 10, y + 22, x + 14, y + 27, c);
            }
            case 2 -> {
                round(g, x + 10, y + 6, 14, 14, 7, c);
                g.fill(x + 14, y + 18, x + 20, y + 24, c);
                g.fill(x + 16, y + 24, x + 18, y + 28, c);
                round(g, x + 14, y + 10, 6, 6, 3, BOTTOM[app]);
            }
            default -> {
                round(g, x + 7, y + 8, 20, 6, 3, c);
                g.fill(x + 7, y + 12, x + 10, y + 20, c);
                g.fill(x + 24, y + 12, x + 27, y + 20, c);
                round(g, x + 6, y + 18, 8, 10, 3, c);
                round(g, x + 20, y + 18, 8, 10, 3, c);
            }
        }
        g.drawCenteredString(font, APPS[app], x + 17, y + 38, marked ? 0xFFFDE047 : 0xFFFFFFFF);
    }
}
