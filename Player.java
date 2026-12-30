package cz.phantom.minigames.core;

/** Účastník. Souřadnice jsou v aréně 0..1. */
public final class Player {
    public final String name;
    public final boolean bot;
    public boolean alive = true;
    public float x, y;
    float fromX, fromY, toX, toY;

    Player(String name, boolean bot) { this.name = name; this.bot = bot; }
}
