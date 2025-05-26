package de.oth.move;

import de.oth.board.BoardField;

public class TimeLimitExceeded extends Exception {

    private final int result = 0;

    public TimeLimitExceeded(int result) {
        super("Search time limit exceeded");
        result = result;
    }

    public TimeLimitExceeded(String message, int result) {
        super(message);
        result = result;
    }

    public int getResult() {
        return result;
    }
}
