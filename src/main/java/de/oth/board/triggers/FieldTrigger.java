package de.oth.board.triggers;

import de.oth.board.BoardField;
import de.oth.board.BoardManager;

import java.util.HashMap;
import java.util.HashSet;

public class FieldTrigger {

    public HashMap<Integer, HashSet<BoardField>> execute(BoardManager boardManager, int executor) {
        return new HashMap<>();
    }

    // Used for Choice. There is maybe a better solution? target is passed on in move and is get from field.getCharacterType().getServerByte() which is set in client.
    public HashMap<Integer, HashSet<BoardField>> execute(BoardManager boardManager, int executor, int target) {
        return new HashMap<>();
    }
}
