package de.oth.board;

public enum FieldType {
    EMPTY('0'), WALL('-'), DEFAULT('_');

    final char character;
    FieldType(char character) {
        this.character = character;
    }

    public static FieldType getFieldType(char character) {
        return switch (character) {
            case '-' -> FieldType.WALL;
            case '0' -> FieldType.EMPTY;
            default -> FieldType.DEFAULT;
        };
    }
}
