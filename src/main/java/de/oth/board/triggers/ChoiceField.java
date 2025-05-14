package de.oth.board.triggers;

import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.BoardManager;
import de.oth.board.Player;
import java.util.HashMap;
import java.util.HashSet;

public class ChoiceField extends FieldTrigger {

    @Override
    public HashMap<Integer, HashSet<BoardField>> execute(BoardManager boardManager, Player executor, int payload) {
        // System.out.println("Choice: " + payload + "; executor=" + executor.getId());

        if (executor.getId() == payload) {
            return new HashMap<>();
        }

        HashMap<Integer, HashSet<BoardField>> snapshot = new HashMap<>();
        Board board = boardManager.getBoard();

        Player target = board.getPlayer(payload);

        // 1. Deep Copies der Positionen beider Spieler erstellen
        HashSet<BoardField> executorPositions = new HashSet<>();
        HashSet<BoardField> targetPositions = new HashSet<>();

        // Kopiere Felder des Executors
        for (BoardField field : executor.getPositions()) {
            BoardField copiedField = new BoardField(field, new HashMap<>());
            executorPositions.add(copiedField);
            snapshot.computeIfAbsent(executor.getId(), k -> new HashSet<>()).add(copiedField);
        }

        // Kopiere Felder des Ziels
        for (BoardField field : target.getPositions()) {
            BoardField copiedField = new BoardField(field, new HashMap<>());
            targetPositions.add(copiedField);
            snapshot.computeIfAbsent(target.getId(), k -> new HashSet<>()).add(copiedField);
        }

        // 2. Tausche die Spieler-IDs auf dem Brett
        for (BoardField field : executor.getPositions()) {
            board.get(field.getRow(), field.getColumn()).setInteger(target.getId());
        }
        for (BoardField field : target.getPositions()) {
            board.get(field.getRow(), field.getColumn()).setInteger(executor.getId());
        }

        // 3. Aktualisiere Spielerpositionen
        executor.getPositions().clear();
        executor.getPositions().addAll(targetPositions);

        target.getPositions().clear();
        target.getPositions().addAll(executorPositions);

        return snapshot;
    }
}
