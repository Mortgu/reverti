package de.oth.move;

import de.oth.board.BoardField;
import de.oth.board.Player;
import de.oth.board.types.FieldProcessor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

// This class stores a
public class MoveSnapshot {

    /* BoardField before changed */
    private BoardField field;

    private HashMap<Integer, Player> players;

    /* Stores all the Fields before they flipped */
    private HashSet<BoardField> enclosedPreviousOwners;

    private HashMap<Integer, HashSet<BoardField>> triggerSnapshot = new HashMap<>();
    private FieldProcessor fieldProcessor;

    public MoveSnapshot(BoardField field) {
        this.field = new BoardField(field);
    }

    public void setField(BoardField field) {
        this.field = new BoardField(field);
    }

    public BoardField getField() {
        return field;
    }

    public HashSet<BoardField> getEnclosedPreviousOwners() {
        return enclosedPreviousOwners;
    }

    public void setEnclosedPreviousOwners(HashSet<BoardField> enclosedPreviousOwners) {
        this.enclosedPreviousOwners = new HashSet<>();
        for (BoardField field : enclosedPreviousOwners) {
            this.enclosedPreviousOwners.add(new BoardField(field));
        }
    }

    public void setPlayers(HashMap<Integer, Player> players) {
        this.players = new HashMap<>();

        for (Map.Entry<Integer, Player> entry : players.entrySet()) {
            this.players.put(entry.getKey(), new Player(entry.getValue()));
        }
    }

    public HashMap<Integer, Player> getPlayers() {
        return players;
    }

    public HashMap<Integer, HashSet<BoardField>> getTriggerSnapshot() {
        return triggerSnapshot;
    }

    public void setTriggerSnapshot(HashMap<Integer, HashSet<BoardField>> triggerSnapshot) {
        this.triggerSnapshot = triggerSnapshot;
    }

    public FieldProcessor getFieldProcessor() {
        return fieldProcessor;
    }

    public void setFieldProcessor(FieldProcessor fieldProcessor) {
        this.fieldProcessor = fieldProcessor;
    }

}
