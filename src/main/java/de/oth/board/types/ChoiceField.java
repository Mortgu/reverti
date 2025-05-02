package de.oth.board.types;

import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.BoardManager;
import de.oth.board.snapshots.FieldTriggerSnapshot;

import java.util.HashSet;

public class ChoiceField extends FieldTrigger {

    @Override
    public FieldTriggerResult execute(BoardManager boardManager, int executor) {
        // TODO: Probably not needed!
        HashSet<BoardField> result = new HashSet<>();
        // Needed
        FieldTriggerSnapshot snapshot = new FieldTriggerSnapshot();

        Board board = boardManager.getBoard();
        int playerCount = board.getPlayerCount();

        // Zielspieler bestimmen und ServerByte zurücksetzen (falls nötig)
        int targetPlayer = (executor % playerCount) + 1; // Dynamischer Zielspieler
        snapshot.getFields().computeIfAbsent(targetPlayer, k -> new HashSet<>()); // Neue Liste im Snapshot für den Ziel Spieler hinzufügen

        // Tausch der Positionen zwischen executor und target spieler
        HashSet<BoardField> executorPositions = new HashSet<>(board.getPlayerPositions().get(executor));
        HashSet<BoardField> targetPositions = new HashSet<>(board.getPlayerPositions().get(targetPlayer));

        // Felder zurücksetzen und Besitzer aktualisieren
        for (BoardField field : executorPositions) {
            field.setInteger(targetPlayer);
            snapshot.getFields().computeIfAbsent(executor, k -> new HashSet<>()).add(field); // Originalbesitzer speichern
        }

        for (BoardField field : targetPositions) {
            field.setInteger(targetPlayer);
            snapshot.getFields().get(targetPlayer).add(field);
        }

        // PlayerPositions aktualisieren
        board.getPlayerPositions().get(executor).clear();
        board.getPlayerPositions().get(executor).addAll(targetPositions);

        board.getPlayerPositions().get(targetPlayer).clear();
        board.getPlayerPositions().get(targetPlayer).addAll(executorPositions);

        return new FieldTriggerResult(result, snapshot);
    }
}
