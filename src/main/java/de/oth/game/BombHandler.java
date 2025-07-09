package de.oth.game;

import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.Player;
import de.oth.board.types.FieldType;
import de.oth.game.Timer;

import java.util.*;
import java.util.logging.Logger;

public class BombHandler {

    private final Logger logger = Logger.getLogger("Bob");
    private final Timer timer = Timer.getTimer();

    private final Board board;

    double ENEMY_WEIGHT = 10.0, OWN_LOSS_WEIGHT = -5.0;

    public BombHandler(Board board) {
        this.board = board;
    }

    public BoardField search() {
        BoardField bestBombPosition = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (int row = 0; row < board.getHeight(); row++) {
            for (int column = 0; column < board.getWidth(); column++) {
                BoardField currentField = board.get(row, column);

                if (timer.isTimeOver()) {
                    if (bestBombPosition != null) return bestBombPosition;
                }

                if (currentField == null || currentField.isFieldType(FieldType.WALL)) {
                    continue;
                }

                double score = calculateBombScore(currentField);

                if (score > bestScore) {
                    bestScore = score;
                    bestBombPosition = currentField;
                }
            }
        }

        return bestBombPosition;
    }

    private double calculateBombScore(BoardField position) {
        List<BoardField> affectedFields = new ArrayList<>();
        calculateAffectedFields(board.getBombStrength(), position, affectedFields);

        int enemiesDestroyed = 0, ownStonesDestroyed = 0;

        for (Player player : board.getPlayers().values()) {
            if (timer.isTimeOver()) {
                return (enemiesDestroyed * ENEMY_WEIGHT) + (ownStonesDestroyed * OWN_LOSS_WEIGHT);
            }

            if (player.getId() == 9) continue;

            int hits = (int) affectedFields.stream().distinct().filter(
                    field -> player.getPositions().contains(field)).count();

            if (player.getId() == board.getPlayerPlayingAsId()) {
                ownStonesDestroyed = hits;
            } else {
                enemiesDestroyed += hits;
            }
        }

        return (enemiesDestroyed * ENEMY_WEIGHT) + (ownStonesDestroyed * OWN_LOSS_WEIGHT);
    }

    public void calculateAffectedFields(int strengthRemaining, BoardField field, List<BoardField> list) {
        if (strengthRemaining <= 0) {
            if (!list.contains(field) && !field.isFieldType(FieldType.WALL)) {
                list.add(field);
            }
            return;
        }

        for (int i = 0; i < 8; i++) {
            if (timer.isTimeOver()) {
                return;
            }

            BoardField neighbour = field.getNeighbours()[i];
            if (neighbour == null) continue;

            if (!list.contains(neighbour) && !neighbour.isFieldType(FieldType.WALL)) {
                list.add(neighbour);
            }

            calculateAffectedFields(strengthRemaining - 1, neighbour, list);
        }
    }
}
