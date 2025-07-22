package de.oth.move;

import de.oth.board.BoardField;
import de.oth.board.Player;
import de.oth.board.types.FieldType;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

/**
 * Represents a snapshot of a move in the game.
 * This class stores the state of the board, players, and other relevant data
 * before and after a move is executed, allowing for undo or analysis of moves.
 */
public class MoveSnapshot {

    /** The board field before it was changed. */
    private final BoardField field;

    /** A map of player IDs to their corresponding player objects. */
    private HashMap<Integer, Player> players;

    /** Stores all the fields before they were flipped. */
    private HashSet<BoardField> enclosedPreviousOwners;

    /** A snapshot of the trigger states for each player. */
    private HashMap<Integer, HashSet<BoardField>> triggerSnapshot = new HashMap<>();

    /** The type of the field associated with this snapshot. */
    private FieldType fieldType;

    /** Indicates whether this move is a Phi move. */
    private boolean isPhiMove = false;

    /**
     * Constructs a MoveSnapshot with the specified board field.
     *
     * @param field The board field to be stored in the snapshot.
     */
    public MoveSnapshot(BoardField field) {
        this.field = new BoardField(field);
    }

    /**
     * Constructs a deep copy of the given MoveSnapshot.
     *
     * @param moveSnapshot The MoveSnapshot to copy.
     */
    public MoveSnapshot(MoveSnapshot moveSnapshot) {
        this.field = new BoardField(moveSnapshot.field);

        this.players = new HashMap<>();
        for (Map.Entry<Integer, Player> entry : moveSnapshot.players.entrySet()) {
            this.players.put(entry.getKey(), new Player(entry.getValue()));
        }

        this.enclosedPreviousOwners = new HashSet<>();
        for (BoardField boardField : moveSnapshot.enclosedPreviousOwners) {
            this.enclosedPreviousOwners.add(new BoardField(boardField));
        }

        this.triggerSnapshot = new HashMap<>();
        for (Map.Entry<Integer, HashSet<BoardField>> entry : moveSnapshot.triggerSnapshot.entrySet()) {
            for (BoardField boardField : entry.getValue()) {
                this.triggerSnapshot.computeIfAbsent(entry.getKey(), k -> new HashSet<>()).add(new BoardField(boardField));
            }
        }

        this.fieldType = moveSnapshot.fieldType;
        this.isPhiMove = moveSnapshot.isPhiMove;
    }

    /**
     * Gets the set of fields before they were flipped.
     *
     * @return The set of enclosed previous owners.
     */
    public HashSet<BoardField> getEnclosedPreviousOwners() {
        return enclosedPreviousOwners;
    }

    /**
     * Sets the set of fields before they were flipped.
     *
     * @param enclosedPreviousOwners The set of fields to set.
     */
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

    public BoardField getField() {
        return field;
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

    public boolean isPhiMove() {
        return isPhiMove;
    }

    public void setPhiMove(boolean phiMove) {
        isPhiMove = phiMove;
    }
}
