package cz.phantom.minigames.client;

import cz.phantom.minigames.core.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

import static cz.phantom.minigames.client.PhantomClient.*;

public final class PhantomScreen extends Screen {
    private static final int BG = 0xF00B0812, PANEL = 0xFF161024, PURPLE = 0xFF9B5CFF, WHITE = 0xFFFFFFFF, GREY = 0xFFA79FBA;
    private static final int SIDE = 110;
    private static int page = 0;
    private EditBox input;

    public PhantomScreen() { super(Component.literal("Phantom's Minigames")); }

    private void button(String label, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run()).bounds(x, y, w, 18).build());
    }

    private void refresh(Runnable action) {
        action.run();
        rebuildWidgets();
    }

    @Override
    protected void init() {
        button("Minihry", 8, 34, SIDE - 16, () -> refresh(() -> page = 0));
        button("Hráči a boti", 8, 56, SIDE - 16, () -> refresh(() -> page = 1));
        int x = SIDE + 8, bottom = height - 26;
        if (page == 0) {
            GameType[] all = GameType.values();
            int rowH = Math.min(20, Math.max(12, (height - 70) / all.length));
            for (int i = 0; i < all.length; i++) {
                GameType g = all[i];
                addRenderableWidget(Button.builder(Component.literal((g == selected ? "> " : "") + g.title),
                        b -> refresh(() -> selected = g)).bounds(x, 34 + i * rowH, 120, rowH - 1).build());
            }
            int bx = x + 126;
            button("Lobby 30 s", bx, bottom, 70, () -> open(30));
            button("Lobby 60 s", bx + 74, bottom, 70, () -> open(60));
            button("Start", bx + 148, bottom, 50, PhantomClient::start);
            button("Stop", bx + 202, bottom, 40, () -> { match = null; LOBBY.close(); });
        } else {
            input = new EditBox(font, x, 34, 170, 18, Component.literal("vstup"));
            input.setMaxLength(64);
            addRenderableWidget(input);
            button("Test chat", x + 176, 34, 70, () -> {
                notice = LOBBY.chat(input.getValue()) ? "Hráč přidán." : "Nepřidáno (zavřené lobby, duplicita nebo špatný tvar).";
            });
            button("Přidat bota", x, 58, 90, () -> {
                String v = input.getValue();
                notice = LOBBY.addBot(v) ? "Bot přidán." : "Jméno: 3-16 znaků, bez duplicit.";
            });
            button("+10", x + 94, 58, 40, () -> LOBBY.addBots(10));
            button("+100", x + 138, 58, 40, () -> LOBBY.addBots(100));
            button("+500", x + 182, 58, 40, () -> LOBBY.addBots(500));
            button("-10 botů", x, 80, 70, () -> LOBBY.removeBots(10));
            button("Vyčistit vše", x + 74, 80, 90, () -> { LOBBY.clear(); match = null; });
            button("Demo vítěz", x + 168, 80, 80, () -> {
                boolean ok = match != null && match.forceWinner(input.getValue().trim());
                notice = ok ? "Ukázkový vítěz nastaven." : "Jde jen v zápase čistě s boty (zadej jméno živého).";
            });
        }
    }

    private void open(int seconds) {
        match = null;
        LOBBY.open(seconds);
        notice = "";
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, BG);
        g.fill(0, 0, SIDE, height, PANEL);
        g.fill(SIDE, 0, SIDE + 1, height, PURPLE);
        g.drawString(font, "PHANTOM'S", 8, 8, PURPLE);
        g.drawString(font, "MINIGAMES", 8, 18, WHITE);
        g.drawString(font, "Hráčů: " + LOBBY.size(), 8, height - 14, GREY);
        g.drawString(font, notice, SIDE + 8, 8, 0xFFFFC857);

        if (page == 0) {
            int ax = SIDE + 134, ay = 34, aw = width - ax - 8, ah = height - ay - 32;
            arena(g, ax, ay, aw, ah);
        } else {
            List<Player> list = LOBBY.players();
            int cols = Math.max(1, (width - SIDE - 16) / 100), rows = Math.max(0, (height - 112) / 10);
            for (int i = 0; i < Math.min(list.size(), cols * rows); i++) {
                Player p = list.get(i);
                g.drawString(font, p.name, SIDE + 8 + (i % cols) * 100, 106 + (i / cols) * 10, p.bot ? GREY : WHITE);
            }
        }
        super.render(g, mouseX, mouseY, delta);
    }

    private void arena(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, PURPLE);
        g.fill(x, y, x + w, y + h, 0xFF120D1F);
        int cx = x + w / 2;
        Match m = match;
        if (m == null) {
            g.drawCenteredString(font, selected.title, cx, y + 16, WHITE);
            g.drawCenteredString(font, selected.rule, cx, y + 30, GREY);
            if (LOBBY.isOpen()) {
                g.drawCenteredString(font, "Napiš do chatu: !join tvojeJmeno", cx, y + h / 2 - 12, PURPLE);
                g.drawCenteredString(font, "Start za " + (int) Math.ceil(LOBBY.secondsLeft()) + " s", cx, y + h / 2 + 4, WHITE);
            }
            return;
        }
        for (Shape s : m.shapes()) {
            g.fill(x + (int) (s.x() * w), y + (int) (s.y() * h),
                    x + (int) ((s.x() + s.w()) * w), y + (int) ((s.y() + s.h()) * h), s.color());
        }
        int size = m.players().size() > 100 ? 3 : m.players().size() > 30 ? 6 : 10;
        for (Player p : m.players()) {
            if (!p.alive) continue;
            int px = x + (int) (p.x * (w - size)), py = y + (int) (p.y * (h - size));
            int color = 0xFF000000 | (p.name.hashCode() & 0x7F7F7F) + 0x606060;
            if (m.isDoomed(p) && (int) (m.time() * 8) % 2 == 0) color = 0xFFFF2040;
            g.fill(px, py, px + size, py + size, color);
            if (size >= 6) {
                g.fill(px + 1, py + size / 3, px + 3, py + size / 3 + 2, 0xFF101010);
                g.fill(px + size - 3, py + size / 3, px + size - 1, py + size / 3 + 2, 0xFF101010);
            }
            if (m.aliveCount() <= 20) g.drawCenteredString(font, p.name, px + size / 2, py - 9, WHITE);
        }
        String head = (m.demo ? "[DEMO] " : "") + m.type.title + " | kolo " + m.round() + " | zbývá " + m.aliveCount();
        g.drawString(font, head, x + 4, y + 4, WHITE);
        if (m.winner() != null) {
            for (int i = 0; i < 60; i++) {
                int fx = x + Math.floorMod(i * 73, Math.max(1, w - 3));
                int fy = y + Math.floorMod(i * 31 + (int) (m.time() * (30 + i % 5 * 8)), Math.max(1, h - 3));
                g.fill(fx, fy, fx + 3, fy + 3, i % 2 == 0 ? PURPLE : 0xFFFFC857);
            }
            g.drawCenteredString(font, "VÍTĚZ: " + m.winner().name, cx, y + h / 2, 0xFFFFC857);
        }
    }
}
