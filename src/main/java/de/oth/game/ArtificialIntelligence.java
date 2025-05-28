package de.oth.game;

import de.oth.board.BoardField;

public class ArtificialIntelligence<T> {

    private final IntelligenceEngine<T> engine;

    private BoardField result;

    public ArtificialIntelligence(IntelligenceEngine<T> engine) {
        this.engine = engine;
    }

    public void run(T option) {
        result = engine.run(option);
    }

    public BoardField getResult() {
        return result;
    }

    public IntelligenceEngine<?> getEngine() {
        return engine;
    }
}
