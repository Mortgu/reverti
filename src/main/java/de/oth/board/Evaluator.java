package de.oth.board;

import de.oth.board.triggers.utils.DirectionPair;
import de.oth.board.types.FieldState;
import de.oth.board.types.FieldType;
import de.oth.game.TimeLimitExceeded;
import de.oth.move.CachedMoveHandler;
import de.oth.utils.BoardUtilities;

import java.util.*;

import static de.oth.utils.BoardUtilities.directionToDelta;
import static de.oth.utils.BoardUtilities.invertDeltaDirection;

public class Evaluator {

    private static final int STONE_VALUE = 150;
    private static final int MOBILITY_WEIGHT = 15;
    private static final int STABILITY_WEIGHT = 25;
    private static final int CORNER_VALUE = 100;
    private static final int EDGE_VALUE = 30;
    private static final int SPECIAL_STONE_BONUS = 200;
    private static final int BORDERING_SPECIAL_FIELD_PENALTY = -50;
    private static final int PROTECTED_SIDE_WEIGHT = 50;

    public static int getScore(int playerId, CachedMoveHandler moveHandler, long startTime, long timeLimit) throws TimeLimitExceeded {
        Board board = moveHandler.getBoard();
        Player player = board.getPlayer(playerId);

        if (player.getPositions().isEmpty() || player.isDisqualified())
            return -5000;

        int totalScore = 0;

        totalScore += player.getPositions().size() * STONE_VALUE;
        totalScore += calculateStability(player, moveHandler.getBoard(), startTime, timeLimit) * STABILITY_WEIGHT;
        totalScore += calculateMobility(player, moveHandler, startTime, timeLimit) * MOBILITY_WEIGHT;

        // Statische Bewertung
        for (BoardField field : player.getPositions()) {
            totalScore += field.getStaticScore();
        }

        return totalScore;
    }

    private static int calculateStability(Player player, Board board, long startTime, long timeLimit) throws TimeLimitExceeded {
        int stability = 0;

        for (BoardField position : player.getPositions()) {
            if ((System.currentTimeMillis() - startTime) > (timeLimit - 50)) {
                return stability;
            }

            stability += calculateFieldStability(player, position, board, stability, timeLimit);
        }

        return stability;
    }

    private static int calculateFieldStability(Player player, BoardField field, Board board, long startTime, long timeLimit) {
        int stability = 0, protectedSides = 0;

        for (BoardField neighbor : field.getNeighbours().values()) {
            if (neighbor == null || neighbor.isFieldType(FieldType.WALL) || neighbor.isFieldState(FieldState.FREE)) {
                protectedSides++;
            }
        }

        if (isCorner(field, board)) {
            stability += CORNER_VALUE;
        } else if (isEdge(field, board)) {
            stability += EDGE_VALUE;
        }

        stability += protectedSides * STABILITY_WEIGHT;

        int[] attackability = canBeTaken(player, field, board);
        int canBeTakenFrom = attackability[0];
        int willLose = attackability[1];

        stability -= canBeTakenFrom * 50 * willLose;

        if (canBeTakenFrom == 0)
            stability += 500;

        stability +=  calculateCapturePotential(board, field, player, startTime, timeLimit);

        return stability;
    }

    public static int calculateCapturePotential(Board board, BoardField position, Player player, long startTime, long timeLimit) {
        boolean[][] visited = new boolean[board.getHeight()][board.getWidth()];
        int count = 0;

        Queue<BoardField> queue = new LinkedList<>();
        queue.offer(position);

        while (!queue.isEmpty()) {
            BoardField currentField = queue.poll();

            if ((System.currentTimeMillis() - startTime) > timeLimit) {
                return count;
            }

            if (currentField == null) continue;

            visited[currentField.getRow()][currentField.getColumn()] = true;
            count++;

            if (currentField.isFieldType(FieldType.WALL) || currentField.isFieldType(FieldType.EMPTY)
                    || currentField.getOwnerId() == player.getId()) continue;

            for (BoardField neighbour : currentField.getNeighbours().values()) {
                if (neighbour == null) continue;
                if (!visited[neighbour.getRow()][neighbour.getColumn()])
                    queue.offer(neighbour);
            }
        }

        return count;
    }

    public static int[] canBeTaken(Player player, BoardField field, Board board) {
        int takenFrom = 0;
        int stones = 0;

        for (Map.Entry<DirectionPair, BoardField> entry : field.getNeighbours().entrySet()) {
            DirectionPair directionPair = entry.getKey();
            BoardField neighbour = entry.getValue();

            int direction = directionPair.getOutDir();

            if (board.hasTransition(field, direction)) {
                direction = directionPair.getInDir();
            }

            while (neighbour != null && neighbour.getOwnerId() == player.getId() && !neighbour.equals(field)) {
                BoardField nextNeighbour = neighbour.getNeighbour(direction);

                if (board.hasTransition(neighbour, direction)) {
                    DirectionPair dirPair = neighbour.getDirectionPair(direction, nextNeighbour);
                    neighbour = nextNeighbour;
                    if (dirPair != null)
                        direction = dirPair.getInDir();
                    stones++;
                    continue;
                }

                stones++;
                neighbour = nextNeighbour;
            }

            if (neighbour != null && neighbour.getOwnerId() != -1 && neighbour.getOwnerId() != player.getId()) {
                BoardField invertedNeighbour = field.getNeighbour(BoardUtilities.invertDirection(direction));

                if (invertedNeighbour == null || invertedNeighbour.isFieldState(FieldState.FREE))
                    takenFrom += 1;
            }
        }

        return new int[]{takenFrom, stones};
    }

    private static int calculateMobility(Player player, CachedMoveHandler moveHandler, long startTime, long timeLimit) throws TimeLimitExceeded {
        List<BoardField> validMoves = moveHandler.getMoves(player, startTime, timeLimit);
        if ((System.currentTimeMillis() - startTime) > timeLimit) {
            throw new TimeLimitExceeded("[Evaluator] Time limit exceeded");
        }
        return validMoves.size();
    }

    public static boolean isCorner(BoardField field, Board board) {
        int row = field.getRow();
        int col = field.getColumn();

        if ((row == 0 || row == board.getHeight() - 1) &&
                (col == 0 || col == board.getWidth() - 1)) {
            return true;
        }

        // UP RIGHT AND UP LEFT
        if (field.bordersWall(7) && field.bordersWall(0)
                && field.bordersWall(1) && (field.bordersWall(6) || field.bordersWall(2))) {
            return true;
        }

        // DOWN LEFT AND DOWN RIGHT
        return (field.bordersWall(2) || field.bordersWall(6)) && field.bordersWall(3)
                && field.bordersWall(4) && field.bordersWall(5);
    }

    public static boolean isEdge(BoardField field, Board board) {
        int row = field.getRow();
        int col = field.getColumn();

        if (row == 0 || row == board.getHeight() - 1 ||
                col == 0 || col == board.getWidth() - 1) {
            return true;
        }

        // UP "- - -"
        if (field.bordersWall(0) && field.bordersWall(1) && field.bordersWall(7)) {
            return true;
        }

        // DOWN "- - -"
        if (field.bordersWall(3) && field.bordersWall(4) && field.bordersWall(5)) {
            return true;
        }

        // RIGHT
        if (field.bordersWall(1) && field.bordersWall(2) && field.bordersWall(3)) {
            return true;
        }

        // LEFT
        return field.bordersWall(7) && field.bordersWall(6) && field.bordersWall(5);
    }

    /* Heuristik for choice fields. Currently just filter out own player and then sort them by position size
     *  and return player id with most stones. */
    public static int evaluateChoice(Player player, Board board) {
        var sortedPlayers = board.getPlayers().values().stream()
                .filter(k -> k.getId() != player.getId() && k.getId() != 9 && !k.isDisqualified())
                .sorted(Comparator.comparingInt(o -> -o.getPositions().size()))
                .toList();

        /* Fallback return own id to switch with. */
        if (sortedPlayers.isEmpty()) {
            return player.getId();
        }

        /* Return player id with most stones. */
        return sortedPlayers.get(0).getId();
    }


    public static void evaluateStatic(Board board) {
        for (int row = 0; row < board.getHeight(); row++) {
            for (int column = 0; column < board.getWidth(); column++) {
                BoardField currentField = board.get(row, column);

                if (currentField.isFieldType(FieldType.WALL))
                    continue;

                int fieldScore = 0, protectedSides = 0;

                for (int direction = 0; direction < 8; direction++) {
                    int[] delta = directionToDelta(direction);
                    int[] invDelta = invertDeltaDirection(delta);

                    int nextRow = row + delta[0], nextCol = column + delta[1];
                    int invNextRow = row + invDelta[0], invNextCol = column + invDelta[1];

                    BoardField neighbour = board.get(nextRow, nextCol);
                    boolean neighbourInBounds = board.inBounds(nextRow, nextCol);

                    BoardField invNeighbour = board.get(invNextRow, invNextCol);
                    boolean invNeighbourInBounds = board.inBounds(invNextRow, invNextCol);



                    if ((!neighbourInBounds || neighbour.isFieldType(FieldType.WALL)) && (invNeighbourInBounds && !invNeighbour.isFieldType(FieldType.WALL))) {
                        protectedSides++;

                        invNeighbour.addToStaticScore(-200);
                    }

                    if ((neighbourInBounds && !neighbour.isFieldType(FieldType.WALL)) && (!invNeighbourInBounds || invNeighbour.isFieldType(FieldType.WALL))) {
                        protectedSides++;

                        neighbour.addToStaticScore(-200);
                    }

                    /*if (!board.inBounds(nextRow, nextCol) || neighbour == null || neighbour.isFieldType(FieldType.WALL)) {
                        protectedSides++;
                        continue;
                    }*/

                    if (!neighbourInBounds) continue;

                    /* Add penalty for bordering special fields */
                    if (neighbour.isFieldType(FieldType.BONUS) || neighbour.isFieldType(FieldType.CHOICE) ||
                            neighbour.isFieldType(FieldType.INVERSION)) {
                        fieldScore += BORDERING_SPECIAL_FIELD_PENALTY;
                    }
                }

                fieldScore += protectedSides * PROTECTED_SIDE_WEIGHT;

                if (isCorner(board.get(row, column), board)) {
                    fieldScore += CORNER_VALUE;
                } else if (isEdge(board.get(row, column), board)) {
                    fieldScore += EDGE_VALUE;
                }

                currentField.addToStaticScore(fieldScore);
            }
        }
    }
}
