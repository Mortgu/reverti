package de.oth;

import de.oth.board.*;
import de.oth.game.ArtificialIntelligence;
import de.oth.game.engine.BombEngine;
import de.oth.game.engine.IterativeDeepening;
import de.oth.move.CachedMoveHandler;
import de.oth.move.MoveHandler;
import de.oth.networking.Client;

import java.util.HashSet;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.ConsoleHandler;

public class Main {

    public static void main(String[] args) {
        // handle command line arguments
        String IP = "localhost";
        int port = 7777;
        boolean moveSorting = true;
        boolean alphaBetaEnabled = true;

        // LOGGER CONFIG START
        Logger logger = Logger.getLogger("Bob");
        System.setProperty("java.util.logging.SimpleFormatter.format", "|%1$tT| %5$s%n");
        logger.setUseParentHandlers(false);
        logger.setLevel(Level.FINE);
        ConsoleHandler consoleHandler = new ConsoleHandler();
        consoleHandler.setLevel(Level.FINE);
        logger.addHandler(consoleHandler);
        // LOGGER CONFIG END

        if (args.length > 0) {
            for (int i = 0; i < args.length; i++) {
                String currentArg = args[i];
                if (currentArg.startsWith("-")) {
                    switch (currentArg) {
                        case "-h":
                            printHelp();
                            return;
                        case "-i":
                            IP = args[i + 1];
                            break;
                        case "-p":
                            port = Integer.parseInt(args[i + 1]);
                            break;
                        case "-n":
                            moveSorting = false;
                            break;
                        case "-ab":
                            alphaBetaEnabled = false;
                            break;
                        case "-q":
                            logger.setLevel(Level.OFF);
                            consoleHandler.setLevel(Level.OFF);
                            break;
                        default:
                            logger.info("Not a valid parameter!");
                            printHelp();
                            break;
                    }
                }
            }
        }

        /*Client client = new Client(moveSorting, alphaBetaEnabled);
        client.connect(IP, port);
        client.listening();
        //*/
        String mapString = "2\n" +
                "2\n" +
                "0 0\n" +
                "15 15\n" +
                "2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 \n" +
                "2 2 1 2 2 2 2 2 1 2 2 1 2 2 2 \n" +
                "2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 \n" +
                "2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 \n" +
                "2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 \n" +
                "2 2 2 2 2 2 2 2 2 2 2 1 2 2 2 \n" +
                "2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 \n" +
                "1 2 2 2 1 2 2 2 2 2 2 2 2 2 2 \n" +
                "2 2 2 2 2 2 2 2 1 2 2 2 2 2 2 \n" +
                "1 2 2 2 2 2 2 2 2 2 2 2 2 2 2 \n" +
                "2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 \n" +
                "1 2 2 2 2 2 2 2 2 2 2 2 2 2 2 \n" +
                "2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 \n" +
                "2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 \n" +
                "2 2 2 2 2 2 2 2 2 2 2 2 2 2 2\n" +
                "0 0 0 <-> 0 14 4\n" +
                "1 0 0 <-> 1 14 4\n" +
                "2 0 0 <-> 2 14 4\n" +
                "3 0 0 <-> 3 14 4\n" +
                "4 0 0 <-> 4 14 4\n" +
                "5 0 0 <-> 5 14 4\n" +
                "6 0 0 <-> 6 14 4\n" +
                "7 0 0 <-> 7 14 4\n" +
                "8 0 0 <-> 8 14 4\n" +
                "9 0 0 <-> 9 14 4\n" +
                "10 0 0 <-> 10 14 4\n" +
                "11 0 0 <-> 11 14 4\n" +
                "12 0 0 <-> 12 14 4\n" +
                "13 0 0 <-> 13 14 4\n" +
                "14 0 0 <-> 14 14 4\n" +
                "0 0 6 <-> 14 0 2\n" +
                "0 1 6 <-> 14 1 2\n" +
                "0 2 6 <-> 14 2 2\n" +
                "0 3 6 <-> 14 3 2\n" +
                "0 4 6 <-> 14 4 2\n" +
                "0 5 6 <-> 14 5 2\n" +
                "0 6 6 <-> 14 6 2\n" +
                "0 7 6 <-> 14 7 2\n" +
                "0 8 6 <-> 14 8 2\n" +
                "0 9 6 <-> 14 9 2\n" +
                "0 10 6 <-> 14 10 2\n" +
                "0 11 6 <-> 14 11 2\n" +
                "0 12 6 <-> 14 12 2\n" +
                "0 13 6 <-> 14 13 2\n" +
                "0 14 6 <-> 14 14 2";

        Board board = new Board(mapString);
        board.setPlayerPlayingAsId(2);

        MoveHandler moveHandler = new CachedMoveHandler(board);
        ImprovedBoardEvaluator boardEvaluator = new ImprovedBoardEvaluator(board);
        boardEvaluator.initialize();
        long startTime = System.currentTimeMillis();

        logger.info("" + moveHandler.getMoves(board.getPlayerPlayingAs()));
        logger.info("" + moveHandler.getMoves(board.getPlayerPlayingAs()).size());
        IterativeDeepening iterativeDeepening = new IterativeDeepening(moveHandler, boardEvaluator);
        ArtificialIntelligence artificialIntelligence = new ArtificialIntelligence(iterativeDeepening);

        long timeLimit = 2000;

        logger.info("timeLimit for next move " + timeLimit);

        //HashSet<BoardField> overrideMoves = moveHandler.getMoves(board.getPlayerPlayingAs());
        //System.out.println(overrideMoves);

        BoardField bestMove = artificialIntelligence.iterativeDeepening(timeLimit);
        long timeLeft = timeLimit - (System.currentTimeMillis() - startTime);
        logger.info("Best move: " + bestMove + ", time left: " + timeLeft + "ms");


        testMoveHandlerPerformance(board);

        /*BombEngine bombEngine = new BombEngine(board);
        artificialIntelligence.switchEngine(bombEngine);
        startTime = System.currentTimeMillis();
        BoardField bestBomb = artificialIntelligence.bomb(500);
        logger.info("calculation took: " + (System.currentTimeMillis() - startTime) + "ms");
        logger.info("result: " + bestBomb);

        moveHandler.throwBomb(board.getBombStrength(), bestBomb);

        board.print();

        /*BoardField move = boardManager.getBoard().get(1, 1);
        moveHandler.move(move, player, move.getFieldProcessor().getMessageContent());

        logger.info("" + boardEvaluator.getScore(player.getId()));
        boardManager.getBoard().print();

        moveHandler.undoMove();

        move = boardManager.getBoard().get(4, 5);
        moveHandler.move(move, player, move.getFieldProcessor().getMessageContent());

        logger.info("" + boardEvaluator.getScore(player.getId()));
        boardManager.getBoard().print();

        moveHandler.undoMove();

        logger.info("" + boardEvaluator.getScore(player.getId()));
        boardManager.getBoard().print();

        /*long startTime = System.nanoTime();
        System.out.println("all moves (" + allValidMoves.size() + "): " + allValidMoves);
        System.out.println("took: " + (System.nanoTime() - startTime) / 1_000_000.0);

        startTime = System.nanoTime();
        HashSet<BoardField> validMoves = moveHandler.getMoves(player);
        System.out.println("normal moves (" + validMoves.size() + "): " + validMoves);
        System.out.println("took: " + (System.nanoTime() - startTime) / 1_000_000.0);

        startTime = System.nanoTime();
        HashSet<BoardField> validOverrideMoves = moveHandler.getOverrideMoves(player);
        System.out.println("Override moves (" + validOverrideMoves.size() + "): " + validOverrideMoves);
        System.out.println("took: " + (System.nanoTime() - startTime) / 1_000_000.0);
        //*/
    }

    // Testfunktion erstellen
    public static void testMoveHandlerPerformance(Board board) {
        // Standard MoveHandler
        MoveHandler standardHandler = new MoveHandler(board);
        // Cached MoveHandler
        MoveHandler cachedHandler = new CachedMoveHandler(board);

        Player player = board.getPlayerPlayingAs();
        int iterations = 100; // Anzahl der Wiederholungen für bessere Genauigkeit

        // Standard MoveHandler testen
        long startTimeStandard = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            HashSet<BoardField> moves = standardHandler.getMoves(player);
        }
        long endTimeStandard = System.nanoTime();
        double standardTime = (endTimeStandard - startTimeStandard) / 1_000_000.0;

        // Cached MoveHandler testen
        long startTimeCached = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            HashSet<BoardField> moves = cachedHandler.getMoves(player);
        }
        long endTimeCached = System.nanoTime();
        double cachedTime = (endTimeCached - startTimeCached) / 1_000_000.0;

        System.out.println("Standard MoveHandler: " + standardTime + " ms");
        System.out.println("Cached MoveHandler: " + cachedTime + " ms");
        System.out.println("Speedup: " + (standardTime / cachedTime) + "x");
    }

    public static void printHelp() {
        System.out.println("--- Available parameters ---\n");
        System.out.println("-i\tThe IP address of the server that the client connects to (default: localhost)");
        System.out.println("-p\tThe port of the server that the client connects to (default: 7777)");
        System.out.println("-q\tSupress ALL console outputs to improve performance (default: false)");
        System.out.println("-ab\tDisable alpha beta pruning in minimax (default: false)");
        System.out.println("-n\tDisable move sorting in minimax (default: false)");
        System.out.println("-h\tShow this help message");
    }
}
