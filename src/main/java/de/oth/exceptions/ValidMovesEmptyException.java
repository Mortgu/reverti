package de.oth.exceptions;

public class ValidMovesEmptyException extends Exception {

    public ValidMovesEmptyException() {
        super("Houston there seems to be a BIIIIG problem here. Valid Moves seem to be empty");
    }

    public ValidMovesEmptyException(String message) {
        super(message);
    }

    public ValidMovesEmptyException(String message, int value) {
        super(message);
    }
}
