package de.oth.board.types;

import de.oth.board.BoardManager;
import de.oth.board.snapshots.FieldTriggerSnapshot;
import java.util.HashSet;

public class FieldTrigger {

    public FieldTriggerResult execute(BoardManager boardManager, int executor) {
        return new FieldTriggerResult(new HashSet<>(), new FieldTriggerSnapshot());
    }
}
