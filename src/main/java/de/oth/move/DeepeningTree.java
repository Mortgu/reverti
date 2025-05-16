package de.oth.move;

import de.oth.board.BoardEvaluator;
import de.oth.board.BoardField;
import de.oth.board.Player;

import java.util.*;

public class DeepeningTree {

    private final MoveHandler moveHandler;
    private final BoardEvaluator boardEvaluator;

    private final Player player;

    // Key = Hash vom Board im Zustand x + Hash vom Move
    // Statisch da der Baum auch noch nach dem Ende gespeichert bleiben soll.
    private static final HashMap<Long, HashSet<Integer>> tree = new HashMap<>();

    public DeepeningTree(MoveHandler moveHandler) {
        this.moveHandler = moveHandler;
        this.boardEvaluator = new BoardEvaluator(moveHandler.getBoard());

        this.player = moveHandler.getBoard().getPlayer(moveHandler.getBoardManager().getPlayerPlayingAs());

    }

    public BoardField iterativeDeepening(long timeLimit) {
        long startTime = System.currentTimeMillis();

        BoardField bestMove = null;

        int depth = 0;
        long timeLeft;

        // timeLimit - (System.currentTimeMillis() - startTime)
        while ((timeLeft = timeLimit - (System.currentTimeMillis() - startTime)) >= 10) {
            int currentPlayerIdentifier = depth % moveHandler.getBoard().getPlayerCount() + 1;

            try {
                int bestScore = alphaBetaPruningRoot(moveHandler.getBoard().getPlayer(currentPlayerIdentifier), depth, startTime, timeLimit);
                System.out.println(bestScore + " " + depth);
            } catch (TimeLimitExceeded exception) {
                System.err.println("[IterativeDeepening] Time limit exceeded!");
                break;
            }

            depth++;
        }

        return bestMove;
    }

    // Immer ganz oben, wenn dann aufgerufen wird.
    private int alphaBetaPruningRoot(Player player, int depth, long startTime, long timeLimit) throws TimeLimitExceeded {
        if (depth <= 0) {
            // ValidMoves absteigend sortieren und erstes element zurückgeben.
            return boardEvaluator.getScore(moveHandler.getBoardManager().getPlayerPlayingAs());
        }

        int bestScore = 0;
        long rootBoardHash = moveHandler.getBoard().getZobristHash();

        // Wenn wir das board kennen und dieses auch Kinder hat, brauchen wir nicht nochmal validMoves
        if (DeepeningTree.tree.containsKey(rootBoardHash) && !DeepeningTree.tree.get(rootBoardHash).isEmpty()) {
            // Für jedes Kind das Board wieder herstellen durch das Ausführen der Moves
            for (int children : DeepeningTree.tree.get(rootBoardHash)) {
                int[] coordinates = BoardField.intToObj(children);
                BoardField move = moveHandler.getBoard().get(coordinates[0], coordinates[1]);

                moveHandler.move(move, player, move.getFieldProcessor().getMessageContent());

                // Hier ist das Board wieder richtig hergestellt.
                bestScore = Math.max(bestScore, alphaBetaPruningRoot(moveHandler.getBoard().getNextNotDisqualified(player), depth - 1, startTime, timeLimit));

                moveHandler.undoMove();
            }

            return bestScore;
        }

        HashSet<BoardField> validMoves = moveHandler.getMoves(player);

        if (validMoves.isEmpty()) {
            return boardEvaluator.getScore(moveHandler.getBoardManager().getPlayerPlayingAs());
        }

        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;

        /**
         *          O  <- rootBoardHash children = [x1, x2]
         *        /  \
         *      x1     x2 <- stateHash: Neuer Hash des veränderten Boards children = []
         */
        HashSet<Integer> childrenCache = new HashSet<>();
        for (BoardField move : validMoves) {
            moveHandler.move(move, player, move.getFieldProcessor().getMessageContent());

            long stateHash = moveHandler.getBoard().getZobristHash();
            DeepeningTree.tree.computeIfAbsent(stateHash, k -> new HashSet<>());
            childrenCache.add(move.getInt(player.getId()));

            bestScore = Math.max(bestScore, boardEvaluator.getScore(player.getId()));

            moveHandler.undoMove();
        }

        DeepeningTree.tree.put(rootBoardHash, childrenCache);

        return bestScore;
    }

    // Mitten im Baum
    private int alphaBetaPruningRec(Player player, int depth, int alpha, int beta) throws TimeLimitExceeded {
        return 0;
    }


    private void checkTime(long startTime, long timeLimit) throws TimeLimitExceeded {
        if (System.currentTimeMillis() - startTime > timeLimit) {
            throw new TimeLimitExceeded();
        }
    }

    private static class TimeLimitExceeded extends Exception {}

    public MoveHandler getMoveHandler() {
        return moveHandler;
    }


}
