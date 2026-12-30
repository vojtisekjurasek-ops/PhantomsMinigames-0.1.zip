package cz.phantom.minigames.core;

import java.util.*;
import java.util.regex.*;

/** Registrace přes !join a lokální boti. */
public final class Lobby {
    public static final int MAX = 500;
    private static final Pattern JOIN = Pattern.compile("^\\s*!join\\s+\\.?([A-Za-z0-9_]{3,16})\\s*$", Pattern.CASE_INSENSITIVE);
    private final Map<String, Player> players = new LinkedHashMap<>();
    private int botNo = 1;
    private float secondsLeft = 0;
    private boolean open = false;

    public void open(int seconds) { open = true; secondsLeft = seconds; }
    public boolean isOpen() { return open; }
    public float secondsLeft() { return secondsLeft; }

    /** Vrací true jen v okamžiku, kdy časovač právě doběhl. */
    public boolean tick(float dt) {
        if (!open) return false;
        secondsLeft -= dt;
        if (secondsLeft > 0) return false;
        secondsLeft = 0;
        open = false;
        return true;
    }

    public void close() { open = false; }

    public boolean chat(String message) {
        if (!open || message == null) return false;
        Matcher m = JOIN.matcher(message);
        return m.matches() && add(m.group(1), false);
    }

    private boolean add(String name, boolean bot) {
        if (players.size() >= MAX) return false;
        return players.putIfAbsent(name.toLowerCase(Locale.ROOT), new Player(name, bot)) == null;
    }

    public boolean addBot(String custom) {
        if (custom != null && !custom.isBlank()) {
            String n = custom.trim();
            return n.matches("[A-Za-z0-9_]{3,16}") && add(n, true);
        }
        if (players.size() >= MAX) return false;
        while (!add("Bot_" + botNo++, true)) { }
        return true;
    }

    public void addBots(int count) { for (int i = 0; i < count && addBot(null); i++) { } }

    public void removeBots(int count) {
        List<String> keys = new ArrayList<>(players.keySet());
        for (int i = keys.size() - 1; i >= 0 && count > 0; i--) {
            if (players.get(keys.get(i)).bot) { players.remove(keys.get(i)); count--; }
        }
    }

    public void clear() { players.clear(); open = false; botNo = 1; }
    public List<Player> players() { return new ArrayList<>(players.values()); }
    public int size() { return players.size(); }
    public boolean onlyBots() { return players.values().stream().allMatch(p -> p.bot); }
}
