package de.oth.game.engine;

import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.Player;
import de.oth.board.triggers.utils.DirectionPair;
import de.oth.board.types.FieldState;
import de.oth.board.types.FieldType;
import de.oth.move.MoveHandler;
import de.oth.networking.Move;

import java.util.*;
import java.util.logging.Logger;

public class BombEngine {

    private final Logger logger = Logger.getLogger("Bob");

    private final Board board;

    double ENEMY_WEIGHT = 10.0, OWN_LOSS_WEIGHT = -5.0;

    public BombEngine(Board board) {
        this.board = board;
    }

    public BoardField search(long startTime, long timeLimit, double buffer) {
        BoardField bestBombPosition = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (int row = 0; row < board.getHeight(); row++) {
            for (int column = 0; column < board.getWidth(); column++) {
                BoardField currentField = board.get(row, column);

                if ((System.currentTimeMillis() - startTime) > (timeLimit - buffer)) {
                    if (bestBombPosition != null) return bestBombPosition;
                }

                if (currentField == null || currentField.isFieldType(FieldType.WALL)) {
                    continue;
                }

                double score = calculateBombScore(currentField, startTime, timeLimit, buffer);

                if (score > bestScore) {
                    bestScore = score;
                    bestBombPosition = currentField;
                }
            }
        }

        return bestBombPosition;
    }

    private double calculateBombScore(BoardField position, long startTime, long timeLimit, double buffer) {
        List<BoardField> affectedFields = new ArrayList<>();
        calculateAffectedFields(board.getBombStrength(), position, affectedFields, startTime, timeLimit, buffer);

        int enemiesDestroyed = 0, ownStonesDestroyed = 0;

        for (Player player : board.getPlayers().values()) {
            if ((System.currentTimeMillis() - startTime) > (timeLimit - buffer)) {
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

    public void calculateAffectedFields(int strengthRemaining, BoardField field, List<BoardField> list, long startTime, long timeLimit, double buffer) {
        if (strengthRemaining <= 0) {
            if (!list.contains(field) && !field.isFieldType(FieldType.WALL)) {
                list.add(field);
            }
            return;
        }

        for (Map.Entry<DirectionPair, BoardField> entry : field.getNeighbours().entrySet()) {
            if ((System.currentTimeMillis() - startTime) > (timeLimit - buffer)) {
                return;
            }

            DirectionPair directionPair = entry.getKey();
            int direction = directionPair.getOutDir();
            BoardField neighbour = field.getNeighbour(direction);

            if (!list.contains(neighbour) && !neighbour.isFieldType(FieldType.WALL)) {
                list.add(neighbour);
            }

            calculateAffectedFields(strengthRemaining - 1, neighbour, list, startTime, timeLimit, buffer);
        }
    }
}
