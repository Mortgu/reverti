package de.oth.board.snapshots;

import de.oth.board.BoardField;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

// This class is used to make a snapshot regarding the inversion and choice fields
public class FieldTriggerSnapshot {
    private HashMap<Integer, HashSet<BoardField>> fields;

    public FieldTriggerSnapshot(HashMap<Integer, HashSet<BoardField>> fields) {
        this.fields = fields;
    }

    public FieldTriggerSnapshot() {
        this.fields = new HashMap<>();
    }

    public void setFields(HashMap<Integer, HashSet<BoardField>> fields) {
        this.fields = new HashMap<>();
        for (Map.Entry<Integer, HashSet<BoardField>> entry : fields.entrySet()) {
            this.fields.computeIfAbsent(entry.getKey(), k -> new HashSet<>());
            for (BoardField field : entry.getValue()) {
                this.fields.get(entry.getKey()).add(new BoardField(field));
            }
        }
    }

    public void addField(int player, BoardField boardField) {
        this.fields.computeIfAbsent(player, k -> new HashSet<>()).add(new BoardField(boardField));
    }

    public HashMap<Integer, HashSet<BoardField>> getFields() {
        return fields;
    }
}
