package de.oth;

import de.oth.board.Board;
import de.oth.game.AlgorithmSettings;
import de.oth.move.CachedMoveHandler;
import de.oth.networking.Client;

import java.util.logging.ConsoleHandler;
import java.util.logging.Level;
import java.util.logging.Logger;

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
        AlgorithmSettings algorithmSettings = new AlgorithmSettings();

        // handle command line arguments
        String IP = "localhost";
        int port = 7777;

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
                            algorithmSettings.setMoveSortingEnabled(false);
                            break;
                        case "-ab":
                            algorithmSettings.setPruningEnabled(false);
                            break;
                        case "-q":
                            logger.setLevel(Level.OFF);
                            consoleHandler.setLevel(Level.OFF);
                            break;
                        case "-brs":
                            algorithmSettings.setBrsEnabled(false);
                            break;
                        case "-kh":
                            algorithmSettings.setKillerHeuristikEnabled(false);
                            break;
                        case "-d":
	                        logger.setLevel(Level.FINER);
                            consoleHandler.setLevel(Level.FINER);
	                        break;
                        case "-dp":
                            algorithmSettings.setPassMovesEnabled(false);
                            break;
                        default:
                            logger.info("Not a valid parameter!");
                            printHelp();
                            break;
                    }
                }
            }
        }


        Client client = new Client(algorithmSettings);
        client.connect(IP, port);
        client.listening();
        //*/
        /*String mapString = "2\n" +
                "0\n" +
                "0 0\n" +
                "15 15\n" +
                "i i i - i i i i i i i i i i i\n" +
                "i c c - c c c c c c c c c c i\n" +
                "- - - - b b b x b b b b b c i\n" +
                "i c b 2 1 b b x b b 1 2 b c i\n" +
                "i c b 1 2 b b x b b 2 1 b c i\n" +
                "i c b b b b b x b b b b b c i\n" +
                "i c b b b b x x x b b b b c i\n" +
                "i c x x x x x x x x x x x c i\n" +
                "i c b b b b x x x b b b b c i\n" +
                "i c b b b b b x b b b b b c i\n" +
                "i c b 1 2 b b x b b 2 1 b c i\n" +
                "i c b 2 1 b b x b b 1 2 b c i\n" +
                "i c b b b b b x b b b b b c i\n" +
                "i c c c c c c c c c c c c c i\n" +
                "i i i i i i i i i i i i i i i\n";

        Board board = new Board(mapString);
        board.setPlayerPlayingAsId(2);

        CachedMoveHandler moveHandler = new CachedMoveHandler(board);

        for (int row = 0; row < board.getHeight(); row++) {
            for (int column = 0; column < board.getWidth(); column++) {
                System.out.print("" + board.get(row, column).isReachable() + " ");
            }
            System.out.println();
        }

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
