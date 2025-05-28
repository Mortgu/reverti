package de.oth.game;

import de.oth.board.BoardField;

public interface IntelligenceEngine<T> {
    BoardField run(T... args);
}