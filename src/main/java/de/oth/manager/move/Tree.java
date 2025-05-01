package de.oth.manager.move;

import de.oth.Main;
import de.oth.board.BoardField;
import de.oth.board.EvaluationManager;
import de.oth.board.evaluation.InitialEvaluation;

import java.util.HashSet;

public class Tree {
    private static int nodeCount = 0; // Zählt alle untersuchten Knoten

    public static TreeResult minimax(int depth, int player, MoveHandler moveHandler) {
        nodeCount = 0;
        return minimaxRecursive(depth, player, moveHandler, true);
    }

    private static TreeResult minimaxRecursive(int depth, int player, MoveHandler moveHandler, boolean isMaximizing) {
        nodeCount++; // Zähler erhöhen
        // TODO: 1. Alle Validen Züge für das aktuelle board und den aktuellen spieler berechnen
        // Kopiert den MoveHandler und das Board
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
        int extremeEval = isMaximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        for (BoardField field : validMoves) {
            System.out.println("board before tree move: ");
            moveHandler.getBoard().print();
            moveHandler.move(field, player);
            System.out.println("board after tree move: ");
            moveHandler.getBoard().print();

            TreeResult result = minimaxRecursive(
                    depth - 1,
                    (player % moveHandler.getBoard().getPlayerCount()) + 1,
                    moveHandler,
                    !isMaximizing
            );

            moveHandler.undoMove();
            System.out.println(player + " board after move " + field + " undo: ");
            moveHandler.getBoard().print();

            // Bewertung aktualisieren
            if ((isMaximizing && result.getScore() > extremeEval) ||
                    (!isMaximizing && result.getScore() < extremeEval)) {
                extremeEval = result.getScore();
                bestResult = new TreeResult(field, extremeEval);
            }
        }

        return bestResult;
    }

    public static void increaseCount() {
        nodeCount++;
    }

    public static int getNodeCount() {
        return nodeCount;
    }
}
