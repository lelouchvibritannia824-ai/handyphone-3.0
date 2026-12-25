package de.taschenhandy;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.Level;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** Das Handy in der Mitte, mit dem Mauszeiger bedienbar. */
public class PhoneScreen extends Screen {
    private static final int W = 180, H = 220, ROWS = 5;
    private static final int BLUE = 0xFF3B82F6, GRAY = 0xFF334155, RED = 0xFFDC2626, VIOLET = 0xFF5865F2;

    private enum View { HOME, CONTACTS, CHATS, PLACE, DISCORD, CHAT }

    private record Tap(String label, int x, int y, int w, int color, Runnable action) {}

    private final List<Tap> taps = new ArrayList<>();
    private View view;
    private String contact, note = "";
    private int page;
    private EditBox input;
    private List<String> shown = new ArrayList<>();

    public PhoneScreen(int app) {
        super(Component.literal("Taschenhandy"));
        view = viewFor(app);
    }

    private static View viewFor(int app) {
        return new View[]{View.CONTACTS, View.CHATS, View.PLACE, View.DISCORD}[app];
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }

    private void open(View next) {
        view = next;
        page = 0;
        note = "";
        rebuildWidgets();
    }

    private void tap(String label, int x, int y, int w, int color, Runnable action) {
        taps.add(new Tap(label, x, y, w, color, action));
    }

    @Override
    protected void init() {
        int x = left() + 8, y = top();
        taps.clear();
        input = null;
        shown = new ArrayList<>();
        if (view == View.HOME) return;
        if (view == View.CHAT) {
            tap("Discord-Anruf", x, y + H - 68, 81, VIOLET, this::discordCall);
            tap("Beitreten", x + 83, y + H - 68, 81, VIOLET, this::joinCall);
            input = field(x, y + H - 48, W - 62, 200, "Nachricht");
            tap(">>", x + W - 44, y + H - 48, 28, BLUE, this::submit);
            tap("<", x, y + H - 28, 24, GRAY, () -> open(View.CHATS));
            tap("Ort", x + 26, y + H - 28, 40, GRAY, () -> sendLocation(contact));
            tap("Voice", x + 68, y + H - 28, 46, GRAY, this::voiceInvite);
            tap("Löschen", x + 116, y + H - 28, 48, RED, () -> {
                Store.remove(contact);
                open(View.CONTACTS);
            });
            return;
        }
        tap("Home", x, y + H - 28, 56, GRAY, () -> open(View.HOME));
        if (view == View.DISCORD) {
            input = field(x, y + 50, W - 16, 100, "Einladungslink");
            input.setValue(Store.discord());
            tap("Speichern", x, y + 76, W - 16, VIOLET, this::submit);
            return;
        }
        int offset = 30;
        if (view == View.CONTACTS) {
            input = field(x, y + 30, W - 42, 16, "Spielername");
            tap("+", x + W - 36, y + 30, 20, BLUE, this::submit);
            offset = 54;
        }
        List<String> all = view == View.CHATS ? Messages.chats() : Store.contacts();
        int pages = Math.max(1, (all.size() + ROWS - 1) / ROWS);
        page = Math.max(0, Math.min(page, pages - 1));
        shown = all.subList(page * ROWS, Math.min(all.size(), (page + 1) * ROWS));
        for (int i = 0; i < shown.size(); i++) {
            String name = shown.get(i);
            tap(name, x, y + offset + i * 23, W - 16, 0xFF1E293B, () -> {
                if (view == View.PLACE) {
                    sendLocation(name);
                } else {
                    contact = name;
                    Messages.markRead(name);
                    open(View.CHAT);
                }
            });
        }
        tap("<", x + W - 60, y + H - 28, 20, GRAY, () -> { page--; rebuildWidgets(); });
        tap(">", x + W - 36, y + H - 28, 20, GRAY, () -> { page++; rebuildWidgets(); });
    }

    private EditBox field(int x, int y, int w, int max, String hint) {
        EditBox box = new EditBox(font, x + 5, y + 5, w - 10, 12, Component.literal(hint));
        box.setBordered(false);
        box.setMaxLength(max);
        box.setHint(Component.literal(hint));
        addRenderableWidget(box);
        setInitialFocus(box);
        return box;
    }

    private void submit() {
        if (input == null) return;
        String text = input.getValue().trim();
        if (text.isEmpty()) return;
        if (view == View.CONTACTS) {
            if (Store.add(text)) rebuildWidgets();
            else note = "Name ungültig oder schon da";
        } else if (view == View.DISCORD) {
            note = Store.setDiscord(text) ? "Gespeichert" : "Kein Discord-Link";
        } else if (view == View.CHAT && send(contact, text)) {
            input.setValue("");
        }
    }

    private boolean isOnline(String name) {
        return Messages.onlinePlayers().stream().anyMatch(name::equalsIgnoreCase);
    }

    private boolean send(String to, String text) {
        if (!isOnline(to)) {
            note = to + " ist nicht hier online";
            return false;
        }
        Messages.send(to, text);
        note = "Gesendet";
        return true;
    }

    private void sendLocation(String to) {
        var pos = minecraft.player.blockPosition();
        var dim = minecraft.level.dimension();
        String world = dim == Level.NETHER ? "Nether" : dim == Level.END ? "End" : "Oberwelt";
        send(to, "Ich bin bei " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + " (" + world + ")");
    }

    private void discordCall() {
        String link = Store.discord();
        if (link.isEmpty()) {
            note = "Erst Link in Discord speichern";
            return;
        }
        send(contact, "Anruf auf Discord: " + link);
        ConfirmLinkScreen.confirmLinkNow(this, link);
    }

    private void joinCall() {
        List<String> history = Messages.history(contact);
        for (int i = history.size() - 1; i >= 0; i--) {
            String link = history.get(i).startsWith("Du: ") ? null : Store.findInvite(history.get(i));
            if (link != null) {
                ConfirmLinkScreen.confirmLinkNow(this, link);
                return;
            }
        }
        note = "Keine Einladung da";
    }

    private void voiceInvite() {
        minecraft.player.connection.sendCommand("voicechat invite " + contact);
        note = "Eingeladen (Gruppe nötig)";
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (input != null && (event.key() == GLFW.GLFW_KEY_ENTER || event.key() == GLFW.GLFW_KEY_KP_ENTER)) {
            submit();
            return true;
        }
        return super.keyPressed(event);
    }

    private int iconX(int i) { return left() + 40 + (i % 2) * 66; }
    private int iconY(int i) { return top() + 44 + (i / 2) * 70; }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == GLFW.GLFW_MOUSE_BUTTON_MIDDLE) {
            onClose(); // zurueck an die Seite
            return true;
        }
        if (event.button() == 0) {
            if (view == View.HOME) {
                for (int i = 0; i < Ui.APPS.length; i++) {
                    if (inside(event.x(), event.y(), iconX(i), iconY(i), 34, 46)) {
                        Handy.selected = i;
                        open(viewFor(i));
                        return true;
                    }
                }
            }
            for (Tap t : taps) {
                if (inside(event.x(), event.y(), t.x(), t.y(), t.w(), 20)) {
                    t.action().run();
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        Ui.phone(g, left(), top(), W, H);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        if (input != null) {
            Ui.round(g, input.getX() - 5, input.getY() - 5, input.getWidth() + 10, 20, 6, 0xFF020617);
        }
        super.render(g, mouseX, mouseY, delta);
        int x = left() + 8, y = top();

        for (Tap t : taps) {
            boolean hover = inside(mouseX, mouseY, t.x(), t.y(), t.w(), 20);
            Ui.round(g, t.x(), t.y(), t.w(), 20, 6, hover ? 0xFF64748B : t.color());
            if (shown.contains(t.label())) {
                Ui.round(g, t.x() + 3, t.y() + 3, 14, 14, 7, BLUE);
                g.drawCenteredString(font, t.label().substring(0, 1).toUpperCase(), t.x() + 10, t.y() + 6, 0xFFFFFFFF);
                g.drawString(font, t.label(), t.x() + 22, t.y() + 6, 0xFFFFFFFF);
                if (isOnline(t.label())) Ui.round(g, t.x() + 12, t.y() + 13, 6, 6, 3, 0xFF4ADE80);
                if (Messages.isUnread(t.label())) Ui.round(g, t.x() + t.w() - 12, t.y() + 7, 6, 6, 3, 0xFFEF4444);
            } else {
                g.drawCenteredString(font, t.label(), t.x() + t.w() / 2, t.y() + 6, 0xFFFFFFFF);
            }
        }

        if (view == View.HOME) {
            for (int i = 0; i < Ui.APPS.length; i++) {
                Ui.icon(g, i, iconX(i), iconY(i), inside(mouseX, mouseY, iconX(i), iconY(i), 34, 46));
            }
            return;
        }
        String title = switch (view) {
            case CONTACTS -> "Kontakte";
            case CHATS -> "Chats";
            case PLACE -> "Ort senden an";
            case DISCORD -> "Discord-Anruf";
            default -> contact + (isOnline(contact) ? " (online)" : " (offline)");
        };
        g.drawString(font, title, x, y + 17, 0xFFFFFFFF);

        if (view == View.CHAT) {
            Messages.markRead(contact);
            bubbles(g, x, y + 30, y + H - 84);
        } else if (view == View.DISCORD) {
            g.drawString(font, "Link zum Sprachkanal:", x, y + 36, 0xFFA5B4FC);
        } else if (shown.isEmpty()) {
            g.drawString(font, view == View.CHATS ? "Noch keine Chats" : "Noch keine Kontakte",
                    x, y + 62, 0xFF94A3B8);
        }
        int noteY = view == View.CHAT ? y + H - 80 : y + H - 40;
        g.drawString(font, font.plainSubstrByWidth(note, W - 16), x, noteY, 0xFFFDE047);
    }

    /** Sprechblasen von unten nach oben: eigene rechts, fremde links. */
    private void bubbles(GuiGraphics g, int x, int minY, int maxY) {
        List<String> history = Messages.history(contact);
        int y = maxY;
        for (int i = history.size() - 1; i >= 0; i--) {
            boolean own = history.get(i).startsWith("Du: ");
            String text = history.get(i).substring(history.get(i).indexOf(": ") + 2);
            List<FormattedCharSequence> lines = font.split(Component.literal(text), 118);
            int height = lines.size() * 10 + 6;
            y -= height;
            if (y < minY) return;
            int w = lines.stream().mapToInt(font::width).max().orElse(0) + 10;
            int bx = own ? x + W - 16 - w : x;
            Ui.round(g, bx, y, w, height, 5, own ? 0xFF16A34A : 0xFF334155);
            for (int l = 0; l < lines.size(); l++) {
                g.drawString(font, lines.get(l), bx + 5, y + 4 + l * 10, 0xFFFFFFFF);
            }
            y -= 3;
        }
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
