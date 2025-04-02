package de.oth.board;

public enum Field {

    EMPTY('0'), WALL('-'), BONUS('b'), CHOICE('c'), INVERSION('i'), EXPANSION('x');

    public final char id;

    Field(char id) {
        this.id = id;
    }

    public static Field getType(char id) {
        for (Field type : values()) {
            if (type.id == id) return type;
        }
        return null;
    }
}
