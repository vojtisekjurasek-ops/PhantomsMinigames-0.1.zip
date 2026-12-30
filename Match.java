package cz.phantom.minigames.core;

import java.util.*;

/** Jeden zápas: kola MOVE -> REVEAL, dokud nezůstane jediný hráč. */
public final class Match {
    public enum Phase { MOVE, REVEAL, FINISHED }
    private static final float MOVE_TIME = 2.2f, REVEAL_TIME = 1.4f;
    private static final int[] COLORS = {0xFFD94A5A, 0xFF3E8EDE, 0xFF3FBF77, 0xFFE0B438};

    public final GameType type;
    public final boolean demo;
    private final List<Player> players;
    private final Random rng;
    private final List<Player> losers = new ArrayList<>();
    private final List<Shape> shapes = new ArrayList<>();
    private Phase phase;
    private Player forced, winner;
    private float t;
    private int round;

    public Match(GameType type, List<Player> entrants, Random rng) {
        if (entrants.size() < 2) throw new IllegalArgumentException("Jsou potřeba aspoň 2 hráči");
        this.type = type;
        this.rng = rng;
        this.players = entrants;
        this.demo = entrants.stream().allMatch(p -> p.bot);
        for (Player p : players) {
            p.alive = true;
            p.x = 0.05f + rng.nextFloat() * 0.9f;
            p.y = 0.05f + rng.nextFloat() * 0.9f;
        }
        startRound();
    }

    /** Vynucený vítěz jde jen u čistě botového (ukázkového) zápasu. */
    public boolean forceWinner(String name) {
        if (!demo) return false;
        for (Player p : players) {
            if (p.alive && p.name.equalsIgnoreCase(name) && !losers.contains(p)) { forced = p; return true; }
        }
        return false;
    }

    public List<Player> players() { return players; }
    public List<Shape> shapes() { return shapes; }
    public Phase phase() { return phase; }
    public Player winner() { return winner; }
    public int round() { return round; }
    public float time() { return t; }
    public int aliveCount() { return (int) players.stream().filter(p -> p.alive).count(); }

    private void startRound() {
        round++;
        phase = Phase.MOVE;
        t = 0;
        List<Player> alive = new ArrayList<>(players.stream().filter(p -> p.alive).toList());
        Collections.shuffle(alive, rng);
        if (forced != null && alive.remove(forced)) alive.add(forced);
        int out = Math.max(1, Math.min(alive.size() - 1, Math.round(alive.size() * 0.35f)));
        losers.clear();
        losers.addAll(alive.subList(0, out));
        shapes.clear();
        arrange(alive);
    }

    private void target(Player p, float x, float y) {
        p.fromX = p.x;
        p.fromY = p.y;
        p.toX = Math.max(0.01f, Math.min(0.99f, x));
        p.toY = Math.max(0.01f, Math.min(0.99f, y));
    }

    private float jitter(float range) { return (rng.nextFloat() - 0.5f) * range; }

    private void arrange(List<Player> alive) {
        switch (type.style) {
            case RACE -> {
                shapes.add(new Shape(0.92f, 0, 0.02f, 1, 0xFFFFFFFF));
                for (int i = 0; i < alive.size(); i++) {
                    Player p = alive.get(i);
                    boolean lose = losers.contains(p);
                    float base = 0.1f + Math.min(round, 8) * 0.09f;
                    float x = lose ? base * 0.45f + jitter(0.05f) : base + jitter(0.1f);
                    target(p, x, (players.indexOf(p) + 0.5f) / players.size());
                }
            }
            case ZONES -> {
                int bad = rng.nextInt(4);
                for (int z = 0; z < 4; z++) shapes.add(new Shape(z * 0.25f + 0.01f, 0.1f, 0.23f, 0.8f, COLORS[z]));
                for (Player p : alive) {
                    int z = losers.contains(p) ? bad : (bad + 1 + rng.nextInt(3)) % 4;
                    target(p, z * 0.25f + 0.125f + jitter(0.18f), 0.5f + jitter(0.7f));
                }
                shapes.add(new Shape(bad * 0.25f + 0.01f, 0.1f, 0.23f, 0.03f, 0xFF000000));
            }
            case SPOTS -> {
                int safe = alive.size() - losers.size();
                int cols = (int) Math.ceil(Math.sqrt(safe));
                int rows = (safe + cols - 1) / cols;
                int i = 0;
                for (Player p : alive) {
                    if (losers.contains(p)) { target(p, rng.nextFloat(), rng.nextBoolean() ? 0.04f : 0.96f); continue; }
                    float x = (i % cols + 0.5f) / cols, y = 0.12f + 0.76f * (i / cols + 0.5f) / rows;
                    float w = Math.min(0.08f, 0.8f / cols), h = Math.min(0.1f, 0.6f / rows);
                    shapes.add(new Shape(x - w / 2, y - h / 2, w, h, 0xFF7A5C3A));
                    target(p, x, y);
                    i++;
                }
            }
            case RING -> {
                float r = Math.max(0.14f, 0.4f - round * 0.035f);
                shapes.add(new Shape(0.5f - r, 0.5f - r, r * 2, r * 2, 0xFF4B3A78));
                for (Player p : alive) {
                    if (losers.contains(p)) {
                        double a = rng.nextDouble() * Math.PI * 2;
                        target(p, 0.5f + (float) Math.cos(a) * 0.48f, 0.5f + (float) Math.sin(a) * 0.48f);
                    } else target(p, 0.5f + jitter(r * 1.7f), 0.5f + jitter(r * 1.7f));
                }
            }
            case LANES -> {
                int bad = rng.nextInt(5);
                for (int l = 0; l < 5; l++) shapes.add(new Shape(0, l * 0.2f + 0.02f, 1, 0.16f, 0xFF2D4A6B));
                for (Player p : alive) {
                    int l = losers.contains(p) ? bad : (bad + 1 + rng.nextInt(4)) % 5;
                    target(p, 0.1f + rng.nextFloat() * 0.8f, l * 0.2f + 0.1f + jitter(0.1f));
                }
                shapes.add(new Shape(0, bad * 0.2f + 0.02f, 0.02f, 0.16f, 0xFFFF3355));
            }
            case BLASTS -> {
                float cx = 0.2f + rng.nextFloat() * 0.6f, cy = 0.25f + rng.nextFloat() * 0.5f;
                shapes.add(new Shape(cx - 0.16f, cy - 0.2f, 0.32f, 0.4f, 0xFF55222A));
                for (Player p : alive) {
                    if (losers.contains(p)) target(p, cx + jitter(0.28f), cy + jitter(0.36f));
                    else {
                        float x, y;
                        do { x = rng.nextFloat(); y = rng.nextFloat(); }
                        while (Math.abs(x - cx) < 0.18f && Math.abs(y - cy) < 0.22f);
                        target(p, x, y);
                    }
                }
            }
            case FLOOD -> {
                for (Player p : alive) {
                    float y = losers.contains(p) ? 0.72f + rng.nextFloat() * 0.25f : 0.05f + rng.nextFloat() * 0.5f;
                    target(p, rng.nextFloat(), y);
                }
                shapes.add(new Shape(0, 0.68f, 1, 0.32f, 0xFF1F5FA8));
            }
            case DUELS -> {
                shapes.add(new Shape(0.05f, 0.05f, 0.9f, 0.9f, 0xFF3A2A4F));
                for (Player p : alive) target(p, 0.2f + rng.nextFloat() * 0.6f, 0.2f + rng.nextFloat() * 0.6f);
            }
        }
    }

    public void tick(float dt) {
        if (phase == Phase.FINISHED) { t += dt; return; }
        t += dt;
        if (phase == Phase.MOVE) {
            float k = Math.min(1, t / MOVE_TIME);
            float e = k * k * (3 - 2 * k);
            for (Player p : players) {
                if (!p.alive) continue;
                p.x = p.fromX + (p.toX - p.fromX) * e;
                p.y = p.fromY + (p.toY - p.fromY) * e;
            }
            if (k >= 1) { phase = Phase.REVEAL; t = 0; }
        } else if (t >= REVEAL_TIME) {
            for (Player p : losers) p.alive = false;
            if (aliveCount() == 1) {
                winner = players.stream().filter(p -> p.alive).findFirst().orElseThrow();
                phase = Phase.FINISHED;
                t = 0;
                shapes.clear();
            } else startRound();
        }
    }

    /** Hráč, který právě v tomto kole vypadává. */
    public boolean isDoomed(Player p) { return phase == Phase.REVEAL && losers.contains(p); }
}
