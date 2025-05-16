package de.oth;

import de.oth.board.BoardEvaluator;
import de.oth.board.BoardField;
import de.oth.board.BoardManager;
import de.oth.board.Player;
import de.oth.move.MoveHandler;
import de.oth.networking.Client;

import java.util.HashSet;

public class Main {

    public static void main(String[] args) throws InterruptedException {
        // handle command line arguments
        String IP = "localhost";
        int port = 7777;
        boolean moveSorting = true;
        boolean quietMode = false;
        boolean alphaBetaEnabled = true;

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
                            quietMode = true;
                            break;
                        default:
                            System.out.println("Not a valid parameter!");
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
       /* String mapString = "4\n" +
                "1\n" +
                "0 0\n" +
                "33 33\n" +
                "0 0 0 0 0 0 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 2 0 0 2 0 0 0\n" +
                "0 0 0 0 0 0 0 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 2 4 4 4 4 4 4 0 0 0\n" +
                "1 1 1 1 1 1 1 4 4 4 2 4 1 1 1 4 2 4 4 1 1 1 2 2 4 4 2 2 0 0 0 0 0\n" +
                "1 1 1 1 1 1 1 4 4 4 4 2 4 2 1 2 4 1 4 4 2 2 2 2 4 4 2 0 0 b 0 0 0\n" +
                "0 0 0 0 - - - 4 4 4 4 4 2 4 2 2 2 4 2 4 4 1 2 2 4 4 - - - 0 0 0 0\n" +
                "3 0 0 0 - - - 4 4 2 4 2 4 2 2 2 2 2 4 1 4 4 1 2 4 4 - - - 0 0 0 0\n" +
                "2 3 0 0 - - - 4 2 4 4 4 4 4 4 4 2 1 2 4 2 4 4 2 4 4 - - - 0 0 0 4\n" +
                "0 2 3 0 0 4 0 4 0 2 4 4 4 4 4 2 4 1 1 1 4 1 4 4 4 4 0 0 0 0 0 4 0\n" +
                "2 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 2 4 4 4 4 4 4 4 4 4 0 0 0 0 4 0 0\n" +
                "0 2 0 2 2 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 2 4 4 4 4 4 4 4 4 4 4 4 4\n" +
                "0 0 2 0 2 4 0 2 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 0 0 0 0 4 0 0 0 0\n" +
                "0 0 0 2 0 4 3 0 4 4 4 4 2 2 2 2 2 2 4 2 2 4 2 0 4 0 0 4 2 0 0 0 0\n" +
                "4 2 1 0 2 4 4 2 4 2 4 4 4 2 2 2 2 2 2 4 4 2 0 1 0 0 4 2 2 0 0 0 4\n" +
                "0 2 4 0 4 4 2 4 2 2 4 2 4 2 - - - - - - 4 2 0 0 0 4 2 0 2 0 0 4 0\n" +
                "1 4 4 4 4 4 4 2 4 2 4 4 2 2 - - - - - - 4 4 0 4 4 4 0 0 2 0 4 0 4\n" +
                "4 4 4 2 4 4 4 2 4 2 4 2 2 2 - - - - - - 4 4 4 4 2 4 4 2 2 2 0 4 0\n" +
                "4 4 4 2 4 4 4 4 4 2 4 2 2 2 - - - - - - 4 4 4 4 2 4 2 4 2 0 4 0 2 \n" +
                "4 4 4 2 2 4 4 4 4 2 4 2 4 2 - - - - - - 4 2 2 4 2 4 2 2 2 4 0 2 0\n" +
                "4 2 4 4 2 4 4 4 4 2 2 4 4 3 - - - - - - 4 2 4 2 2 2 4 4 4 4 4 4 0 \n" +
                "4 2 2 4 2 4 2 4 4 4 2 2 4 4 2 2 2 2 2 4 2 2 2 4 2 4 4 4 2 4 4 4 0\n" +
                "4 2 2 2 4 2 4 4 4 4 4 2 2 2 4 2 2 2 4 2 4 2 2 2 2 2 4 4 2 4 2 4 2\n" +
                "4 2 4 2 2 4 2 4 4 4 4 4 4 2 4 4 2 4 2 3 2 4 4 4 2 4 4 4 2 4 2 4 2\n" +
                "4 2 4 4 2 2 4 4 3 4 4 4 2 4 2 4 4 2 4 2 4 2 2 4 2 4 4 3 2 4 4 4 2\n" +
                "4 2 4 4 2 2 4 4 4 3 4 4 4 2 4 4 2 4 2 3 2 4 4 2 2 2 2 4 2 4 2 4 2\n" +
                "4 2 4 2 3 2 2 4 2 4 3 2 4 3 4 2 2 2 4 3 3 4 2 3 2 3 2 3 2 4 2 4 2\n" +
                "4 2 2 4 2 2 2 2 4 2 4 2 4 4 2 4 2 2 4 4 4 2 4 2 2 2 2 2 2 4 2 4 2\n" +
                "4 2 4 4 - - - 2 4 4 2 4 4 2 4 2 2 2 2 4 2 2 2 4 2 2 - - - 4 4 4 2\n" +
                "4 4 4 4 - - - 4 2 4 4 4 2 3 2 4 4 4 2 2 4 4 4 2 2 2 - - - 4 0 4 2\n" +
                "4 2 4 4 - - - 4 4 2 4 2 2 2 3 4 4 4 2 2 2 4 4 2 2 2 - - - 4 0 0 2\n" +
                "4 4 2 4 2 4 3 4 4 4 2 4 2 3 4 4 4 2 4 4 4 2 4 4 2 4 4 4 2 4 4 4 2\n" +
                "4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 2 \n" +
                "4 2 2 2 2 2 2 2 2 4 2 2 2 4 4 2 4 4 4 2 4 2 4 2 2 4 2 4 4 4 4 2 2 \n" +
                "4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 4 2 2 ";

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
    }
}
