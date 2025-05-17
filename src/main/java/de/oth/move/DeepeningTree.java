package de.oth.move;

import de.oth.board.BoardEvaluator;
import de.oth.board.BoardField;
import de.oth.board.Player;

import java.awt.im.spi.InputMethod;
import java.util.*;

public class DeepeningTree {

    private final MoveHandler moveHandler;
    private final BoardEvaluator boardEvaluator;

    private final Player player;

    public class TreeStats {
        private int totalNodes;
        private int leafNodes;
        private int interiorNodes;

        public void incrementTotalNodes() { totalNodes++; }
        public void incrementLeafNodes() { leafNodes++; }
        public void incrementInteriorNodes() { interiorNodes++; }

        // Getter und Reset-Methoden
        public void reset() {
            totalNodes = 0;
            leafNodes = 0;
            interiorNodes = 0;
        }

        @Override
        public String toString() {
            return "TreeStats{" +
                    "totalNodes=" + totalNodes +
                    ", leafNodes=" + leafNodes +
                    ", interiorNodes=" + interiorNodes +
                    '}';
        }
    }

    private final TreeStats stats = new TreeStats();

    // Key = Hash vom Board im Zustand x + Hash vom Move
    // Statisch da der Baum auch noch nach dem Ende gespeichert bleiben soll.
    private static final HashMap<Long, HashSet<Integer>> tree = new HashMap<>();

    public static void printTree() {
        for (Map.Entry<Long, HashSet<Integer>> entry : tree.entrySet()) {
            System.out.print("{ hash=" + entry.getKey() + ", children=[");
            for (Integer integer : entry.getValue()) {
                System.out.print(integer + ", ");
            }
            System.out.print("] }\n");
        }
    }

    public DeepeningTree(MoveHandler moveHandler) {
        this.moveHandler = moveHandler;
        this.boardEvaluator = new BoardEvaluator(moveHandler.getBoard());

        this.player = moveHandler.getBoard().getPlayer(moveHandler.getBoardManager().getPlayerPlayingAs());
    }

    int totalNodes, interiorNodes, leafNodes;

    public BoardField iterativeDeepening(long timeLimit) {
        long startTime = System.currentTimeMillis();

        int depth = 1;
        BoardField bestMove = null;

        totalNodes = 0;
        interiorNodes = 0;
        leafNodes = 0;

        Player currentPlayer = moveHandler.getBoard().getPlayer(
                moveHandler.getBoardManager().getPlayerPlayingAs()
        );

        long elapsed, timeLeft; // timeLimit - (System.currentTimeMillis() - startTime)
        while ((timeLeft = timeLimit - (System.currentTimeMillis() - startTime)) >= 50) {
            //System.out.print("\rtime left: " + (timeLeft / 1_000.0) + "s        ");
            //System.out.flush();
            int currentPlayerIdentifier = depth % moveHandler.getBoard().getPlayerCount() + 1;

            try {
                long cur = System.currentTimeMillis();
                bestMove = alphaBetaPruningRoot(currentPlayer, depth, startTime, timeLimit);
                //System.out.println("{ depth=" + depth + ", bestMove=" + bestMove + ", time=" + (System.currentTimeMillis() - cur) + "ms, stats=" + stats + " }");
                //stats.reset();
            } catch (TimeLimitExceeded exception) {
                System.err.println("[IterativeDeepening] Time limit exceeded at depth " + depth + ". Sending current best move!");
                break;
            }

            depth++;
        }

        return bestMove;
    }

    // Immer ganz oben, wenn dann aufgerufen wird.
    private BoardField alphaBetaPruningRoot(Player rootPlayer, int depth, long startTime, long timeLimit) throws TimeLimitExceeded {

        checkTime(startTime, timeLimit);

        long rootBoardHash = moveHandler.getBoard().getZobristHash();

        BoardField bestMove = null;
        int maxEval = Integer.MIN_VALUE;
        if (DeepeningTree.tree.containsKey(rootBoardHash)) {
            System.out.println(rootBoardHash+ ", " + DeepeningTree.tree.get(rootBoardHash));
            //checkTime(startTime, timeLimit);
            for (int children : DeepeningTree.tree.get(rootBoardHash)) {
                System.out.println(children);
                int[] coordinates = BoardField.intToObj(children);
                BoardField move = moveHandler.getBoard().get(coordinates[0], coordinates[1]);
                moveHandler.move(move, rootPlayer, move.getFieldProcessor().getMessageContent());

                //rootBoardHash = moveHandler.getBoard().getZobristHash();

                int eval = alphaBetaPruningRec(moveHandler.getBoard().getNextNotDisqualified(rootPlayer),
                        depth - 1, Integer.MIN_VALUE, Integer.MAX_VALUE, startTime, timeLimit);

                moveHandler.undoMove();

                if (eval > maxEval) {
                    maxEval = eval;
                    bestMove = move;
                }
            }//*/
        } else {
            HashSet<Integer> childrenCache = new HashSet<>();
            for (BoardField move : moveHandler.getMoves(rootPlayer)) {
                //checkTime(startTime, timeLimit);
                moveHandler.move(move, rootPlayer, move.getFieldProcessor().getMessageContent());

                long stateHash = moveHandler.getBoard().getZobristHash();
                int eval = alphaBetaPruningRec(moveHandler.getBoard().getNextNotDisqualified(rootPlayer), depth - 1, Integer.MIN_VALUE, Integer.MAX_VALUE, startTime, timeLimit);
                System.out.println(move + ", " + eval);
                DeepeningTree.tree.computeIfAbsent(stateHash, k -> new HashSet<>());
                childrenCache.add(move.getInt(rootPlayer.getId()));

                moveHandler.undoMove();

                if (maxEval < eval) {
                    maxEval = eval;
                    bestMove = move;
                }
            }

            //DeepeningTree.tree.put(rootBoardHash, childrenCache);
        }

        return bestMove;
    }

    // Mitten im Baum
    private int alphaBetaPruningRec(Player currentPlayer, int depth, int alpha, int beta, long startTime, long timeLimit) throws TimeLimitExceeded {
        //checkTime(startTime, timeLimit);

        if (depth <= 0) {
            return boardEvaluator.getScore(moveHandler.getBoardManager().getPlayerPlayingAs());
        }

        int bestScore = (currentPlayer.getId() == moveHandler.getBoardManager().getPlayerPlayingAs())
                ? Integer.MIN_VALUE
                : Integer.MAX_VALUE;
        for (BoardField move : moveHandler.getMoves(currentPlayer)) {
            moveHandler.move(move, currentPlayer, move.getFieldProcessor().getMessageContent());

            int score = alphaBetaPruningRec(
                    moveHandler.getBoard().getNextNotDisqualified(currentPlayer),
                    depth - 1,
                    -beta,
                    -alpha,
                    startTime,
                    timeLimit
            );

            moveHandler.undoMove();

            if (currentPlayer.getId() == moveHandler.getBoardManager().getPlayerPlayingAs()) {
                // Maximieren für den ursprünglichen Spieler
                bestScore = Math.max(bestScore, score);
                alpha = Math.max(alpha, bestScore);
            } else {
                // Minimieren für Gegner
                bestScore = Math.min(bestScore, score);
                beta = Math.min(beta, bestScore);
            }
            if (alpha >= beta) break;
        }

        return bestScore;
    }

    private void checkTime(long startTime, long timeLimit) throws TimeLimitExceeded {
        if (System.currentTimeMillis() - startTime > timeLimit) {
            throw new TimeLimitExceeded();
        }
    }

    private static class TimeLimitExceeded extends Exception {
    }

    public MoveHandler getMoveHandler() {
        return moveHandler;
    }


}
