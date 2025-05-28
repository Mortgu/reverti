package de.oth.game.engine;

import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.Player;
import de.oth.board.triggers.utils.DirectionPair;
import de.oth.board.types.FieldType;
import de.oth.game.IntelligenceEngine;
import de.oth.move.TimeLimitExceeded;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class BombEngine extends IntelligenceEngine {

    private final Logger logger = Logger.getLogger("Bob");

    private final Board board;

    public BombEngine(Board board) {
        this.board = board;
    }

    @Override
    public BoardField run(long timeLimit, double buffer) throws TimeLimitExceeded {
        long startTime = System.currentTimeMillis();

        BoardField bestPosition = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (int row = 0; row < board.getHeight(); row++) {
            for (int column = 0; column < board.getWidth(); column++) {
                if (System.currentTimeMillis() - startTime >= Math.max(0, timeLimit - buffer)) {
                    throw new TimeLimitExceeded("Time limit exceeded!");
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

            if (playerIdentifier == 9) continue;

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
            return;
        }

        for (Map.Entry<DirectionPair, BoardField> entry : field.getNeighbours().entrySet()) {
            DirectionPair directionPair = entry.getKey();
            int direction = directionPair.getOutDir();
            BoardField neighbour = field.getNeighbour(direction);

            if (board.hasTransition(field.getRow(), field.getColumn(), directionPair.getOutDir())) {
                direction = directionPair.getInDir();
            }

            if (!list.contains(neighbour) && !neighbour.isFieldType(FieldType.WALL)) {
                list.add(neighbour);
            }

            calculateSurroundingFieldCoordinates(strengthRemaining - 1, neighbour, list);
        }
    }
}
