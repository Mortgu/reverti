package de.oth.exceptions;

public class TimeLimitExceeded extends Exception {

    private int result = 0;

    public TimeLimitExceeded(int result) {
        super("Search time limit exceeded");
        this.result = result;
    }

    public TimeLimitExceeded() {
        super("Search time limit exceeded");
    }

    public TimeLimitExceeded(String message, int result) {
        super(message);
        this.result = result;
    }

    public TimeLimitExceeded(String message) {
        super(message);
    }

    public int getResult() {
        return result;
    }
}
