package de.oth.board.tree;

import com.sun.source.tree.Tree;
import de.oth.Main;
import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.EvaluationManager;
import de.oth.board.evaluation.InitialEvaluation;
import de.oth.board.utils.MoveField;
import de.oth.manager.move.MoveManager;
import de.oth.networking.Move;

import java.util.HashSet;
import java.util.Set;

public class Minimax {

    public TreeResult minimax(int depth, int player, Board board) {
        //System.out.println("→ Minimax call: depth=" + depth + ", player=" + player);
        MoveManager moveManager = new MoveManager(board);
        EvaluationManager evaluationManager = new EvaluationManager(board);
        evaluationManager.evaluate(new InitialEvaluation());

        Set<MoveField> validMoves = moveManager.calculateMoves(player, board.getPositionsOf(player));

        if (depth == 0 || validMoves.isEmpty()) {
            int score = evaluationManager.calculateRating(player);
          //  System.out.println("player=" + player + ", score=" + score);

            // Ganz unten kein Zug!
            return new TreeResult(score, null);
        }

        int maximizer = Main.getBoardManager().getPlayerIdentifier();
        int playerCount = Main.getBoardManager().getPlayerCount();

        MoveField bestMove = null;

        // MAXIMIZER
        if (player == maximizer) {
            int maxEvaluation = Integer.MIN_VALUE;

            for (MoveField move : validMoves) {
                // 1. Board Objekt kopieren.
                Board boardCopy = new Board(board);
                int nextPlayer = (player % playerCount) + 1;

                MoveManager moveManagerCopy = new MoveManager(boardCopy);
                EvaluationManager evaluationManagerCopy = new EvaluationManager(boardCopy);
                evaluationManagerCopy.evaluate(new InitialEvaluation());

                // 2. Auf der Kopie den Zug ausführen
                moveManagerCopy.move(move, player, boardCopy);

                // 3. Evaluieren
                TreeResult result = minimax(depth - 1, nextPlayer, boardCopy);

                // 4. Maximieren
                //maxEvaluation = Integer.max(maxEvaluation, result.getScore());

                if (result.getScore() > maxEvaluation) {
                    maxEvaluation = result.getScore();
                    bestMove = move;
                }
            }
            //System.out.println("Evaluated by player=" + player + ", current best score=" + maxEvaluation);
            return new TreeResult(maxEvaluation, bestMove);
        } else {
            int minEvaluation = Integer.MAX_VALUE;

            for (MoveField move : validMoves) {
                // 1. Board Objekt kopieren.
                Board boardCopy = new Board(board);
                int nextPlayer = (player % playerCount) + 1;

                MoveManager moveManagerCopy = new MoveManager(boardCopy);
                EvaluationManager evaluationManagerCopy = new EvaluationManager(boardCopy);
                evaluationManagerCopy.evaluate(new InitialEvaluation());

                // 2. Auf der Kopie den Zug ausführen
                moveManagerCopy.move(move, player, boardCopy);

                // 3. Evaluieren
                TreeResult result = minimax(depth - 1, nextPlayer, boardCopy);

                // 4. Minimieren
                //minEvaluation = Integer.min(minEvaluation, result.getScore());

                if (result.getScore() < minEvaluation) {
                    minEvaluation = result.getScore();
                    bestMove = move;
                }
            }
            //System.out.println("Evaluated by player=" + player + ", current best score=" + minEvaluation);
            return new TreeResult(minEvaluation, bestMove);
        }
    }

    private int recursion(BoardField currentField) {
        return 0;
    }
}
