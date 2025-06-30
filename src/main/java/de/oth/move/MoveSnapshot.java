package de.oth.move;

import de.oth.board.BoardField;
import de.oth.board.Player;
import de.oth.board.types.FieldType;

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
    private FieldType fieldType;

    private boolean isPhiMove = false;

    public MoveSnapshot(BoardField field) {
        this.field = new BoardField(field);
    }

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

    public void setAffectedPlayers(HashMap<Integer, Player> allPlayers, HashSet<Integer> affectedPlayerIds) {
        this.players = new HashMap<>();

        for (int playerId : affectedPlayerIds) {
            Player original = allPlayers.get(playerId);

            if (original != null) {
                Player playerCopy = new Player(original.getId());

                playerCopy.setOverrideStoneCount(original.getOverrideStoneCount());
                playerCopy.setBombStoneCount(original.getBombStoneCount());

                //playerCopy.getPositions().addAll(original.getPositions());

                for (BoardField position : original.getPositions()) {
                    playerCopy.addPosition(new BoardField(position));
                }

                this.players.put(playerId, playerCopy);
            }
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

    public FieldType getFieldProcessor() {
        return fieldType;
    }

    public void setFieldType(FieldType fieldType) {
        this.fieldType = fieldType;
    }

    public boolean isPhiMove() {
        return isPhiMove;
    }

    public void setPhiMove(boolean phiMove) {
        isPhiMove = phiMove;
    }
}
