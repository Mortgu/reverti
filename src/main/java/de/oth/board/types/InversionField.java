package de.oth.board.types;

import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.BoardManager;
import de.oth.board.snapshots.FieldTriggerSnapshot;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

public class InversionField extends FieldTrigger {

    // Returns all the flipped stones!
    @Override
    public FieldTriggerResult execute(BoardManager boardManager, int executor) {
        // This contains all the stones that were changed!
        HashSet<BoardField> result = new HashSet<>();

        FieldTriggerSnapshot snapshot = new FieldTriggerSnapshot();

        Board board = boardManager.getBoard();

        int playerCount = board.getPlayerCount();

        // Inversion logic
        HashMap<BoardField, Integer> fieldsToNewPlayer = new HashMap<>();

        for (int currentPlayer = 1; currentPlayer <= playerCount; currentPlayer++) {
            int targetPlayer = (currentPlayer % playerCount) + 1;

            for (BoardField boardField : board.getPositionsOf(currentPlayer)) {
                // 1. Save a deep copy of the feld in the snapshot!
                snapshot.getFields().computeIfAbsent(currentPlayer, k -> new HashSet<>()).add(new BoardField(boardField));

                // 2. Store
                fieldsToNewPlayer.put(boardField, targetPlayer);
            }

            board.getPlayerPositions().get(currentPlayer).clear();
        }

        for (Map.Entry<BoardField, Integer> entry : fieldsToNewPlayer.entrySet()) {
            BoardField field = entry.getKey();
            int newPlayerId = entry.getValue();

            board.get(field.getRow(), field.getColumn()).setInteger(newPlayerId);
            board.getPlayerPositions().get(newPlayerId).add(field);
        }

        return new FieldTriggerResult(result, snapshot);
    }
}
