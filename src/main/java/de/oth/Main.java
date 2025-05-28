package de.oth;

import de.oth.board.Board;
import de.oth.board.BoardEvaluator;
import de.oth.board.BoardField;
import de.oth.game.ArtificialIntelligence;
import de.oth.game.engine.BombEngine;
import de.oth.game.engine.IterativeDeepening;
import de.oth.move.MoveHandler;
import de.oth.networking.Client;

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
                "0\n" +
                "1 4\n" +
                "11 13\n" +
                "- - - - - - - - - - - - - \n" +
                "- 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
                "- 2 0 0 0 0 0 0 0 0 0 0 0 \n" +
                "- 2 0 0 0 0 0 0 0 0 0 0 0 \n" +
                "- 1 2 2 2 2 0 0 0 0 0 0 0 \n" +
                "- 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
                "- 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
                "- 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
                "- 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
                "- 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
                "- 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
                "4 1 0 <-> 12 1 0\n" +
                "12 1 2 <-> 12 8 2\n";

        Board board = new Board(mapString);
        board.setPlayerPlayingAsId(1);

        MoveHandler moveHandler = new MoveHandler(board);
        BoardEvaluator boardEvaluator = new BoardEvaluator(board);
        //boardEvaluator.initialize();

        IterativeDeepening iterativeDeepening = new IterativeDeepening(moveHandler, boardEvaluator);
        ArtificialIntelligence artificialIntelligence = new ArtificialIntelligence(iterativeDeepening)
                .setPruningEnabled(true).setMoveSortingEnabled(true);

        long startTime = System.currentTimeMillis();
        BoardField bestMove = artificialIntelligence.iterativeDeepening(500);
        logger.info("Best move: " + bestMove + ", time left: " + (System.currentTimeMillis() - startTime) + "ms");

        BombEngine bombEngine = new BombEngine();
        artificialIntelligence.switchEngine(bombEngine);
        startTime = System.currentTimeMillis();
        BoardField bestBomb = artificialIntelligence.bomb(5000);
        System.out.println("duration: " + (System.currentTimeMillis() - startTime) + "ms");

        logger.info("" + bestBomb);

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
