package de.oth;

import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.BoardManager;
import de.oth.board.EvaluationManager;
import de.oth.board.evaluation.InitialEvaluation;
import de.oth.board.evaluation.SituationEvaluation;
import de.oth.board.types.FieldProcessor;
import de.oth.board.types.FieldTrigger;
import de.oth.board.types.FieldTriggerResult;
import de.oth.board.types.InversionField;
import de.oth.manager.move.MoveHandler;
import de.oth.manager.move.Tree;
import de.oth.manager.move.TreeResult;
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

    /*    Client client = new Client();
        client.connect(IP, port);
        client.destroyYourEnemies();
        //*/




        // Code fürs lokale testen ohne server

        String mapString = "3\n" +
        "1\n" +
        "0 0\n" +
        "15 15\n" +
        "0 0 0 0 0 - - - - - 0 0 0 0 0 \n" +
        "0 0 0 0 0 - - - - - 0 0 0 0 0 \n" +
        "0 0 b 0 0 - - - - - 0 0 i 0 0 \n" +
        "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
        "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
        "- - - 0 0 0 0 0 0 0 0 0 - - - \n" +
        "- - - 0 0 0 1 2 3 0 0 0 - - - \n" +
        "- - - 0 0 0 c 3 1 0 0 0 - - - \n" +
        "- - - 0 0 0 3 1 2 0 0 0 - - - \n" +
        "- - - 0 0 0 0 0 0 b 0 0 - - - \n" +
        "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
        "0 0 x x 0 0 0 0 0 0 0 0 0 0 0 \n" +
        "0 0 c x 0 - - - - - 0 0 b 0 0 \n" +
        "0 0 0 0 0 - - - - - 0 0 0 0 0 \n" +
        "0 0 0 0 0 - - - - - 0 0 0 0 0 \n" +
        "0 0 7 <-> 14 14 3\n" +
        "14 0 1 <-> 0 14 5\n" +
        "4 11 3 <-> 10 11 5\n" +
        "4 3 1 <-> 10 3 7\n" +
        "11 10 1 <-> 11 4 3\n" +
        "3 10 7 <-> 3 4 5";

        boardManager = new BoardManager(mapString, 3);
        moveHandler = new MoveHandler(boardManager);

        evaluationManager = new EvaluationManager(boardManager.getBoard());
        // EVALUATION
        evaluationManager.evaluate(new InitialEvaluation());
        evaluationManager.evaluate(new SituationEvaluation());

        //System.out.println("Board before inversion");
        //boardManager.getBoard().print();

        // INVERT BOARD
        ///FieldTrigger trigger = FieldProcessor.getTrigger('i');
        //FieldTriggerResult triggerResult = trigger.execute(boardManager, boardManager.getPlayerIdentifier());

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
        moveHandler.move(boardManager.getBoard().get(7, 6), currentPlayerId);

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
