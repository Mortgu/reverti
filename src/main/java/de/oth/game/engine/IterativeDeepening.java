package de.oth.game.engine;

import de.oth.board.BoardEvaluator;
import de.oth.board.BoardField;
import de.oth.board.ImprovedBoardEvaluator;
import de.oth.game.IntelligenceEngine;
import de.oth.move.MoveHandler;
import de.oth.game.TimeLimitExceeded;

import java.util.logging.Logger;

public class IterativeDeepening extends IntelligenceEngine {

    private final Logger logger = Logger.getLogger("Bob");

    private final MoveHandler moveHandler;
    private final ImprovedBoardEvaluator evaluator;

    private final int MAX_DEPTH = 2550;

    public IterativeDeepening(MoveHandler moveHandler, ImprovedBoardEvaluator evaluator) {
        this.moveHandler = moveHandler;
        this.evaluator = evaluator;
    }

    @Override
    public BoardField run(long timeLimit) {
        long startTime = System.currentTimeMillis();

        MinimaxEngine minimaxEngine = new MinimaxEngine(new MoveHandler(moveHandler), evaluator)
                .setKillerHeuristikEnabled(false);

        BoardField bestMove = null;

        double totalBranchingFactor = 0;
        int completedDepths = 0;

        for (int depth = 1; depth <= MAX_DEPTH; depth++) {
            try {
                long timeLeft = Math.max(0, timeLimit - (System.currentTimeMillis() - startTime));

                double estimatedTime = 0;

                if (completedDepths > 0) {
                    double avgBranchingFactor = totalBranchingFactor / completedDepths;
                    long lastDuration = minimaxEngine.getStatistics().getEndTime() - minimaxEngine.getStatistics().getStartTime();
                    estimatedTime = (lastDuration * avgBranchingFactor);
                    logger.info( lastDuration + ", " + avgBranchingFactor + " = " + (lastDuration/totalBranchingFactor) * avgBranchingFactor);
                }

                double buffer = estimatedTime * 0.1;

                logger.info("1");

                if (estimatedTime + buffer >= timeLeft && completedDepths > 0) {
                    logger.info("Stopping at depth " + (depth-1) + " due to time constraints. Time left " + timeLeft + ", estimated time " + (estimatedTime + buffer));
                    break;
                }
                logger.info("2");

                bestMove = minimaxEngine.setTimeLimit(timeLimit, startTime).run(depth, buffer);

                totalBranchingFactor += minimaxEngine.getStatistics().getBranchingFactor();
                completedDepths++;

                long duration = minimaxEngine.getStatistics().getEndTime() - minimaxEngine.getStatistics().getStartTime();
                double avgBranchingFactor = totalBranchingFactor / completedDepths;

                logger.info("Depth " + depth + " completed in " + duration + "ms");
                logger.info("Average branching factor: " + avgBranchingFactor);
                logger.info("calculated time for this move was: " + (minimaxEngine.getStatistics().getEndTime() - minimaxEngine.getStatistics().getStartTime()) * (totalBranchingFactor / completedDepths));

            } catch (TimeLimitExceeded e) {
                logger.info("Time limit exceeded during minimax build. Returning best move so far.");
                logger.warning(e.getMessage());
                return bestMove;
            }
        }

        return bestMove;
    }
}
