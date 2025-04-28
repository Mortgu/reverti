package de.oth.manager.game;

public abstract class GameState {
    public static final int INITIALIZE = 0, PLAYING = 1, BOMB_PHASE = 2, END_PHASE = 3;

    public abstract void start();
    public abstract void stop();
}
