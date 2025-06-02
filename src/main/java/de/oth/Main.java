package de.oth;

import de.oth.board.*;
import de.oth.game.AlgorithmSettings;
import de.oth.game.engine.IterativeDeepening;
import de.oth.move.CachedMoveHandler;
import de.oth.move.MoveHandler;
import de.oth.networking.Client;

import java.util.HashSet;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.ConsoleHandler;

public class Main {

    /*
     * -h = help
     * -i = host/ip
     * -p = port
     *
     * -n = disables move sorting
     * -ab = disables alpha-beta pruning
     *
     * -q = quite mode/no console outputs
     */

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
        String mapString = "8\n" +
                "10\n" +
                "0 2\n" +
                "20 20\n" +
                "2 2 2 2 4 - 1 1 1 1 1 8 7 2 - 4 4 4 4 4 \n" +
                "1 1 1 1 4 4 3 3 7 1 7 3 3 3 4 4 4 4 4 4 \n" +
                "1 1 8 8 4 8 4 8 8 8 8 8 8 4 7 4 7 4 4 4 \n" +
                "1 1 8 8 4 1 7 4 - - - - 4 8 5 4 1 4 4 4 \n" +
                "1 1 1 8 4 8 4 8 5 7 8 4 8 5 8 4 8 8 4 4 \n" +
                "- 1 8 1 8 8 8 8 5 4 4 5 5 8 5 4 8 8 4 -\n" +
                "1 3 4 7 4 8 8 8 5 7 5 5 5 7 5 4 8 8 4 2 \n" +
                "1 3 8 8 8 8 8 8 5 5 8 4 8 8 8 8 8 8 4 8 \n" +
                "1 3 8 - 5 5 5 5 5 5 7 7 4 8 5 7 - 8 8 8\n" +
                "2 3 8 - 7 8 7 5 5 5 7 7 8 4 7 7 - 8 8 8\n" +
                "2 3 8 - 8 7 5 8 5 7 5 8 8 7 4 7 - 8 8 5 \n" +
                "2 3 8 - 4 5 7 8 5 5 8 5 8 5 7 4 - 8 8 5\n" +
                "2 6 8 4 4 7 5 8 5 5 5 8 5 7 8 4 4 8 8 4 \n" +
                "2 7 4 8 8 8 7 8 5 5 8 5 7 5 8 4 8 4 8 2 \n" +
                "- 4 8 6 4 7 7 8 5 5 5 7 8 8 5 4 3 4 4 -\n" +
                "4 7 8 8 4 8 7 8 5 5 7 8 8 5 8 4 8 2 8 4 \n" +
                "4 4 8 2 4 6 8 8 - - - - 8 5 3 4 4 8 4 4 \n" +
                "4 7 4 7 4 7 4 8 8 8 8 8 8 8 8 4 8 4 8 4 \n" +
                "4 4 3 4 4 4 3 6 8 6 6 6 3 6 4 4 4 4 4 4 \n" +
                "4 4 4 4 4 - 2 3 3 3 3 3 6 5 - 4 4 4 4 4\n" +
                "4 8 6 <-> 15 8 2\n" +
                "4 9 6 <-> 15 9 2\n" +
                "4 10 6 <-> 15 10 2\n" +
                "4 11 6 <-> 15 11 2\n" +
                "4 8 5 <-> 15 9 1\n" +
                "4 9 5 <-> 15 10 1\n" +
                "4 10 5 <-> 15 11 1\n" +
                "4 9 7 <-> 15 8 3\n" +
                "4 10 7 <-> 15 9 3\n" +
                "11 4 7 <-> 15 10 3 \n" +
                "8 4 0 <-> 8 15 4\n" +
                "9 4 0 <-> 9 15 4\n" +
                "10 4 0 <-> 10 15 4\n" +
                "11 4 0 <-> 11 15 4\n" +
                "8 4 1 <-> 9 15 5\n" +
                "9 4 1 <-> 10 15 5\n" +
                "10 4 1 <-> 11 15 5\n" +
                "9 4 7 <-> 8 15 3\n" +
                "10 4 7 <-> 9 15 3";

        Board board = new Board(mapString);
        board.setPlayerPlayingAsId(7);

        CachedMoveHandler moveHandler = new CachedMoveHandler(board);
        ImprovedBoardEvaluator boardEvaluator = new ImprovedBoardEvaluator(board);

        HashSet<BoardField> overrideMoves = moveHandler.getMoves(board.getPlayerPlayingAs());
        System.out.println(overrideMoves);
        System.out.println(overrideMoves.size());

        System.out.println(boardEvaluator.getScore(board.getPlayerPlayingAs(), board));


       /* board.print();
        long startTime = System.currentTimeMillis();

        IterativeDeepening iterativeDeepening = new IterativeDeepening(moveHandler, boardEvaluator,
                new AlgorithmSettings());

        long timeLimit = 200;
        BoardField bestField = iterativeDeepening.get(timeLimit);

        logger.info("" + (System.currentTimeMillis() - startTime));
        logger.info("" + bestField);


        /*BoardField bestMove = iterativeDeepening.get(timeLimit);
        long timeLeft = timeLimit - (System.currentTimeMillis() - startTime);
        logger.info("Best move: " + bestMove + ", time left: " + timeLeft + "ms");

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
