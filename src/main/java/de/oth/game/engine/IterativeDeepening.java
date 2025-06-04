package de.oth.game.engine;

import de.oth.board.BoardField;
import de.oth.board.ImprovedBoardEvaluator;
import de.oth.game.AlgorithmSettings;
import de.oth.game.TimeLimitExceeded;
import de.oth.move.CachedMoveHandler;
import de.oth.move.MoveHandler;

import java.util.logging.Logger;

public class IterativeDeepening {

    private final Logger logger = Logger.getLogger("Bob");

    private final AlgorithmSettings settings;
    private final CachedMoveHandler moveHandler;
    private final ImprovedBoardEvaluator evaluator;

    private final int MAX_DEPTH = 20;

    public IterativeDeepening(CachedMoveHandler moveHandler, ImprovedBoardEvaluator evaluator) {
        this.moveHandler = moveHandler;
        this.evaluator = evaluator;

        this.settings = new AlgorithmSettings();
    }

    public IterativeDeepening(CachedMoveHandler moveHandler, ImprovedBoardEvaluator evaluator, AlgorithmSettings settings) {
        this.moveHandler = moveHandler;
        this.evaluator = evaluator;
        this.settings = settings;
    }

    public BoardField get(long timeLimit) {
        long startTime = System.currentTimeMillis();

        /*MinimaxEngine minimaxEngine = new MinimaxEngine(new MoveHandler(moveHandler), evaluator)
                .setKillerHeuristikEnabled(true);*/
        //BestReplySearchEngine brs = new BestReplySearchEngine(new CachedMoveHandler(moveHandler), evaluator, settings);

        BestReplySearchEngine brs = new BestReplySearchEngine(new CachedMoveHandler(moveHandler), evaluator, settings);

        BoardField bestMove = moveHandler.getMoves(
                moveHandler.getBoard().getPlayerPlayingAs()).iterator().next();
        logger.info("Best move found: " + bestMove);

        double totalBranchingFactor = 0;
        int completedDepths = 0;

        for (int depth = 1; depth <= MAX_DEPTH; depth++) {
            try {
                long timeLeft = Math.max(0, timeLimit - (System.currentTimeMillis() - startTime));

                double estimatedTime = 200;

                if (completedDepths > 0) {
                    double avgBranchingFactor = totalBranchingFactor / completedDepths;
                    long lastDuration = brs.getStatistics().getEndTime() - brs.getStatistics().getStartTime();
                    estimatedTime = (lastDuration * avgBranchingFactor);
                    logger.info( "{ lastDuration=" + lastDuration + "ms, avgBranching=" + avgBranchingFactor + ", estimatedTime=" + estimatedTime + "ms, timeLeft=" + timeLeft + "ms, buffer=" + brs.getBuffer() + "ms }");
                }

                // Aktuell 15% Zeit Puffer
                double buffer = estimatedTime * 0.15;

                if (estimatedTime + buffer >= timeLeft && completedDepths > 0) {
                    logger.info("Stopping at depth " + (depth - 1) + " due to time constraints. Time left " + timeLeft + ", estimated time " + (estimatedTime + buffer));
                    break;
                }

                logger.info("buffer: " + buffer + ", estimated time " + (estimatedTime + buffer) + ", timeLeft " + timeLeft);

                bestMove = brs.setTimeLimit(timeLimit, startTime).run(depth, buffer);

                totalBranchingFactor += brs.getStatistics().getBranchingFactor();
                completedDepths++;

                long duration = brs.getStatistics().getEndTime() - brs.getStatistics().getStartTime();

                logger.info("Depth " + depth + " completed in " + duration + "ms. estimation=" + estimatedTime);

            } catch (TimeLimitExceeded e) {
                logger.info("Time limit exceeded during minimax build. Returning best move so far.");
                logger.warning(e.getMessage());
                return bestMove;
            }
        }

        return bestMove;
    }
}
