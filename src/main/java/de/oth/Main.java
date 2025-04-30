package de.oth;

import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.BoardManager;
import de.oth.board.EvaluationManager;
import de.oth.board.evaluation.InitialEvaluation;
import de.oth.board.evaluation.SituationEvaluation;
import de.oth.board.tree.Minimax;
import de.oth.board.tree.TreeResult;
import de.oth.board.utils.MoveField;
import de.oth.manager.move.MoveManager;
import de.oth.networking.Client;
import de.oth.utils.ArgumentUtilities;

import java.util.*;

public class Main {

    // Key = argument id (-p, -h, ...), Value = value
    private static HashMap<String, String> arguments;

    public static BoardManager boardManager;
    public static EvaluationManager evaluationManager;
    public static MoveManager moveManager;

    public static void main(String[] args) {
        // handle command line arguments
        arguments = ArgumentUtilities.parseProgrammOption(args);

        String IP = arguments.getOrDefault("-h", "localhost");
        int port = Integer.parseInt(arguments.getOrDefault("-p", "7777"));

/*        Client client = new Client();
        client.connect(IP, port);
        client.destroyYourEnemies();//*/

       String mapString = "2\n" +
               "1\n" +
               "1 0\n" +
               "21 21\n" +
               "- - - - - - - 2 2 2 2 2 2 2 - - - - - - - \n" +
               "- 2 2 2 2 2 - 2 2 2 2 2 2 2 - 2 2 2 2 2 - \n" +
               "- 2 2 2 2 2 - 2 2 2 2 2 2 2 - 2 2 2 2 2 - \n" +
               "- 2 2 2 2 2 - 2 2 2 2 2 2 2 - 2 2 2 2 2 - \n" +
               "- 2 2 2 2 2 - 2 2 2 2 2 2 2 - 2 2 2 2 2 - \n" +
               "- 2 2 2 2 2 - 2 2 2 2 2 2 2 - 2 2 2 2 2 - \n" +
               "- - - - - - - 2 2 2 2 2 2 2 - - - - - - - \n" +
               "2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 \n" +
               "2 2 2 2 2 2 2 2 2 2 0 2 2 2 2 2 2 2 2 2 2 \n" +
               "2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 \n" +
               "2 2 2 2 2 2 2 2 2 2 1 2 2 2 2 2 2 2 - 2 2 \n" +
               "2 2 2 1 0 2 2 2 2 2 2 2 2 2 2 2 2 2 - 2 2 \n" +
               "2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 - 2 2 \n" +
               "2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 \n" +
               "- - - - - - - 2 2 2 2 2 2 2 2 2 2 2 2 2 2 \n" +
               "- 2 2 2 2 2 - 2 2 2 2 2 2 2 2 2 2 2 2 2 2 \n" +
               "- 2 2 2 2 2 - 2 2 2 2 2 2 2 2 2 - - - - - \n" +
               "- 2 2 2 2 2 - 2 2 2 2 2 2 2 2 2 - 2 2 2 - \n" +
               "- 2 2 2 2 2 - 2 2 2 2 2 2 2 2 2 - 2 2 2 - \n" +
               "- 2 2 2 2 2 - 2 2 2 2 2 2 2 2 2 - 2 2 2 - \n" +
               "- - - - - - - 2 2 2 2 2 2 2 2 2 - - - - - \n" +
               "5 1 2 <-> 15 20 2\n" +
               "19 10 5 <-> 5 18 3\n" +
               "19 5 4 <-> 19 17 0\n" +
               "1 1 6 <-> 1 17 6";

        boardManager = new BoardManager(mapString, 1);

        evaluationManager = new EvaluationManager(boardManager.getBoard());
        // EVALUATION
        evaluationManager.evaluate(new InitialEvaluation());
        evaluationManager.evaluate(new SituationEvaluation());
        System.out.println(evaluationManager.calculateRating(1));

        moveManager = new MoveManager(boardManager.getBoard());

        Minimax minimax = new Minimax();
        TreeResult bestField = minimax.minimax(3, 1, new Board(boardManager.getBoard()));
        System.out.println(bestField);


        //System.out.println("Player score: " + evaluationManager.calculateRating(1));
       // System.out.println("Player score: " + evaluationManager.calculateRating(2));

        HashSet<BoardField> positions = boardManager.getCurrentPlayerPositions();
        //System.out.println(positions);

        boardManager.getBoard().print();
        Set<MoveField> validMoves = moveManager.calculateMoves(boardManager.getPlayerIdentifier(), positions);
        System.out.println("validMoves: " + validMoves);
        //System.out.println(moveManager.calculateMoves(boardManager.getPlayerIdentifier(), positions));
        //moveManager.move(new MoveField(boardManager.getBoard().get(17, 4)), 2, boardManager.getBoard());
       // boardManager.getBoard().print();

        //evaluationManager.printEvaluationMap(evaluationManager.getEvaluationMap());
        //System.out.println("--------------------------------------------------------------------------------");
        //evaluationManager.printEvaluationMap(evaluationManager.getEvaluationMap("InitialMap"));
        //System.out.println("--------------------------------------------------------------------------------");
        //evaluationManager.printEvaluationMap(evaluationManager.getEvaluationMap("SituationMap"));
        //BoardField boardField = (BoardField) boardManager.getPlayerPositions().get(1).toArray()[0];
        //System.out.println(boardManager.getBoard().get(9, 10).getCharacter());
        //System.out.println(boardManager.getBoard().get(1, 5).getNeighbour(2).getNeighbour(2));*/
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

    public static MoveManager getMoveManager() {
        return moveManager;
    }

    public static void setMoveManager(MoveManager moveManager) {
        Main.moveManager = moveManager;
    }
}
