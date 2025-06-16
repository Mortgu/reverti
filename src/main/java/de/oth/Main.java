package de.oth;

import de.oth.board.*;
import de.oth.game.AlgorithmSettings;
import de.oth.game.community.CommunityAnalyzer;
import de.oth.game.engine.BestReplySearchEngine;
import de.oth.game.engine.BombEngine;
import de.oth.game.engine.IterativeDeepening;
import de.oth.move.CachedMoveHandler;
import de.oth.move.MoveHandler;
import de.oth.networking.Client;

import java.util.HashSet;
import java.util.List;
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
        boolean killerHeuristik = true;
        boolean brsSort = true;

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
                        case "-brs":
                            brsSort = false;
                            break;
                        case "-kh":
                            killerHeuristik = false;
                            break;
                        default:
                            logger.info("Not a valid parameter!");
                            printHelp();
                            break;
                    }
                }
            }
        }

        Client client = new Client(moveSorting, alphaBetaEnabled, brsSort, killerHeuristik);
        client.connect(IP, port);
        client.listening();
        //*/
        /*String mapString = "2\n" +
                "2\n" +
                "2 2\n" +
                "20 20\n" +
                "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0\n" +
                "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0\n" +
                "0 0 0 c 0 0 0 0 0 - - 0 0 0 0 0 0 c 0 0\n" +
                "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0\n" +
                "0 0 0 0 0 1 2 0 0 0 b 0 0 1 2 0 0 0 0 0\n" +
                "0 0 0 0 0 2 1 0 0 0 0 0 0 2 1 0 0 0 0 0\n" +
                "0 0 0 0 0 0 0 0 - 0 i 0 0 0 0 0 0 0 0 0\n" +
                "0 0 0 0 0 0 0 - 0 0 0 0 0 0 0 0 0 0 0 0\n" +
                "0 0 0 - 0 0 0 0 0 0 0 0 0 0 0 0 - 0 0 0\n" +
                "0 0 - 0 0 b 0 0 0 1 2 0 0 0 b 0 0 - 0 0\n" +
                "0 0 - 0 0 0 0 0 0 2 1 0 0 0 0 0 0 - 0 0\n" +
                "0 0 0 - 0 0 0 0 0 0 0 0 - 0 0 0 - 0 0 0\n" +
                "0 0 0 0 0 0 0 0 0 0 0 - 0 0 0 0 0 0 0 0\n" +
                "0 0 0 0 0 0 0 0 0 i 0 0 0 0 0 0 0 0 0 0\n" +
                "0 0 0 0 0 1 2 0 0 0 0 0 0 1 2 0 0 0 0 0\n" +
                "0 0 0 0 0 2 1 0 0 b 0 0 0 2 1 0 0 0 0 0\n" +
                "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0\n" +
                "0 0 0 c 0 0 0 0 0 - - 0 0 0 0 0 0 c 0 0\n" +
                "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0\n" +
                "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0\n" +
                "0 0 0 <-> 0 19 4\n" +
                "1 0 0 <-> 1 19 4\n" +
                "2 0 0 <-> 2 19 4\n" +
                "3 0 0 <-> 3 19 4\n" +
                "4 0 0 <-> 4 19 4\n" +
                "5 0 0 <-> 5 19 4\n" +
                "6 0 0 <-> 6 19 4\n" +
                "7 0 0 <-> 7 19 4\n" +
                "8 0 0 <-> 8 19 4\n" +
                "9 0 0 <-> 9 19 4\n" +
                "10 0 0 <-> 10 19 4\n" +
                "11 0 0 <-> 11 19 4\n" +
                "12 0 0 <-> 12 19 4\n" +
                "13 0 0 <-> 13 19 4\n" +
                "14 0 0 <-> 14 19 4\n" +
                "15 0 0 <-> 15 19 4\n" +
                "16 0 0 <-> 16 19 4\n" +
                "17 0 0 <-> 17 19 4\n" +
                "18 0 0 <-> 18 19 4\n" +
                "19 0 0 <-> 19 19 4\n" +
                "0 0 6 <-> 19 0 2\n" +
                "0 1 6 <-> 19 1 2\n" +
                "0 2 6 <-> 19 2 2\n" +
                "0 3 6 <-> 19 3 2\n" +
                "0 4 6 <-> 19 4 2\n" +
                "0 5 6 <-> 19 5 2\n" +
                "0 6 6 <-> 19 6 2\n" +
                "0 7 6 <-> 19 7 2\n" +
                "0 8 6 <-> 19 8 2\n" +
                "0 9 6 <-> 19 9 2\n" +
                "0 10 6 <-> 19 10 2\n" +
                "0 11 6 <-> 19 11 2\n" +
                "0 12 6 <-> 19 12 2\n" +
                "0 13 6 <-> 19 13 2\n" +
                "0 14 6 <-> 19 14 2\n" +
                "0 15 6 <-> 19 15 2\n" +
                "0 16 6 <-> 19 16 2\n" +
                "0 17 6 <-> 19 17 2\n" +
                "0 18 6 <-> 19 18 2\n" +
                "0 19 6 <-> 19 19 2\n";

        Board board = new Board(mapString);
        board.setPlayerPlayingAsId(1);

        CachedMoveHandler moveHandler = new CachedMoveHandler(board);
        ImprovedBoardEvaluator boardEvaluator = new ImprovedBoardEvaluator(board);

        moveHandler.move(board.get(9, 11), board.getPlayer(1));
        moveHandler.move(board.get(10, 11), board.getPlayer(2));
        moveHandler.move(board.get(11, 11), board.getPlayer(1));
        moveHandler.move(board.get(15, 7), board.getPlayer(2));
        moveHandler.move(board.get(10, 8), board.getPlayer(1));
        moveHandler.move(board.get(4, 12), board.getPlayer(2));
        moveHandler.move(board.get(5, 12), board.getPlayer(1));
        moveHandler.move(board.get(6, 12), board.getPlayer(2));
        moveHandler.move(board.get(5, 11), board.getPlayer(1));
        moveHandler.move(board.get(4, 10), board.getPlayer(2));
        moveHandler.move(board.get(3, 12), board.getPlayer(1));
        moveHandler.move(board.get(4, 11), board.getPlayer(2));
        moveHandler.move(board.get(5, 10), board.getPlayer(1));
        moveHandler.move(board.get(6, 13), board.getPlayer(2));
        moveHandler.move(board.get(3, 13), board.getPlayer(1));
        moveHandler.move(board.get(3, 11), board.getPlayer(2));
        moveHandler.move(board.get(7, 12), board.getPlayer(1));
        moveHandler.move(board.get(8, 12), board.getPlayer(2));
        moveHandler.move(board.get(4, 9), board.getPlayer(1));
        moveHandler.move(board.get(7, 14), board.getPlayer(2));

        System.out.println(moveHandler.getMoves(board.getPlayerPlayingAs()));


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
