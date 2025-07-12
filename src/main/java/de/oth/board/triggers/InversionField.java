package de.oth.board.triggers;

import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.Player;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Represents an inversion field trigger on the board.
 * When activated, it rotates the positions of all players on the board.
 * Each player's positions are shifted to the next player in a circular manner.
 */
public class InversionField extends FieldTrigger {

    /**
     * Executes the inversion field trigger.
     * This method rotates the positions of all players on the board:
     * - Deep copies of all player positions are created for a snapshot.
     * - Current positions are cleared.
     * - Player positions are rotated to the next player in a circular order.
     *
     * @param board    The game board where the trigger is executed.
     * @param executor The player who activated the trigger (not used in this implementation).
     * @param payload  An additional parameter (not used in this implementation).
     * @return A snapshot of the board state before the rotation, containing deep copies
     *         of all player positions.
     */
    @Override
    public HashMap<Integer, HashSet<BoardField>> execute(Board board, Player executor, int payload) {
        HashMap<Integer, HashSet<BoardField>> snapshot = new HashMap<>();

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
            board.getPlayers().get(player).getPositions().clear();
        }

        // 3. Rotiere Spieler
        for (int currentPlayer = 1; currentPlayer <= playerCount; currentPlayer++) {
            int targetPlayer = (currentPlayer % playerCount) + 1;
            for (BoardField field : originalPositions.get(currentPlayer)) {
                // Setze den neuen Besitzer auf dem Brett
                BoardField targetField = board.get(field.getRow(), field.getColumn());
                targetField.setInteger(targetPlayer);
                // Aktualisiere Spielerpositionen
                board.getPlayers().get(targetPlayer).addPosition(targetField);
            }
        }

        return snapshot;
    }
}
