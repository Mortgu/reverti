package de.oth.board.triggers;

import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.BoardManager;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class InversionField extends FieldTrigger {

    @Override
    public HashMap<Integer, HashSet<BoardField>> execute(BoardManager boardManager, int executor) {
        boardManager.getBoard().print();
        HashMap<Integer, HashSet<BoardField>> snapshot = new HashMap<>();
        Board board = boardManager.getBoard();
        int playerCount = board.getPlayerCount();

        // 1. Erstelle Deep Copies aller Spielerpositionen
        Map<Integer, Set<BoardField>> originalPositions = new HashMap<>();
        for (int player = 1; player <= playerCount; player++) {
            Set<BoardField> fieldsCopy = new HashSet<>();
            for (BoardField field : board.getPositionsOf(player)) {
                // Deep Copy mit originalToCopyMap für bidirektionale Verknüpfungen
                BoardField copiedField = new BoardField(field, new HashMap<>());
                fieldsCopy.add(copiedField);
                snapshot.computeIfAbsent(player, k -> new HashSet<>()).add(copiedField);
            }
            originalPositions.put(player, fieldsCopy);
        }

        // 2. Leere aktuelle Positionen
        for (int player = 1; player <= playerCount; player++) {
            board.getPlayerPositions().get(player).clear();
        }

        // 3. Rotiere Spieler
        for (int currentPlayer = 1; currentPlayer <= playerCount; currentPlayer++) {
            int targetPlayer = (currentPlayer % playerCount) + 1;
            for (BoardField field : originalPositions.get(currentPlayer)) {
                // Setze den neuen Besitzer auf dem Brett
                BoardField targetField = board.get(field.getRow(), field.getColumn());
                targetField.setInteger(targetPlayer);
                // Aktualisiere Spielerpositionen
                board.getPlayerPositions().get(targetPlayer).add(targetField);
            }
        }
        boardManager.getBoard().print();

        return snapshot;
    }
}
