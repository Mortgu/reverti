package de.oth.game.engine;

import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.Player;
import de.oth.board.triggers.utils.DirectionPair;
import de.oth.board.types.FieldState;
import de.oth.board.types.FieldType;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class BombEngine {

    private final Logger logger = Logger.getLogger("Bob");

    private final Board board;

    public BombEngine(Board board) {
        this.board = board;
    }

    private boolean checkTime(long startTime, long timeLimit, double buffer) {
        return System.currentTimeMillis() - startTime >= Math.max(0, timeLimit - buffer);
    }

    public BoardField search(long startTime, long timeLimit, double buffer) {
        BoardField bestPosition = null;

        double bestScore = Double.NEGATIVE_INFINITY;

        for (int row = 0; row < board.getHeight(); row++) {
            for (int column = 0; column < board.getWidth(); column++) {
                if (bestPosition != null && checkTime(startTime, timeLimit, buffer)) {
                    logger.warning("Time limit exceeded during bomb search.");
                    return bestPosition;
                }

                BoardField currentField = board.get(row, column);

                if (currentField == null || currentField.isFieldType(FieldType.WALL))
                    continue;

                double score = calculateBombScore(currentField);

                if (score > bestScore) {
                    bestScore = score;
                    bestPosition = currentField;
                }
            }
        }

        return bestPosition;
    }

    private double calculateBombScore(BoardField groundZero) {
        List<BoardField> affectedFields = new ArrayList<>();
        calculateSurroundingFieldCoordinates(board.getBombStrength(), groundZero, affectedFields);

        int enemiesDestroyed = 0, ownStonesDestroyed = 0;

        for (Map.Entry<Integer, Player> playerEntry : board.getPlayers().entrySet()) {
            int playerIdentifier = playerEntry.getKey();
            Player player = playerEntry.getValue();

            if (playerIdentifier == 9)
                continue;

            int hits = (int) affectedFields.stream().distinct().filter(
                    field -> player.getPositions().contains(field)).count();

            if (playerIdentifier == board.getPlayerPlayingAsId()) {
                ownStonesDestroyed = hits;
            } else {
                enemiesDestroyed += hits;
            }
        }

        double enemyWeight = 10.0, ownLossWeight = -5.0;

        return (enemiesDestroyed * enemyWeight) + (ownStonesDestroyed * ownLossWeight);
    }

    public void calculateSurroundingFieldCoordinates(int strengthRemaining, BoardField field, List<BoardField> list) {
        if (strengthRemaining <= 0) {
            if (!list.contains(field) && !field.isFieldType(FieldType.WALL)) {
                list.add(field);
            }
            return;
        }

        for (Map.Entry<DirectionPair, BoardField> entry : field.getNeighbours().entrySet()) {
            DirectionPair directionPair = entry.getKey();
            int direction = directionPair.getOutDir();
            BoardField neighbour = field.getNeighbour(direction);

            if (!list.contains(neighbour) && !neighbour.isFieldType(FieldType.WALL)) {
                list.add(neighbour);
            }

            calculateSurroundingFieldCoordinates(strengthRemaining - 1, neighbour, list);
        }
    }
}
