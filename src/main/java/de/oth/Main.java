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

/*         String mapString = "3\n" +
                 "2\n" +
                 "0 0\n" +
                 "15 15\n" +
                 "0 0 0 0 0 - - - - - 0 0 0 0 0 \n" +
                 "0 0 0 0 0 - - - - - 0 0 0 0 0 \n" +
                 "0 0 b 0 0 - - - - - 0 0 i 0 0 \n" +
                 "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
                 "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
                 "- - - 0 0 0 i 0 0 0 0 0 - - - \n" +
                 "- - - 0 0 0 1 2 3 b 0 0 - - - \n" +
                 "- - - 0 0 0 2 3 1 0 0 0 - - - \n" +
                 "- - - 0 0 0 3 1 2 0 0 0 - - - \n" +
                 "- - - 0 0 0 0 0 0 i 0 0 - - - \n" +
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

        boardManager = new BoardManager(mapString, 1);
        boardEvaluator = new BoardEvaluator(boardManager.getBoard());
        System.out.println(boardEvaluator.getScore(2));
        boardEvaluator.printMap(boardEvaluator.getStaticScoreMap());

        moveHandler = new MoveHandler(boardManager);

        evaluationManager = new EvaluationManager(boardManager.getBoard());
        // EVALUATION
        evaluationManager.evaluate(new InitialEvaluation());
        evaluationManager.evaluate(new SituationEvaluation());
/*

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

        //boardEvaluator.printStatic();
        //long startTime = System.currentTimeMillis();
        //System.out.println("===========================================================");
        HashSet<BoardField> positions = boardManager.getBoard().getPositionsOf(2);
      /*  int[][] dynamicEnemyScoreMap = boardEvaluator.calculateSurroundingPlayer(positions);
        boardEvaluator.print(dynamicEnemyScoreMap);
        long duration = System.currentTimeMillis() - startTime;
        System.out.println("=== time: " + duration + "ms =============================================");
        startTime = System.currentTimeMillis();
        HashSet<BoardField> myPositions = boardManager.getBoard().getPositionsOf(1);
        int[][] dynamicScoreMap = boardEvaluator.calculateSurroundingPlayer(myPositions);
        boardEvaluator.print(dynamicScoreMap);
        duration = System.currentTimeMillis() - startTime;
        System.out.println("=== time: " + duration + "ms =============================================");
        startTime = System.currentTimeMillis();
        int[][] playerMaps = boardEvaluator.addMatrices(dynamicScoreMap, dynamicEnemyScoreMap);
        int[][] mergedMaps = boardEvaluator.addMatrices(boardEvaluator.getStaticEvaluation(), playerMaps);
        boardEvaluator.print(mergedMaps);
        //boardEvaluator.print(boardEvaluator.addMatrices(dynamicEnemyScoreMap, dynamicScoreMap));
        duration = System.currentTimeMillis() - startTime;
        System.out.println("=== time: " + duration + "ms === score: " + boardEvaluator.calculatePlayerScore(mergedMaps, myPositions) + " ===================");
        //System.out.println(stones);
        //System.out.println(stones.size());*/

        //BoardField random = BoardUtilities.getRandomStone(stones);
        //System.out.println("Random Field: " + random);
        //moveHandler.move(boardManager.getBoard().get(7, 7), boardManager.getPlayerIdentifier());

        //BoardField boardField = boardManager.getBoard().get(9, 9);
        //System.out.println(boardField);
/*
        int currentPlayerId = boardManager.getPlayerIdentifier();
        boardManager.getBoard().print();
        long startTime = System.currentTimeMillis();
        HashSet<BoardField> moves = moveHandler.getMoves(currentPlayerId, positions);
        System.out.println("Valid Moves (" + moves.size() + "): " + moves);
        long duration = System.currentTimeMillis() - startTime;
        System.out.println("getMoves(): " + duration + "ms");

        startTime = System.currentTimeMillis();
        List<WeightedMove> bestMoves = moveHandler.getBestMoves(currentPlayerId, positions);
        System.out.println("Best Moves (" + bestMoves.size() + "): " + bestMoves);
        System.out.println("Valid Moves (" + moves.size() + "): " + moves);
        duration = System.currentTimeMillis() - startTime;
        System.out.println("getBestMoves(): " + duration + "ms");

        boardManager.getBoard().print();

        // TODO: MINIMAX VERÄNDERT AUS IRGENDEINEM GRUND DIE VERLINKUNGEN WESHALB NICHT MEHR RICHTIG WEITER GEMACHT WERDEN KANN
        long startTime = System.currentTimeMillis();
        TreeResult minimax = moveHandler.minimax(3, boardManager.getPlayerIdentifier(), moveHandler);
        long duration = System.currentTimeMillis() - startTime;
        System.out.println("minimax: " + duration + "ms. " + minimax);

        //BoardField random = BoardUtilities.getRandomStone(moves);
        //BoardField move = boardManager.getBoard().get(19, 42);
        //move.getCharacterType().setServerByte(3);
        //System.out.println("PlayerPositions before move: " + boardManager.getBoard().getPositionsOf(currentPlayerId));
        moveHandler.move(minimax.getField(), boardManager.getPlayerIdentifier());

        //HashSet<BoardField> newMoves = moveHandler.getMoves(currentPlayerId, positions);
        //System.out.println("Valid Moves (" + newMoves.size() + "): " + newMoves);

        boardManager.getBoard().print();
        System.out.println("PlayerPositions after move: " + boardManager.getBoard().getPositionsOf(boardManager.getPlayerIdentifier()));

        //System.out.println("OverrideStoneCount: " + boardManager.getBoard().getOverrideStoneCount());
        //moveHandler.undoMove();
        //System.out.println("Move undo -> board: ");
        //System.out.println("PlayerPositions after move undo: " + boardManager.getBoard().getPositionsOf(currentPlayerId));
        //System.out.println("OverrideStoneCount: " + boardManager.getBoard().getOverrideStoneCount());

        minimax = moveHandler.minimax(3, 2, moveHandler);
        System.out.println("minimax: " + duration + "ms. " + minimax);
        moveHandler.move(minimax.getField(), 2);

        boardManager.getBoard().print();

        minimax = moveHandler.minimax(3, 3, moveHandler);
        System.out.println("minimax: " + duration + "ms. " + minimax);
        moveHandler.move(minimax.getField(), 3);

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

    public static BoardEvaluator getBoardEvaluator() {
        return boardEvaluator;
    }

    public static void setBoardEvaluator(BoardEvaluator boardEvaluator) {
        Main.boardEvaluator = boardEvaluator;
    }
}
