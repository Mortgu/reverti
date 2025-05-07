package de.oth.board.triggers;

import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.BoardManager;
import de.oth.board.types.CharacterType;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

public class ChoiceField extends FieldTrigger {

    @Override
    public HashMap<Integer, HashSet<BoardField>> execute(BoardManager boardManager, int executor, int target) {
        HashMap<Integer, HashSet<BoardField>> snapshot = new HashMap<>();
        Board board = boardManager.getBoard();

        // 1. Deep Copies der Positionen beider Spieler erstellen
        HashSet<BoardField> executorPositions = new HashSet<>();
        HashSet<BoardField> targetPositions = new HashSet<>();

        // Kopiere Felder des Executors
        for (BoardField field : board.getPositionsOf(executor)) {
            BoardField copiedField = new BoardField(field, new HashMap<>());
            executorPositions.add(copiedField);
            snapshot.computeIfAbsent(executor, k -> new HashSet<>()).add(copiedField);
        }

        // Kopiere Felder des Ziels
        for (BoardField field : board.getPositionsOf(target)) {
            BoardField copiedField = new BoardField(field, new HashMap<>());
            targetPositions.add(copiedField);
            snapshot.computeIfAbsent(target, k -> new HashSet<>()).add(copiedField);
        }

        // 2. Tausche die Spieler-IDs auf dem Brett
        for (BoardField field : board.getPositionsOf(executor)) {
            board.get(field.getRow(), field.getColumn()).setInteger(target);
        }
        for (BoardField field : board.getPositionsOf(target)) {
            board.get(field.getRow(), field.getColumn()).setInteger(executor);
        }

        // 3. Aktualisiere Spielerpositionen
        board.getPlayerPositions().get(board.getPlayerById(executor)).clear();
        board.getPlayerPositions().get(board.getPlayerById(executor)).addAll(targetPositions);

        board.getPlayerPositions().get(board.getPlayerById(target)).clear();
        board.getPlayerPositions().get(board.getPlayerById(target)).addAll(executorPositions);

        return snapshot;
    }
}
