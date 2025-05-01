package de.oth.board.tree;

import de.oth.Main;
import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.BoardManager;
import de.oth.board.EvaluationManager;
import de.oth.board.evaluation.InitialEvaluation;
import de.oth.board.utils.MoveField;
import de.oth.manager.move.MoveManager;

import java.util.HashSet;
import java.util.Set;

/**
 * The Minimax class implements the Minimax algorithm for decision-making in a game.
 * It evaluates possible moves and determines the best move for a given player.
 */
public class Minimax {

    /**
     * Executes the Minimax algorithm to determine the best move for a player.
     *
     * @param depth The maximum depth of the recursion (search tree depth).
     * @param player The identifier of the current player.
     * @param board The current state of the game board.
     * @return A TreeResult object containing the score and the best move for the player.
     */
    /*public TreeResult minimax(int depth, int player, Board board, BoardManager boardManager) {
        MoveManager mainMoveManager = Main.getMoveManager();
        HashSet<MoveField> validMoves2 = Main.getMoveManager().calculateMoves(player, board.getPlayerPositions().get(player));
        System.out.println("player=" + player + "; validMoves: " + validMoves2);

        // Initialize managers for move calculation and board evaluation
        MoveManager moveManager = new MoveManager(board, boardManager);
        System.out.println(moveManager.equals(Main.getMoveManager()));
        EvaluationManager evaluationManager = new EvaluationManager(board);
        evaluationManager.evaluate(new InitialEvaluation());

        // Calculate all valid moves for the current player
        HashSet<MoveField> validMoves = moveManager.calculateMoves(player, board.getPlayerPositions().get(player));
        System.out.println("player=" + player + "; validMoves: " + validMoves);

        // Base case: If depth is 0 or no valid moves are available, return the evaluation score
        if (depth == 0 || validMoves.isEmpty()) {
            int score = evaluationManager.calculateRating(Main.getBoardManager().getPlayerIdentifier());
            return new TreeResult(null, score);
        }

        // Retrieve the maximizer player identifier and total player count
        int maximizer = Main.getBoardManager().getPlayerIdentifier();
        int playerCount = board.getPlayerCount();

        MoveField bestMove = null;

        // MAXIMIZER logic: Maximize the score for the current player
        if (player == maximizer) {
            int maxEvaluation = Integer.MIN_VALUE;

            for (MoveField move : validMoves) {
                // 1. Create a copy of the board
                Board boardCopy = new Board(board);
                int nextPlayer = (player % playerCount) + 1;

                // Initialize managers for the copied board
                MoveManager moveManagerCopy = new MoveManager(boardCopy, boardManager);
                EvaluationManager evaluationManagerCopy = new EvaluationManager(boardCopy);
                evaluationManagerCopy.evaluate(new InitialEvaluation());

                // 2. Execute the move on the copied board
                moveManagerCopy.move(move, player, boardCopy);

                // 3. Recursively evaluate the resulting board state
                TreeResult result = minimax(depth - 1, nextPlayer, boardCopy, boardManager);

                // 4. Update the maximum evaluation and best move if necessary
                if (result.getScore() > maxEvaluation) {
                    maxEvaluation = result.getScore();
                    bestMove = move;
                }
            }
            return new TreeResult(bestMove, maxEvaluation);
        } else {
            // MINIMIZER logic: Minimize the score for the current player
            int minEvaluation = Integer.MAX_VALUE;

            for (MoveField move : validMoves) {
                // 1. Create a copy of the board
                Board boardCopy = new Board(board);
                int nextPlayer = (player % playerCount) + 1;

                // Initialize managers for the copied board
                MoveManager moveManagerCopy = new MoveManager(boardCopy, boardManager);
                EvaluationManager evaluationManagerCopy = new EvaluationManager(boardCopy);
                evaluationManagerCopy.evaluate(new InitialEvaluation());

                // 2. Execute the move on the copied board
                moveManagerCopy.move(move, player, boardCopy);

                // 3. Recursively evaluate the resulting board state
                TreeResult result = minimax(depth - 1, nextPlayer, boardCopy, boardManager);

                // 4. Update the minimum evaluation and best move if necessary
                if (result.getScore() < minEvaluation) {
                    minEvaluation = result.getScore();
                    bestMove = move;
                }
            }
            return new TreeResult(bestMove, minEvaluation);
        }
    }*/
}
