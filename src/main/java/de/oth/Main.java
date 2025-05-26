package de.oth;

import de.oth.board.*;
import de.oth.move.ArtificialIntelligence;
import de.oth.move.MoveHandler;
import de.oth.networking.Client;
import de.oth.utils.BoardUtilities;

import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.ConsoleHandler;

import java.util.HashSet;

public class Main {

    public static void main(String[] args) throws InterruptedException {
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

        Client client = new Client(moveSorting, alphaBetaEnabled);
        client.connect(IP, port);
        client.listening();
        //*/
       /* String mapString = "2\n" +
                "10\n" +
                "0 0\n" +
                "9 11\n" +
                "- - - - - - - - - - -\n" +
                "- - 0 0 1 - - - 0 0 0\n" +
                "- - 0 1 1 - - - 0 0 0\n" +
                "- - 1 1 1 - - - 0 0 0\n" +
                "- - - - - - - - - - -\n" +
                "- - 1 - - - - - - - 2 \n" +
                "- - 1 1 2 - - - 2 2 2\n" +
                "- - 1 1 1 1 1 1 1 1 1\n" +
                "- - - - 2 2 2 2 2 - -\n" +
                "4 1 2 <-> 8 1 6\n" +
                "4 2 2 <-> 8 2 6\n" +
                "4 3 2 <-> 8 3 6\n" +
                "3 3 4 <-> 9 3 4\n" +
                "3 1 0 <-> 9 1 0";

        BoardManager boardManager = new BoardManager(mapString, 1);
        MoveHandler moveHandler = new MoveHandler(boardManager);
        BoardEvaluator boardEvaluator = new BoardEvaluator(boardManager.getBoard());

        Player player = boardManager.getBoard().getPlayer(boardManager.getPlayerPlayingAs());

        HashSet<BoardField> allValidMoves = moveHandler.getAllMoves(player);


        long startTime = System.nanoTime();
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
