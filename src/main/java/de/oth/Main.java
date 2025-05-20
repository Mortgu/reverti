package de.oth;

import de.oth.board.*;
import de.oth.move.DeepeningTree;
import de.oth.move.MoveHandler;
import de.oth.move.Tree2;
import de.oth.networking.Client;
import de.oth.utils.BoardUtilities;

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
     /*   String mapString = "4\n" +
                "0\n" +
                "0 0\n" +
                "33 33\n" +
                "0 0 0 0 0 0 0 0 0 0 0 0 2 2 0 2 2 2 2 2 0 0 0 0 0 2 0 0 0 0 0 0 0\n" +
                "0 0 0 0 0 0 0 0 0 0 0 0 0 2 1 1 1 1 2 0 0 0 0 1 2 4 0 0 0 0 0 0 0\n" +
                "0 0 0 0 0 0 0 0 0 0 0 0 0 0 2 1 2 2 1 0 0 1 1 1 4 0 0 0 0 0 0 0 0\n" +
                "0 0 0 b 0 0 0 0 0 0 0 0 0 0 1 2 2 1 1 1 1 1 1 4 0 1 0 0 0 b 0 0 0\n" +
                "0 0 0 0 - - - 0 0 0 0 0 1 1 1 2 2 1 1 1 1 1 4 1 1 0 - - - 0 0 0 0\n" +
                "0 0 0 0 - - - 0 0 0 0 0 0 1 2 2 1 1 2 2 1 4 1 1 1 2 - - - 0 0 0 0\n" +
                "0 0 0 0 - - - 0 0 0 0 0 0 1 1 1 2 2 2 2 4 1 2 1 1 1 - - - 0 0 0 0\n" +
                "0 0 0 0 0 0 0 b 0 0 0 0 0 1 1 1 1 1 2 4 1 2 1 1 1 1 1 0 0 0 0 0 0\n" +
                "0 0 0 0 0 0 0 0 0 0 0 0 0 1 0 1 2 2 4 1 1 1 1 1 1 0 0 0 0 0 0 0 0\n" +
                "0 0 0 0 0 0 0 0 0 0 0 0 0 1 0 1 2 4 1 0 1 1 0 0 0 0 0 0 0 0 0 0 0\n" +
                "0 0 0 0 0 0 0 0 0 0 0 0 0 1 1 1 4 1 1 0 1 1 0 0 0 0 0 0 0 0 0 0 0\n" +
                "0 0 0 0 0 0 0 0 0 0 0 1 0 1 0 4 1 1 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0\n" +
                "0 0 0 0 0 0 0 0 0 0 0 0 1 1 4 1 1 1 1 1 1 1 1 1 0 0 0 0 0 0 0 0 0\n" +
                "0 0 0 0 0 0 0 1 0 0 0 0 0 4 - - - - - - 0 0 0 0 0 0 0 0 0 0 0 0 0\n" +
                "0 0 0 0 0 1 0 0 1 0 0 0 4 1 - - - - - - 0 0 0 0 0 0 0 0 0 0 0 0 0\n" +
                "0 0 0 0 1 1 0 0 0 1 0 4 0 1 - - - - - - 0 0 0 0 0 0 0 3 3 3 0 0 0\n" +
                "0 0 0 0 1 1 0 0 0 0 1 0 1 0 - - - - - - 0 0 0 0 0 0 0 2 2 3 2 2 0 \n" +
                "0 0 0 1 0 0 0 0 0 0 0 1 1 3 - - - - - - 0 0 0 0 0 0 0 0 0 3 0 0 0\n" +
                "0 0 0 0 0 0 0 0 0 0 1 0 1 3 - - - - - - 0 0 0 0 3 0 0 0 0 0 0 0 0\n" +
                "0 0 0 0 0 0 0 0 0 0 0 3 3 1 3 3 3 3 3 3 3 0 0 3 0 0 0 0 0 0 0 0 0\n" +
                "0 0 0 0 0 0 0 0 0 0 0 4 1 4 1 4 3 3 4 0 0 0 3 0 0 0 0 0 0 0 0 0 0\n" +
                "0 0 0 0 0 0 4 4 4 4 4 4 1 4 4 1 4 4 0 0 0 3 0 0 0 0 0 0 0 0 0 0 0\n" +
                "0 0 0 0 0 0 0 0 0 0 4 3 1 4 4 4 1 4 4 4 3 0 0 0 0 0 0 0 0 0 0 0 0\n" +
                "0 0 0 0 0 0 0 0 0 0 4 4 1 1 1 1 1 1 1 4 1 0 0 0 0 0 0 0 0 0 0 0 0\n" +
                "0 0 0 0 0 0 0 0 0 0 0 4 1 3 1 1 1 1 1 1 1 1 1 1 0 0 0 0 0 0 0 0 0\n" +
                "0 0 0 0 0 0 0 b 0 0 4 4 1 4 4 1 3 3 1 4 4 4 1 0 0 b 0 0 0 0 0 0 0\n" +
                "0 0 0 0 - - - 0 0 0 4 4 1 4 4 4 1 1 4 4 4 1 4 0 0 0 - - - 0 0 0 0\n" +
                "0 0 0 0 - - - 0 0 0 4 4 1 3 3 4 1 1 4 4 1 4 4 0 0 0 - - - 0 0 0 0\n" +
                "0 0 0 0 - - - 0 0 0 0 4 3 4 3 1 4 4 1 1 4 4 0 0 0 0 - - - 0 0 0 0\n" +
                "0 0 0 b 0 0 0 0 0 0 0 3 1 3 1 1 1 4 1 4 0 4 0 0 0 0 0 0 0 b 0 0 0\n" +
                "0 0 0 0 0 0 0 0 0 0 3 3 3 3 3 3 3 3 3 3 3 0 0 0 0 0 0 0 0 0 0 0 0\n" +
                "0 0 0 0 0 0 0 0 0 0 0 3 1 4 4 4 4 0 0 4 0 0 0 0 0 0 0 0 0 0 0 0 0\n" +
                "0 0 0 0 0 0 0 0 0 0 3 0 1 0 3 3 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0";

        BoardManager boardManager = new BoardManager(mapString, 1);
        Board.initHasher(boardManager.getBoard().getWidth(), boardManager.getBoard().getHeight());
        MoveHandler moveHandler = new MoveHandler(boardManager);
        Player player = boardManager.getBoard().getPlayer(boardManager.getPlayerPlayingAs());

        long startTime = System.currentTimeMillis();
        DeepeningTree deepeningTree = new DeepeningTree(moveHandler);

        BoardField bestMove;
        try {
            bestMove = deepeningTree.iterativeDeepening(player, 3000);
        } catch (DeepeningTree.TimeLimitExceeded exception) {
            System.out.println("Time limit exceeded");
            bestMove = BoardUtilities.getRandomStone(moveHandler.getAllMoves(player));
        }

        System.out.println("\nCalculated best move " + bestMove);
        System.out.println("calculation took: " + (System.currentTimeMillis() - startTime) + "ms");
        boardManager.getBoard().print();

        moveHandler.move(bestMove, player, bestMove.getFieldProcessor().getMessageContent());

        System.out.println(" ");
        boardManager.getBoard().print();

       /* BoardEvaluator boardEvaluator = new BoardEvaluator(boardManager.getBoard());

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

        //BoardField bestMove = moveHandler.minimax(3, player);
        Tree2 tree2 = new Tree2();
        BoardField bestMove;

        while ((bestMove = tree2.iterativeDeepening(1000, player, moveHandler)) != null) {
            System.out.println("Executed: " + bestMove);
            moveHandler.move(bestMove, player, bestMove.getFieldProcessor().getMessageContent());
            System.out.println(bestMove);
        }

        boardManager.getBoard().print();
        System.out.println("hash: " + boardManager.getBoard().getZobristHash());

        //*/
    }

    public static void printHelp() {
        System.out.println("--- Available parameters ---\n");
        System.out.println("-i\tThe IP address of the server that the client connects to (default: localhost)");
        System.out.println("-p\tThe port of the server that the client connects to (default: 7777)");
    }
}
