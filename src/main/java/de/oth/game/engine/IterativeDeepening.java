package de.oth.game.engine;

import de.oth.board.BoardField;
import de.oth.board.ImprovedBoardEvaluator;
import de.oth.game.AlgorithmSettings;
import de.oth.game.TimeLimitExceeded;
import de.oth.game.community.CommunityAnalyzer;
import de.oth.move.CachedMoveHandler;
import de.oth.move.MoveHandler;

import java.util.List;
import java.util.logging.Logger;

public class IterativeDeepening {

    private final Logger logger = Logger.getLogger("Bob");

    private final AlgorithmSettings settings;
    private final CachedMoveHandler moveHandler;
    private final ImprovedBoardEvaluator evaluator;
    private final CommunityAnalyzer communityAnalyzer;

    private final int MAX_DEPTH = 20;

    public IterativeDeepening(CachedMoveHandler moveHandler, ImprovedBoardEvaluator evaluator, CommunityAnalyzer communityAnalyzer) {
        this.moveHandler = moveHandler;
        this.evaluator = evaluator;

        this.settings = new AlgorithmSettings();
        this.communityAnalyzer = communityAnalyzer;
    }

    public IterativeDeepening(CachedMoveHandler moveHandler, ImprovedBoardEvaluator evaluator, AlgorithmSettings settings, CommunityAnalyzer communityAnalyzer) {
        this.moveHandler = moveHandler;
        this.evaluator = evaluator;
        this.settings = settings;
        this.communityAnalyzer = communityAnalyzer;
    }

    public BoardField get(long timeLimit) {
        long startTime = System.currentTimeMillis();

        // MinimaxEngine brs = new MinimaxEngine(new CachedMoveHandler(moveHandler),
        // evaluator, settings);
        // TODO: Evt. auf der orginalen map spielen und nach dem senden des Zuges
        // pointer anpassen.
        BestReplySearchEngine brs = new BestReplySearchEngine(
                new CachedMoveHandler(moveHandler), evaluator, settings, communityAnalyzer);

        List<BoardField> validMoves = moveHandler.getMoves(moveHandler.getBoard().getPlayerPlayingAs());
        BoardField bestMove = null;

        if (!validMoves.isEmpty()) {
            bestMove = validMoves.get(0);
        } else {
            throw new Error("[IterativeDeepening] No valid moves found.");
        }

        double totalBranchingFactor = 0;
        int completedDepths = 0;

        for (int depth = 1; depth <= MAX_DEPTH; depth++) {
            try {
                long timeLeft = Math.max(0, timeLimit - (System.currentTimeMillis() - startTime));

                // TODO:
                double estimatedTime = 200;

                if (completedDepths > 0) {
                    double avgBranchingFactor = totalBranchingFactor / completedDepths;
                    long lastDuration = brs.getStatistics().getEndTime() - brs.getStatistics().getStartTime();
                    estimatedTime = (lastDuration * avgBranchingFactor);

                    String output = String.format(
                            "lastDuration=%dms || avgBranching=%.2f || estimatedTime=%.2fms || timeLeft=%.2fms || buffer=%dms ",
                            lastDuration,
                            avgBranchingFactor,
                            estimatedTime,
                            (double) timeLeft,
                            (long) brs.getBuffer());
                    logger.info(output);
                }

                // Aktuell 15% Zeit Puffer
                //double avgDuration = completedDepths > 0 ? (double) (brs.getStatistics().getEndTime() - brs.getStatistics().getStartTime()) / completedDepths : 200;
                //double buffer = Math.max(150, Math.min(timeLeft * 0.3, avgDuration * 0.2));
                double buffer = Math.max(150, timeLimit * 0.15);

                if (estimatedTime + buffer >= timeLeft && completedDepths > 0) {
                    logger.info("Stopping at depth " + (depth - 1) + " due to time constraints. Time left " + timeLeft
                            + ", estimated time " + (estimatedTime + buffer));
                    //break;
                }

                bestMove = brs.setTimeLimit(timeLimit, startTime).run(depth, buffer);

                totalBranchingFactor += brs.getStatistics().getBranchingFactor();
                completedDepths++;

                long duration = brs.getStatistics().getEndTime() - brs.getStatistics().getStartTime();

                logger.info(String.format(
                        "Depth %d completed in %.2fms. estimation=%.2fms",
                        depth,
                        (double) duration,
                        estimatedTime));

            } catch (TimeLimitExceeded e) {
                logger.info("Time limit exceeded during minimax build. Returning best move so far.");
                return bestMove;
            }
        }

        return bestMove;
    }
}
