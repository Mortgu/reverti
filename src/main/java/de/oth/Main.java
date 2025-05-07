package de.oth;

import de.oth.board.BoardEvaluator;
import de.oth.board.BoardField;
import de.oth.board.BoardManager;
import de.oth.move.MoveHandler;
import de.oth.move.TreeResult;
import de.oth.networking.Client;

import java.util.*;

public class Main {

    private static Client client;

    // Key = argument id (-p, -h, ...), Value = value
    private static HashMap<String, String> arguments;

    public static BoardManager boardManager;
    public static BoardEvaluator boardEvaluator;

    public static MoveHandler moveHandler;

    public static void main(String[] args) {
        // handle command line arguments
        arguments = parseProgrammOption(args);

        String ip = arguments.getOrDefault("-h", "localhost");
        int port = Integer.parseInt(arguments.getOrDefault("-p", "7777"));

        boolean runLocal = true;
        if (!runLocal) {
            // code fürs spielen mit dem Server
            Client client = new Client();
            client.connect(ip, port);
            client.destroyYourEnemies();
        }

        else {

            // Code fürs lokale testen ohne server

            String mapString = "2\n" +
                    "1\n" +
                    "1 0\n" +
                    "21 21\n" +
                    "- - - - - - - 0 0 0 0 0 0 0 - - - - - - - \n" +
                    "- b 1 1 1 1 - 0 0 0 0 0 0 0 - 0 0 0 0 0 - \n" +
                    "- 0 0 0 0 0 - 0 0 0 0 0 0 0 - 0 0 0 0 0 - \n" +
                    "- 0 0 0 0 0 - 0 2 0 0 0 0 0 - 0 0 1 0 0 - \n" +
                    "- 0 0 0 0 0 - 0 0 1 0 0 0 0 - 0 0 0 0 0 - \n" +
                    "- 0 0 0 0 0 - 0 0 0 1 i 0 0 - 0 0 0 0 0 - \n" +
                    "- - - - - - - 0 0 0 0 1 0 2 - - - - - - - \n" +
                    "0 0 0 0 0 0 0 0 0 0 0 0 2 0 0 0 0 0 0 0 0 \n" +
                    "0 0 0 0 0 0 0 0 2 2 2 2 0 0 0 0 0 0 0 0 0 \n" +
                    "0 0 0 0 0 0 0 0 0 2 2 2 0 0 0 0 1 0 0 0 0 \n" +
                    "0 0 0 0 0 c 0 0 0 2 0 2 0 0 0 1 0 0 - 2 0 \n" +
                    "0 0 0 0 0 0 0 0 0 0 0 2 0 0 1 0 0 0 - 0 0 \n" +
                    "0 0 0 0 0 0 0 0 0 0 0 0 0 1 0 0 0 0 - 0 0 \n" +
                    "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
                    "- - - - - - - 0 0 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
                    "- b 0 0 0 0 - 0 0 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
                    "- 0 0 0 0 0 - 0 0 0 0 0 0 0 0 0 - - - - - \n" +
                    "- 0 0 x 0 0 - 0 0 0 0 0 0 1 0 0 - 0 0 0 - \n" +
                    "- 0 0 0 0 1 - 0 0 0 0 0 2 0 0 0 - 0 x 0 - \n" +
                    "- 0 0 0 0 0 - 0 0 0 0 2 0 0 0 0 - 0 0 0 - \n" +
                    "- - - - - - - 0 0 0 0 0 0 0 0 1 - - - - - \n" +
                    "5 1 2 <-> 15 20 2\n" +
                    "19 10 5 <-> 5 18 3\n" +
                    "19 5 4 <-> 19 17 0\n" +
                    "1 1 6 <-> 1 17 6";

            boardManager = new BoardManager(mapString, 2);
            boardEvaluator = new BoardEvaluator(boardManager.getBoard());
            System.out.println(boardEvaluator.getScore(2));

            moveHandler = new MoveHandler(boardManager);

            HashSet<BoardField> validMoves = moveHandler.getMoves(boardManager.getPlayerPlayingAs().getId(),
                    boardManager.getPlayerPlayingAs().getPositions());

            boardManager.getBoard().print();
            System.out.println(validMoves);
            System.out.println("Overrides: " + boardManager.getPlayerPlayingAs().getOverrideStoneCount());

            TreeResult result = moveHandler.minimax(2, boardManager.getPlayerPlayingAs(), moveHandler);
            System.out.println(result);

            moveHandler.move(result.getField(), boardManager.getPlayerPlayingAs().getId());

            boardManager.getBoard().print();

            moveHandler.undoMove();

            boardManager.getBoard().print();
            System.out.println("Overrides: " + boardManager.getPlayerPlayingAs().getOverrideStoneCount());
        }
    }

    public static HashMap<String, String> parseProgrammOption(String[] args) {
        if (args.length == 0)
            return new HashMap<>();

        HashMap<String, String> arguments = new HashMap<>();

        for (int i = 0; i < args.length; i++) {
            if (args[i].startsWith("-") && (i + 1) < args.length) {
                arguments.put(args[i], args[i + 1]);
                i++;
            }
        }

        return arguments;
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

    public static void setBoardManager(BoardManager boardManager) {
        Main.boardManager = boardManager;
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

    public static Client getClient() {
        return client;
    }
}
