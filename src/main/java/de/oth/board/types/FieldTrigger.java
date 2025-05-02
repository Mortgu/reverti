package de.oth.board.types;

import de.oth.board.BoardManager;
import de.oth.board.snapshots.FieldTriggerSnapshot;
import java.util.HashSet;

public class FieldTrigger {

    public FieldTriggerResult execute(BoardManager boardManager, int executor) {
        System.out.println("call execute();");
        return new FieldTriggerResult(new HashSet<>(), new FieldTriggerSnapshot());
    }

    public FieldTriggerResult execute(BoardManager boardManager, int executor, int target) {
        System.out.println("call execute(); with target=" + target);
        return new FieldTriggerResult(new HashSet<>(), new FieldTriggerSnapshot());
    }
}
