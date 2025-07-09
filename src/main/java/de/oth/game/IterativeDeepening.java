package de.oth.game;

import de.oth.board.BoardField;
import de.oth.exceptions.TimeLimitExceeded;
import de.oth.exceptions.ValidMovesEmptyException;
import de.oth.move.CachedMoveHandler;

import java.util.List;
import java.util.logging.Logger;

public class IterativeDeepening {

    private final Logger logger = Logger.getLogger("Bob");
    private Timer timer = Timer.getTimer();

    private final AlgorithmSettings settings;
    private final CachedMoveHandler moveHandler;

    private final int MAX_DEPTH = 10000;

    public IterativeDeepening(CachedMoveHandler moveHandler, AlgorithmSettings settings) {
        this.moveHandler = moveHandler;
        this.settings = settings;
    }

    public BoardField search() {
        // speichert immer die letzte ausgabe -> reduziert ausgaben auf 1 pro Durchlauf
        String output = null;

        BestReplySearch brs = new BestReplySearch(new CachedMoveHandler(moveHandler), settings);

        List<BoardField> validMoves = moveHandler.getMoves(moveHandler.getBoard().getPlayerPlayingAs());

        if (timer.isTimeOver(20) && !validMoves.isEmpty()) {
            return validMoves.get(0);
        }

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
                double estimatedTime = 200;

                if (completedDepths > 0) {
                    double avgBranchingFactor = totalBranchingFactor / completedDepths;
                    long lastDuration = brs.getStatistics().getEndTime() - brs.getStatistics().getStartTime();
                    double logN = (depth / 2.0) * Math.log10(brs.getStatistics().getBranchingFactor());
                    long timePerState = lastDuration / Math.max(1, brs.getStatistics().getTotalNodes());
                    estimatedTime = Math.max(logN * timePerState, 100);

                    output = String.format(
                            "currentDepth=%d || lastDuration=%dms || avgBranching=%.2f || estimatedTime=%.2fms || timeLeft=%.2fms || buffer=%dms ",
                            depth - 1, lastDuration, avgBranchingFactor, estimatedTime, (double) timer.getTimeLeft(),
                            (long) timer.getBuffer());
                }

                timer.calculateBuffer();

                if (estimatedTime >= (timer.getTimeLeft() - timer.getBuffer()) && completedDepths > 0) {
                    logger.info("Stopping at depth " + (depth - 1) + " due to time constraints. Time left " + timer.getBuffer()
                            + ", estimated time + buffer " + (estimatedTime + timer.getBuffer()));
                    logger.info(!output.isEmpty() ? output : "output is empty, this is odd...");
                    break;
                }

                bestMove = brs.run(depth);

                totalBranchingFactor += brs.getStatistics().getBranchingFactor();
                completedDepths++;

            } catch (TimeLimitExceeded e) {
                logger.info(
                        "Time limit exceeded during minimax build. Returning best move so far. (depth=" + depth + ")");
                logger.info("error message: " + e.getMessage());
                return bestMove;
            } catch (ValidMovesEmptyException e) {
                logger.info("Valid moves seem to be empty, how did that happen? ");
            }
        }

        return bestMove;
    }
}
