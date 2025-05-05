package de.oth;

import de.oth.board.BoardEvaluator;
import de.oth.board.BoardField;
import de.oth.board.BoardManager;
import de.oth.board.evaluation.EvaluationManager;
import de.oth.board.evaluation.methods.InitialEvaluation;
import de.oth.board.evaluation.methods.SituationEvaluation;
import de.oth.move.MoveHandler;
import de.oth.move.TreeResult;
import de.oth.move.WeightedMove;
import de.oth.networking.Client;
import de.oth.utils.ArgumentUtilities;

import java.util.*;

public class Main {

    // Key = argument id (-p, -h, ...), Value = value
    private static HashMap<String, String> arguments;

    public static BoardManager boardManager;
    public static BoardEvaluator boardEvaluator;

    public static EvaluationManager evaluationManager;

    public static MoveHandler moveHandler;

    public static void main(String[] args) {
        // handle command line arguments
        arguments = ArgumentUtilities.parseProgrammOption(args);

        String IP = arguments.getOrDefault("-h", "localhost");
        int port = Integer.parseInt(arguments.getOrDefault("-p", "7777"));

         Client client = new Client();
        client.connect(IP, port);
        client.destroyYourEnemies();
        //*/


        // Code fürs lokale testen ohne server

 /*        String mapString = "2\n" +
                "0\n" +
                "0 0\n" +
                "11 13\n" +
                "i c 0 0 0 0 0 0 - - - - - \n" +
                "c i 0 0 0 0 0 0 - - - - - \n" +
                "0 0 b 0 0 0 0 0 - - - - - \n" +
                "0 0 0 b 0 0 0 0 - - - - - \n" +
                "0 0 0 0 0 2 1 1 - - - - - \n" +
                "0 0 0 0 0 1 2 0 2 0 0 0 0 \n" +
                "0 0 0 0 0 1 1 1 1 1 0 0 0 \n" +
                "- - - - - - 1 1 0 b 0 0 0 \n" +
                "- - - - - - 0 1 0 0 b 0 0 \n" +
                "- - - - - - 0 0 0 0 0 i c \n" +
                "- - - - - - 0 0 0 0 0 c i \n" +
                "7 4 2 <-> 8 5 0\n" +
                "5 6 4 <-> 6 7 6\n" +
                "4 6 4 <-> 6 8 6\n" +
                "7 3 2 <-> 9 5 0";

        boardManager = new BoardManager(mapString, 1);
        boardEvaluator = new BoardEvaluator(boardManager.getBoard());
        System.out.println(boardEvaluator.getScore(2));
        boardEvaluator.printMap(boardEvaluator.getStaticScoreMap());

        moveHandler = new MoveHandler(boardManager);

        evaluationManager = new EvaluationManager(boardManager.getBoard());
        // EVALUATION
        evaluationManager.evaluate(new InitialEvaluation());
        evaluationManager.evaluate(new SituationEvaluation());
        System.out.println(moveHandler.getMoves(boardManager.getPlayerIdentifier(), boardManager.getBoard().getPositionsOf(boardManager.getPlayerIdentifier())));

        TreeResult result = moveHandler.minimax(3, boardManager.getPlayerIdentifier(), moveHandler);
        System.out.println(result);

        moveHandler.move(result.getField(), 1);

        boardManager.getBoard().print();
*/
    }

    public static String getProgramArgument(String key) {
        return arguments.getOrDefault(key, null);
    }

    public static HashMap<String, String> getArguments() {
        return arguments;
    }

    public static BoardManager getBoardManager() {
        return boardManager;
    }

    public static EvaluationManager getEvaluationManager() {
        return evaluationManager;
    }

    public static void setBoardManager(BoardManager boardManager) {
        Main.boardManager = boardManager;
    }

    public static void setEvaluationManager(EvaluationManager evaluationManager) {
        Main.evaluationManager = evaluationManager;
    }

    public static MoveHandler getMoveHandler() {
        return moveHandler;
    }

    public static void setMoveHandler(MoveHandler moveHandler) {
        Main.moveHandler = moveHandler;
    }

    public static BoardEvaluator getBoardEvaluator() {
        return boardEvaluator;
    }

    public static void setBoardEvaluator(BoardEvaluator boardEvaluator) {
        Main.boardEvaluator = boardEvaluator;
    }
}
