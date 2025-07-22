package de.oth.game;

import de.oth.board.BoardField;
import de.oth.exceptions.TimeLimitExceededException;
import de.oth.exceptions.EmptyMovesException;
import de.oth.move.CachedMoveHandler;

import java.util.List;
import java.util.logging.Logger;

/**
 * Implements the Iterative Deepening algorithm for decision-making in a game.
 * This algorithm incrementally increases the search depth until a time limit
 * is reached or the maximum depth is achieved.
 */
public class IterativeDeepening {

    // Logger for logging messages.
    private final Logger logger = Logger.getLogger("Bob");

    // Timer to manage time constraints.
    private final Timer timer = Timer.getTimer();

    // Configuration settings for the algorithm.
    private final AlgorithmSettings settings;

    // Handler for managing cached moves.
    private final CachedMoveHandler moveHandler;

    // Maximum depth for the iterative deepening search.
    private final int MAX_DEPTH = 10000;

    /**
     * Constructs an IterativeDeepening object.
     *
     * @param moveHandler The move handler to manage game moves.
     * @param settings    The algorithm settings for configuration.
     */
    public IterativeDeepening(CachedMoveHandler moveHandler, AlgorithmSettings settings) {
        this.moveHandler = moveHandler;
        this.settings = settings;
    }

    /**
     * Executes the iterative deepening search to determine the best move.
     *
     * @return The best move found within the time constraints.
     * @throws Error If no valid moves are found.
     */
    public BoardField get() {
        // Stores the last output to reduce redundant logging.
        String output = null;

        BestReplySearch brs = new BestReplySearch(new CachedMoveHandler(moveHandler), settings);

        // Retrieve valid moves for the current player.
        List<BoardField> validMoves = moveHandler.getMoves(moveHandler.getBoard().getPlayerPlayingAs());

        // Return the first valid move if time is over and moves are available.
        if (timer.isTimeOver(20) && !validMoves.isEmpty()) {
            return validMoves.get(0);
        }

        BoardField bestMove = null;

        // Throw an error if no valid moves are found. Otherwise the default move will be set to the first in the list.
        if (!validMoves.isEmpty()) {
            bestMove = validMoves.get(0);
        } else {
            throw new Error("[IterativeDeepening] No valid moves found.");
        }

        double totalBranchingFactor = 0;
        int completedDepths = 0;

        for (int depth = 1; depth <= MAX_DEPTH; depth++) {
            try {
                long timeLeft = timer.getTimeLeft();

                double estimatedTime = 200;

                // Calculate estimated time based on previous statistics
                if (completedDepths > 0) {
                    double avgBranchingFactor = totalBranchingFactor / completedDepths;
                    long lastDuration = brs.getStatistics().getEndTime() - brs.getStatistics().getStartTime();
                    double logN = (depth / 2.0) * Math.log10(brs.getStatistics().getBranchingFactor());
                    long timePerState = lastDuration / Math.max(1, brs.getStatistics().getTotalNodes());
                    estimatedTime = Math.max(logN * timePerState, 100);

                    output = String.format(
                            "currentDepth=%d || lastDuration=%dms || avgBranching=%.2f || estimatedTime=%.2fms || timeLeft=%.2fms || buffer=%dms ",
                            depth - 1, lastDuration, avgBranchingFactor, estimatedTime, (double) timeLeft,
                            (long) timer.getBuffer());
                }

                // Calculate a buffer to ensure time constraints are respected.
                double buffer = (timer.getTimeLimit() * 0.15) < 150 ? 150 : (timer.getTimeLimit() * 0.15);
                timer.calculateBuffer();

                // Stop the search if the estimated time exceeds the remaining time.
                if (estimatedTime >= (timeLeft - buffer) && completedDepths > 0) {
                    logger.info("Stopping at depth " + (depth - 1) + " due to time constraints. Time left " + timeLeft
                            + ", estimated time " + (estimatedTime + buffer));
                    logger.info(!output.isEmpty() ? output : "output is empty, this is odd...");
                    break;
                }

                bestMove = brs.search(depth);

                totalBranchingFactor += brs.getStatistics().getBranchingFactor();
                completedDepths++;

            } catch (TimeLimitExceededException e) {
                logger.info("Time limit exceeded during minimax build. Returning best move so far. (depth=" + depth + ")");
                logger.info("error message: " + e.getMessage());
                return bestMove;
            } catch (EmptyMovesException e) {
                logger.info("Valid moves seem to be empty, how did that happen? ");
            }
        }

        return bestMove;
    }
}
