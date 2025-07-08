package de.oth.board;

import de.oth.board.types.FieldState;
import de.oth.board.types.FieldType;
import de.oth.exceptions.TimeLimitExceeded;
import de.oth.move.CachedMoveHandler;
import de.oth.utils.BoardUtilities;

import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.logging.Logger;
import de.oth.game.Timer;

import static de.oth.utils.BoardUtilities.directionToDelta;
import static de.oth.utils.BoardUtilities.invertDeltaDirection;

/**
 * The Evaluator class provides methods to evaluate the current state of the
 * game board.
 * It calculates scores based on various heuristics such as stability, mobility,
 * and static field values.
 */
public class Evaluator {

    private static final Logger logger = Logger.getLogger("Bob");
    private static Timer timer = Timer.getTimer();

    // Constants for scoring based on game phase
    private static final int EARL_STONE_VALUE = 75,
            MID_STONE_VALUE = 100, LATE_STONE_VALUE = 175;

    private static final int EARLY_MOBILITY_WEIGHT = 100,
            MID_MOBILITY_WEIGHT = 65, LATE_MOBILITY_WEIGHT = 20;

    private static final int EARLY_STABILITY_WEIGHT = 25,
            MID_STABILITY_WEIGHT = 100, LATE_STABILITY_WEIGHT = 75;

    private static final int EARLY_CORNER_VALUE = 100,
            MID_CORNER_VALUE = 100, LATE_CORNER_VALUE = 125;

    private static final int EDGE_VALUE = 30;
    private static final int SPECIAL_STONE_BONUS = 200;
    private static final int BORDERING_SPECIAL_FIELD_PENALTY = -50;
    private static final int PROTECTED_SIDE_WEIGHT = 50;

    public static final int BONUS_FIELD_BONUS = 50;
    public static final int INVERSION_FIELD_BONUS = 200, INVERSION_FIELD_PENALTY = -200;
    public static final int CHOICE_FIELD_BONUS = 250;

    private static final int LOOSE_PENALTY = -5000;

    /**
     * Evaluates the board for a given player and returns a score based on various
     * heuristics.
     *
     * @param playerId    The ID of the player to evaluate.
     * @param moveHandler The CachedMoveHandler containing the current board state.
     * @param startTime   The start time of the evaluation.
     * @param timeLimit   The maximum allowed time for evaluation.
     * @return The calculated score for the player.
     * @throws TimeLimitExceeded If the evaluation exceeds the time limit.
     */
    public static int evaluateBoard(int playerId, CachedMoveHandler moveHandler)
            throws TimeLimitExceeded {
        Board board = moveHandler.getBoard();
        Player player = board.getPlayer(playerId);

        double gamePhase = getGamePhase(board);

        // Return a penalty score if the player has no positions or is disqualified
        if (player.getPositions().isEmpty() || player.isDisqualified())
            return LOOSE_PENALTY;

        int totalScore = 0;

        // Add scores based on the number of stones, stability, and mobility
        totalScore += player.getPositions().size() * getStoneWeight(gamePhase);
        totalScore += calculateStability(player, moveHandler.getBoard(), gamePhase);
        totalScore += calculateMobility(player, moveHandler) * getMobilityWeight(gamePhase);

        // Add static scores for each field owned by the player
        for (BoardField field : player.getPositions()) {
            totalScore += field.getStaticScore();
        }

        return totalScore;
    }

    /**
     * Determines the weight of stones based on the game phase.
     *
     * @param gamePhase The current phase of the game (early, mid, late).
     * @return The weight of stones for the given game phase.
     */
    private static int getStoneWeight(double gamePhase) {
        return gamePhase < 0.3 ? EARL_STONE_VALUE : gamePhase < 0.7 ? MID_STONE_VALUE : LATE_STONE_VALUE;
    }

    /**
     * Determines the weight of mobility based on the game phase.
     *
     * @param gamePhase The current phase of the game (early, mid, late).
     * @return The weight of mobility for the given game phase.
     */
    private static int getMobilityWeight(double gamePhase) {
        return gamePhase < 0.3 ? EARLY_MOBILITY_WEIGHT : gamePhase < 0.7 ? MID_MOBILITY_WEIGHT : LATE_MOBILITY_WEIGHT;
    }

    /**
     * Determines the weight of stability based on the game phase.
     *
     * @param gamePhase The current phase of the game (early, mid, late).
     * @return The weight of stability for the given game phase.
     */
    private static int getStabilityWeight(double gamePhase) {
        return gamePhase < 0.3 ? EARLY_STABILITY_WEIGHT
                : gamePhase < 0.7 ? MID_STABILITY_WEIGHT : LATE_STABILITY_WEIGHT;
    }

    /**
     * Determines the weight of corner fields based on the game phase.
     *
     * @param gamePhase The current phase of the game (early, mid, late).
     * @return The weight of corner fields for the given game phase.
     */
    private static int getCornerWeight(double gamePhase) {
        return gamePhase < 0.3 ? EARLY_CORNER_VALUE : gamePhase < 0.7 ? MID_CORNER_VALUE : LATE_CORNER_VALUE;
    }

    /**
     * Calculates the stability score for a player based on their positions on the
     * board.
     *
     * @param player    The player whose stability is being calculated.
     * @param board     The current game board.
     * @param gamePhase The current phase of the game.
     * @param startTime The start time of the evaluation.
     * @param timeLimit The maximum allowed time for evaluation.
     * @return The calculated stability score.
     * @throws TimeLimitExceeded If the evaluation exceeds the time limit.
     */
    private static int calculateStability(Player player, Board board, double gamePhase)
            throws TimeLimitExceeded {
        int stability = 0;

        for (BoardField position : player.getPositions()) {
            if (timer.isTimeOver(50)) {
                return stability;
            }

            stability += calculateFieldStability(player, position, board, gamePhase);
        }

        return stability;
    }

    /**
     * Calculates the stability score for a specific field owned by the player.
     *
     * @param player    The player owning the field.
     * @param field     The field to evaluate.
     * @param board     The current game board.
     * @param gamePhase The current phase of the game.
     * @param startTime The start time of the evaluation.
     * @param timeLimit The maximum allowed time for evaluation.
     * @return The calculated stability score for the field.
     */
    private static int calculateFieldStability(Player player, BoardField field, Board board, double gamePhase) {
        int stability = 0, protectedSides = 0;

        for (BoardField neighbor : field.getNeighbours()) {
            if (neighbor == null || neighbor.isFieldType(FieldType.WALL) || neighbor.isFieldState(FieldState.FREE)) {
                protectedSides++;
            }
        }

        stability += protectedSides * getStabilityWeight(gamePhase);

        int[] attackability = canBeTaken(player, field, board);
        int canBeTakenFrom = attackability[0];
        int willLose = attackability[1];

        stability -= canBeTakenFrom * 50 * willLose;

        if (canBeTakenFrom == 0)
            stability += 500;

        stability += calculateCapturePotential(board, field, player);

        return stability;
    }

    /**
     * Calculates the potential for capturing fields starting from a given position.
     *
     * @param board     The current game board.
     * @param position  The starting position for the capture calculation.
     * @param player    The player attempting the capture.
     * @param startTime The start time of the evaluation.
     * @param timeLimit The maximum allowed time for evaluation.
     * @return The number of fields that can potentially be captured.
     */
    public static int calculateCapturePotential(Board board, BoardField position, Player player) {
        boolean[][] visited = new boolean[board.getHeight()][board.getWidth()];
        int count = 0;

        Queue<BoardField> queue = new LinkedList<>();
        queue.offer(position);
        visited[position.getRow()][position.getColumn()] = true;

        while (!queue.isEmpty()) {
            BoardField currentField = queue.poll();

            if (timer.isTimeOver(50)) {
                return count;
            }

            if (currentField == null)
                continue;

            // Count fields that can potentially be captured (not walls, not own fields, not
            // starting position)
            if (!currentField.equals(position) &&
                    !currentField.isFieldType(FieldType.WALL) &&
                    !currentField.isFieldType(FieldType.EMPTY) && // Add this line
                    currentField.getOwnerId() != player.getId()) {
                count++;
            }

            // Stop exploring if we hit a wall or empty field
            if (currentField.isFieldType(FieldType.WALL) || currentField.isFieldType(FieldType.EMPTY)) {
                continue;
            }

            // Add unvisited neighbors to queue
            for (BoardField neighbour : currentField.getNeighbours()) {
                if (neighbour == null)
                    continue;

                if (!visited[neighbour.getRow()][neighbour.getColumn()]) {
                    visited[neighbour.getRow()][neighbour.getColumn()] = true;
                    queue.offer(neighbour);
                }
            }
        }

        return count;
    }

    /**
     * Determines if a field can be taken by an opponent.
     *
     * @param player The player owning the field.
     * @param field  The field to evaluate.
     * @param board  The current game board.
     * @return An array containing the number of directions the field can be taken
     *         from and the number of stones lost.
     */
    public static int[] canBeTaken(Player player, BoardField field, Board board) {
        int takenFrom = 0; // Number of directions the field can be captured from
        int totalLostStones = 0; // Total number of stones that can be lost

        for (int i = 0; i < 8; i++) { // Iterate over all 8 directions
            if (timer.isTimeOver(50)) {
                return new int[] { takenFrom, totalLostStones };
            }
            BoardField neighbour = field.getNeighbour(i);
            if (neighbour == null || neighbour.isFieldType(FieldType.WALL)) {
                continue; // Skip if there's no neighbor or it's a wall
            }

            int stonesInChain = 1; // Start with 1 to count the current field
            boolean hasEnemyOnOneSide = false;
            boolean hasEmptyOnOtherSide = false;

            // Follow the chain in the current direction
            BoardField current = neighbour;
            int direction = field.getInput()[i];
            while (current != null && current.getOwnerId() == player.getId() && !current.isFieldType(FieldType.WALL)) {
                if (timer.isTimeOver(50)) {
                    return new int[] { takenFrom, totalLostStones };
                }
                stonesInChain++;
                BoardField nextNeighbour = current.getNeighbour(direction);
                if (nextNeighbour != null) {
                    direction = current.getInput()[direction];
                }
                current = nextNeighbour;
            }

            // Check if the chain ends with an enemy field
            if (current != null && current.getOwnerId() != -1 && current.getOwnerId() != player.getId()) {
                hasEnemyOnOneSide = true;
            }

            // Check the opposite direction for an empty field
            BoardField oppositeNeighbour = field.getNeighbour(BoardUtilities.invertDirection(i));
            current = oppositeNeighbour;
            direction = field.getInput()[BoardUtilities.invertDirection(i)];
            while (current != null && current.getOwnerId() == player.getId() && !current.isFieldType(FieldType.WALL)) {
                if (timer.isTimeOver(50)) {
                    return new int[] { takenFrom, totalLostStones };
                }
                stonesInChain++;
                BoardField nextNeighbour = current.getNeighbour(direction);
                if (nextNeighbour != null) {
                    direction = current.getInput()[direction];
                }
                current = nextNeighbour;
            }

            // Check if the chain ends with an empty field
            if (current != null && current.isFieldState(FieldState.FREE)) {
                hasEmptyOnOtherSide = true;
            }

            // If both conditions are met, update counters
            if (hasEnemyOnOneSide && hasEmptyOnOtherSide) {
                takenFrom++;
                totalLostStones += stonesInChain; // Add the stones in this chain to the total
            }
        }

        return new int[] { takenFrom, totalLostStones };
    }

    /**
     * Calculates the mobility score for a player based on valid moves.
     *
     * @param player      The player whose mobility is being calculated.
     * @param moveHandler The CachedMoveHandler containing the current board state.
     * @param startTime   The start time of the evaluation.
     * @param timeLimit   The maximum allowed time for evaluation.
     * @return The number of valid moves for the player.
     * @throws TimeLimitExceeded If the evaluation exceeds the time limit.
     */
    private static int calculateMobility(Player player, CachedMoveHandler moveHandler)
            throws TimeLimitExceeded {
        List<BoardField> validMoves = moveHandler.getMoves(player);
        timer.checkTimeEx("Evaluator.calculateMobility(): TimeLimitExceeded after getting valid moves");
        return validMoves.size();
    }

    /**
     * Determines if a field is a corner field.
     *
     * @param field The field to evaluate.
     * @param board The current game board.
     * @return True if the field is a corner, false otherwise.
     */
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

    /**
     * Determines if a field is an edge field.
     *
     * @param field The field to evaluate.
     * @param board The current game board.
     * @return True if the field is an edge, false otherwise.
     */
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

    /**
     * Evaluates choice fields and determines the best player to switch with.
     *
     * @param player The player evaluating the choice field.
     * @param board  The current game board.
     * @return The ID of the player with the most stones, or the current player's ID
     *         as a fallback.
     */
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

    /**
     * Calculates the current phase of the game based on the number of occupied
     * fields.
     *
     * @param board The current game board.
     * @return The game phase as a double value (early, mid, late).
     */
    public static double getGamePhase(Board board) {
        int totalFields = board.getHeight() * board.getWidth();

        /*
         * for (int row = 0; row < board.getHeight(); row++) {
         * for (int column = 0; column < board.getWidth(); column++) {
         * BoardField currentField = board.get(row, column);
         * 
         * if (currentField != null && currentField.isReachable())
         * totalFields++;
         * }
         * }
         */

        int occupiedFields = board.getPlayers().values().stream()
                .mapToInt(p -> p.getPositions().size()).sum();
        return (double) occupiedFields / totalFields;
    }

    /**
     * Evaluates static scores for all fields on the board.
     *
     * @param board The current game board.
     */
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

                    if ((!neighbourInBounds || neighbour.isFieldType(FieldType.WALL)) &&
                            (invNeighbourInBounds && !invNeighbour.isFieldType(FieldType.WALL))) {
                        protectedSides++;

                        invNeighbour.addToStaticScore(-200);
                    }

                    if ((neighbourInBounds && !neighbour.isFieldType(FieldType.WALL)) &&
                            (!invNeighbourInBounds || invNeighbour.isFieldType(FieldType.WALL))) {
                        protectedSides++;

                        neighbour.addToStaticScore(-200);
                    }

                    if (!neighbourInBounds)
                        continue;

                    /* Add penalty for bordering special fields */
                    if (neighbour.isFieldType(FieldType.BONUS) || neighbour.isFieldType(FieldType.CHOICE) ||
                            neighbour.isFieldType(FieldType.INVERSION)) {
                        fieldScore += BORDERING_SPECIAL_FIELD_PENALTY;
                    }
                }

                fieldScore += protectedSides * PROTECTED_SIDE_WEIGHT;

                if (isCorner(board.get(row, column), board)) {
                    fieldScore += getCornerWeight(getGamePhase(board));
                } else if (isEdge(board.get(row, column), board)) {
                    fieldScore += EDGE_VALUE;
                }

                currentField.addToStaticScore(fieldScore);
            }
        }
    }
}
