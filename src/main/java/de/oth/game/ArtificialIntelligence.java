package de.oth.game;

import de.oth.board.BoardField;

import java.util.logging.Logger;

public class ArtificialIntelligence {

    private final Logger logger = Logger.getLogger("Bob");

    private boolean pruningEnabled = true;
    private boolean moveSortingEnabled = true;
    private boolean killerHeuristikEnabled = true;

    private IntelligenceEngine engine;

    public ArtificialIntelligence(IntelligenceEngine engine) {
        this.engine = engine;
    }

    public BoardField iterativeDeepening(long timeLimit) {
        logger.info("Time limit for this move is " + timeLimit);
        return engine.run(timeLimit);
    }

    public BoardField minimax(int depthLimit) {
        return engine.run(depthLimit);
    }

    public BoardField bomb(long timeLimit) {
        try {
            return engine.run(timeLimit, 100);
        } catch (TimeLimitExceeded e) {
            // TODO:
            throw new RuntimeException(e);
        }
    }

    public ArtificialIntelligence setPruningEnabled(boolean value) {
        this.pruningEnabled = value;
        return this;
    }

    public ArtificialIntelligence setMoveSortingEnabled(boolean value) {
        this.moveSortingEnabled = value;
        return this;
    }

    public void switchEngine(IntelligenceEngine engine) {
        logger.info("[ArtificialIntelligence] Engine switched to " + engine.getClass().getName());
        this.engine = engine;
    }

    public boolean isPruningEnabled() {
        return pruningEnabled;
    }

    public boolean isMoveSortingEnabled() {
        return moveSortingEnabled;
    }

    public boolean isKillerHeuristikEnabled() {
        return killerHeuristikEnabled;
    }

    public void setKillerHeuristikEnabled(boolean killerHeuristikEnabled) {
        this.killerHeuristikEnabled = killerHeuristikEnabled;
    }
}
