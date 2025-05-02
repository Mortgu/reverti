package de.oth;

import de.oth.board.BoardField;
import de.oth.board.BoardManager;
import de.oth.board.evaluation.EvaluationManager;
import de.oth.board.evaluation.methods.InitialEvaluation;
import de.oth.board.evaluation.methods.SituationEvaluation;
import de.oth.move.MoveHandler;
import de.oth.networking.Client;
import de.oth.utils.ArgumentUtilities;
import de.oth.utils.BoardUtilities;

import java.util.*;

public class Main {

    // Key = argument id (-p, -h, ...), Value = value
    private static HashMap<String, String> arguments;

    public static BoardManager boardManager;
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

  /*      String mapString = "4\n" +
                "0\n" +
                "1 0\n" +
                "21 44\n" +
                "- - 4 0 0 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 - -  \n" +
                "- 2 0 0 0 0 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 1 -  \n" +
                "0 0 0 0 0 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 1 1 1 1 1  \n" +
                "0 0 0 0 0 0 0 0 0 - - - - 2 3 1 2 4 4 3 3 2 3 4 1 4 3 1 4 4 4 4 - - - - - 4 2 2 2 2 1 1  \n" +
                "0 0 0 0 0 0 0 - - 0 0 0 2 - - 2 4 3 3 4 4 3 3 3 2 3 1 4 3 4 - - 4 4 1 1 4 - - 2 3 2 0 1  \n" +
                "0 0 0 0 0 0 - 0 0 0 0 0 0 0 2 - 3 3 1 4 4 4 3 2 3 1 4 1 4 - 3 1 4 1 4 4 1 4 3 - 2 2 1 0  \n" +
                "0 0 0 0 0 - 0 0 - - 0 0 0 2 - - - 3 4 1 4 4 4 3 1 4 3 1 - 4 3 1 1 1 4 4 1 3 4 3 - 2 0 0  \n" +
                "0 0 0 0 - 0 0 - 0 0 - 0 2 - 0 0 - - 3 4 1 4 4 4 3 4 4 1 - 4 3 1 3 4 1 1 4 4 3 4 - 0 0 0  \n" +
                "0 0 0 0 - 0 - 0 0 1 0 - - 0 0 0 0 - 4 3 4 1 4 4 4 4 4 - 1 4 3 1 4 3 4 3 4 4 - - 4 0 0 0  \n" +
                "0 0 0 - - 0 - 0 1 i 0 - - 0 0 0 b - 4 1 3 4 1 4 4 4 4 - 4 1 4 1 1 4 3 - - - 4 0 3 4 0 0  \n" +
                "0 0 0 - 0 0 - 0 0 0 b - - 0 0 b 0 - - 1 1 3 4 1 4 4 4 - 1 4 1 4 - - - 3 0 0 0 3 c 0 b 0  \n" +
                "0 0 0 - 0 0 0 - 0 0 - 0 0 - 0 0 - 0 - 1 1 1 3 4 1 4 4 - 4 1 4 1 4 1 1 - - - 3 0 4 0 0 0  \n" +
                "0 0 0 - 0 0 0 0 - - 0 0 0 0 - - 1 0 - 1 1 1 3 3 4 1 3 - 2 2 2 4 4 4 4 4 4 3 - - - 4 0 0  \n" +
                "0 0 0 - 0 0 0 0 0 0 0 3 0 0 0 1 0 0 - 1 1 1 3 3 3 4 1 2 - 3 3 3 3 3 3 3 3 4 3 3 - 0 0 0  \n" +
                "0 0 0 - 0 0 0 0 0 0 3 3 0 1 1 3 3 1 - 1 1 3 3 4 3 3 4 1 - 3 3 3 3 3 3 2 3 4 4 2 - 0 0 0  \n" +
                "0 0 0 - 0 0 0 0 - 3 3 3 0 - 0 3 0 3 - 1 3 1 4 3 3 1 3 4 1 - 1 3 3 3 2 2 2 2 4 - 2 0 0 0  \n" +
                "0 0 0 0 - 0 1 - 0 - 0 0 - 0 - 1 3 - 3 3 1 4 1 3 1 1 2 3 4 1 - - 3 2 2 2 1 - - 4 0 2 0 0  \n" +
                "0 0 0 0 0 - - 1 0 0 - - 3 0 1 - - 3 3 3 3 3 3 3 1 1 3 3 1 3 3 3 - - - - - 1 0 0 0 0 0 0  \n" +
                "1 1 1 1 1 1 3 3 1 1 1 3 3 1 3 3 1 3 3 1 3 1 1 1 1 1 1 1 1 1 3 1 1 1 1 1 1 1 1 1 1 1 1 1  \n" +
                "- 1 1 1 1 1 1 1 1 1 1 1 1 1 3 3 3 3 3 3 3 3 3 3 3 3 3 3 3 3 3 3 3 3 3 3 1 1 0 1 1 2 c -  \n" +
                "- - 0 0 0 0 0 0 0 0 0 0 0 0 3 3 3 3 3 3 3 3 3 3 3 3 3 3 3 3 3 3 3 3 3 3 3 1 1 0 4 0 - -\n" +
                "6 11 0 <-> 2 20 6\n" +
                "9 8 1 <-> 43 2 0\n" +
                "14 8 7 <-> 43 18 4\n" +
                "38 14 3 <-> 2 0 6";

        boardManager = new BoardManager(mapString, 4);
        moveHandler = new MoveHandler(boardManager);

        evaluationManager = new EvaluationManager(boardManager.getBoard());
        // EVALUATION
        evaluationManager.evaluate(new InitialEvaluation());
        evaluationManager.evaluate(new SituationEvaluation());


        //System.out.println("Board before inversion");
        //boardManager.getBoard().print();

        // INVERT BOARD
        ///FieldTrigger trigger = FieldProcessor.getTrigger('i');
        //FieldTriggerSnapshot triggerSnapshot = trigger.execute(boardManager, boardManager.getPlayerIdentifier());

        //System.out.println("Board after inversion");
        //boardManager.getBoard().print();

        // UNDO INVERSION
        //triggerResult.getSnapshot().getFields().forEach((previousOwner, fields) -> {
        //    fields.forEach(field -> {
        //        boardManager.getBoard().set(field);
        //    });
        //});

        //System.out.println("Board after undo!");
        //boardManager.getBoard().print();
 
        //FieldProcessor processor = FieldProcessor.getProcessor(boardManager.getBoard().get(7, 7).getCharacter());

        //System.out.println(processor);
        //Minimax minimax = new Minimax();
        //Board copyBoard = new Board(boardManager.getBoard());
        //TreeResult bestField = minimax.minimax(3, 1, copyBoard, boardManager);
        //System.out.println(bestField);

        //System.out.println("(9,8)=" + boardManager.getBoard().get(8, 9).getNeighbour(1));
        //System.out.println("(9,8)=" + boardManager.getBoard().get(8, 9).getNeighbour(5).getNeighbour(5).getNeighbour(5).getCharacterType());
        //System.out.println("(43,18)=" + boardManager.getBoard().get(18, 43).getNeighbour(4));
        //System.out.println("(6,11)=" + boardManager.getBoard().get(11, 6).getNeighbour(1).getNeighbour(1).getNeighbour(1).getNeighbour(1));

        HashSet<BoardField> positions = boardManager.getCurrentPlayerPositions();
        HashSet<BoardField> stones = moveHandler.getMoves(boardManager.getPlayerIdentifier(), positions);
        //System.out.println(stones);
        //System.out.println(stones.size());

        //BoardField random = BoardUtilities.getRandomStone(stones);
        //System.out.println("Random Field: " + random);
        //moveHandler.move(random, boardManager.getPlayerIdentifier());

        //BoardField boardField = boardManager.getBoard().get(9, 9);
        //System.out.println(boardField);

        int currentPlayerId = boardManager.getPlayerIdentifier();
        boardManager.getBoard().print();
        HashSet<BoardField> moves = moveHandler.getMoves(currentPlayerId, positions);
        System.out.println("Valid Moves (" + moves.size() + "): " + moves);
        System.out.println("positions (" + positions.size() + "): " + positions);


        // TODO: MINIMAX VERÄNDERT AUS IRGENDEINEM GRUND DIE VERLINKUNGEN WESHALB NICHT MEHR RICHTIG WEITER GEMACHT WERDEN KANN
        //long startTime = System.currentTimeMillis();
        //TreeResult bestMove = Tree.minimax(2, currentPlayerId, moveHandler);
        //long duration = System.currentTimeMillis() - startTime;
        //System.out.println(bestMove + ", " + Tree.getNodeCount() + " operations in " + duration + "ms");

        BoardField random = BoardUtilities.getRandomStone(moves);
        //BoardField move = boardManager.getBoard().get(19, 42);
        //move.getCharacterType().setServerByte(3);
        System.out.println("PlayerPositions before move: " + boardManager.getBoard().getPositionsOf(currentPlayerId));
        BoardField move = boardManager.getBoard().get(10, 40);
        move.getCharacterType().setServerByte(3);
        moveHandler.move(move, currentPlayerId);

        BoardField move2 = boardManager.getBoard().get(19, 42);
        move2.getCharacterType().setServerByte(2);
        moveHandler.move(move, 1);

        //HashSet<BoardField> newMoves = moveHandler.getMoves(currentPlayerId, positions);
        //System.out.println("Valid Moves (" + newMoves.size() + "): " + newMoves);

        boardManager.getBoard().print();
        //System.out.println("PlayerPositions after move: " + boardManager.getBoard().getPositionsOf(currentPlayerId));

        //System.out.println("OverrideStoneCount: " + boardManager.getBoard().getOverrideStoneCount());
        moveHandler.undoMove();
        System.out.println("Move undo -> board: ");
        System.out.println("PlayerPositions after move undo: " + boardManager.getBoard().getPositionsOf(currentPlayerId));
        System.out.println("OverrideStoneCount: " + boardManager.getBoard().getOverrideStoneCount());

        boardManager.getBoard().print();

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

    public static MoveHandler getMoveHandler() {
        return moveHandler;
    }

    public static void setMoveHandler(MoveHandler moveHandler) {
        Main.moveHandler = moveHandler;
    }
}
