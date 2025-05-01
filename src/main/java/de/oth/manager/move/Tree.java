package de.oth.manager.move;

import de.oth.Main;
import de.oth.board.BoardField;
import de.oth.board.EvaluationManager;
import de.oth.board.evaluation.InitialEvaluation;

import java.util.HashSet;

public class Tree {

    public static TreeResult minimax(int depth, int player, MoveHandler moveHandler) {
        // TODO: 1. Alle Validen Züge für das aktuelle board und den aktuellen spieler berechnen
        // Kopiert den MoveHandler und das Board
        MoveHandler currentMoveHandler = new MoveHandler(moveHandler);
        HashSet<BoardField> validMoves = moveHandler.getMoves(player, moveHandler.getBoard().getPlayerPositions().get(player));

        // TODO: 2. Abbruch bedingung
        if (depth == 0 || validMoves.isEmpty()) {
            // TODO: 2.1 Kopie von EvaluationManager für das aktuelle spielfeld.
            EvaluationManager evaluationManager = new EvaluationManager(Main.getEvaluationManager());
            evaluationManager.evaluate(new InitialEvaluation());
            int score = evaluationManager.calculateRating(player);
            return new TreeResult(null, score);
        }

        TreeResult bestResult = null;

        // TODO: 3. Überprüfen ob ich aktuell der maximizer oder der minimizer bin.
        if (Main.getBoardManager().getPlayerIdentifier() == player) {
            // TODO: MAXIMIZER
            int maxEval = Integer.MIN_VALUE;
            for (BoardField field : validMoves) {
                currentMoveHandler.move(field, player);

                TreeResult result = minimax(depth - 1,  (player % moveHandler.getBoard().getPlayerCount()) + 1, currentMoveHandler);
                int score = result.getScore();

                if (score > maxEval || bestResult == null) {
                    maxEval = score;
                    bestResult = new TreeResult(field, score);
                }
            }
        } else {
            // TODO: MINIMIZER
            int minEval = Integer.MAX_VALUE;
            for (BoardField field : validMoves) {
                currentMoveHandler.move(field, player);

                TreeResult result = minimax(depth - 1, (player % moveHandler.getBoard().getPlayerCount()) + 1, currentMoveHandler);
                int score = result.getScore();

                if (score < minEval || bestResult == null) {
                    minEval = score;
                    bestResult = new TreeResult(field, score);
                }
            }
        }

        return bestResult;
    }

}
