package de.oth.board;

public class MoveField {

    private final BoardField boardField;
    private int payload;

    public MoveField(BoardField boardField) {
        this.boardField = boardField;
        this.payload = initPayload();
    }

    /* This sets the defaults values */
    public int initPayload() {
        return switch (boardField.getFieldType()) {
            case CHOICE -> 1;
            case BONUS -> 21;
            default -> 0;
        };
    }

    public int getPayload() {
        return payload;
    }

    public void setPayload(int payload) {
        this.payload = payload;
    }

    public BoardField getBoardField() {
        return boardField;
    }
}
