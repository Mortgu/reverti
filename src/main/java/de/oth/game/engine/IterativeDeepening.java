package de.oth.game.engine;

import de.oth.board.BoardField;
import de.oth.game.AlgorithmSettings;
import de.oth.game.TimeLimitExceeded;
import de.oth.game.TreeStatistics;
import de.oth.game.ValidMovesEmptyException;
import de.oth.game.community.CommunityAnalyzer;
import de.oth.move.CachedMoveHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class IterativeDeepening {

    private final Logger logger = Logger.getLogger("Bob");

    private final AlgorithmSettings settings;
    private final CachedMoveHandler moveHandler;
    private final CommunityAnalyzer communityAnalyzer;

    private final int MAX_DEPTH = 300;

    public IterativeDeepening(CachedMoveHandler moveHandler, CommunityAnalyzer communityAnalyzer) {
        this.moveHandler = moveHandler;

        this.settings = new AlgorithmSettings();
        this.communityAnalyzer = communityAnalyzer;
    }

    public IterativeDeepening(CachedMoveHandler moveHandler, AlgorithmSettings settings,
                              CommunityAnalyzer communityAnalyzer) {
        this.moveHandler = moveHandler;
        this.settings = settings;
        this.communityAnalyzer = communityAnalyzer;
    }

    public record Statistics(int depth, long lastDuration, double averageBranchingFactor,
                             double estimatedTime, long timeLeft, double buffer, long timePerState) {
    }

    private List<Statistics> statistics;

    public BoardField get(long startTime, long timeLimit) {
        statistics = new ArrayList<>();

        BestReplySearchEngine brs = new BestReplySearchEngine(
                new CachedMoveHandler(moveHandler), settings, communityAnalyzer);

        List<BoardField> validMoves = moveHandler.getMoves(moveHandler.getBoard().getPlayerPlayingAs(), startTime, timeLimit);
        if ((System.currentTimeMillis() - startTime) > timeLimit) {
            if (!validMoves.isEmpty())
                return validMoves.get(0);
        }

        // BoardField bestMove = moveHandler.getSingleMove(moveHandler.getBoard().getPlayerPlayingAs(), startTime, timeLimit);;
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

                double avgBranchingFactor = totalBranchingFactor / Math.max(1, completedDepths);
                long lastDuration = brs.getStatistics().getEndTime() - brs.getStatistics().getStartTime();
                long timePerState = lastDuration / Math.max(1, brs.getStatistics().getTotalNodes());

                double logN = (depth / 2.0) * Math.log10(brs.getStatistics().getBranchingFactor());

                double estimatedTime = Math.max(logN * timePerState, 100);
                double buffer = Math.max(150, Math.min(timeLimit * 0.15, 1000));

                statistics.add(new Statistics(depth, lastDuration, avgBranchingFactor, logN * timePerState,
                        timeLeft, buffer, timePerState));

                if (estimatedTime + buffer >= timeLeft && completedDepths > 0) {
                    logger.info("Stopping at depth " + (depth - 1) + " due to time constraints. Time left " + timeLeft
                            + ", estimated time " + (estimatedTime + buffer));
                    return bestMove;
                }

                bestMove = brs.setTimeLimit(timeLimit, startTime).run(depth, buffer);

                totalBranchingFactor += brs.getStatistics().getBranchingFactor();
                completedDepths++;
            } catch (TimeLimitExceeded e) {
                logger.info("Time limit exceeded during minimax build. Returning best move so far. (depth=" + depth + ")");

                return bestMove;
            } catch (ValidMovesEmptyException e) {
                logger.info("Valid moves seem to be empty, how did that happen? ");
            }
        }

        return bestMove;
    }

    public List<Statistics> getStatistics() {
        return statistics;
    }
}
