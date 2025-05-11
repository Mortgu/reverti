package de.oth;

import de.oth.board.BoardEvaluator;
import de.oth.board.BoardField;
import de.oth.board.BoardManager;
import de.oth.board.Player;
import de.oth.move.MoveHandler;
import de.oth.network.Client;
import java.io.IOException;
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

        boolean runLocal = false;
        if (!runLocal) {
            // code fürs spielen mit dem Server
            try {
                new Client(ip, port);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            /*de.oth.networking.Client client = new de.oth.networking.Client();
            client.connect(ip, port);
            client.destroyYourEnemies();*/
        }

        else {

            // Code fürs lokale testen ohne server

            String mapString = "2\n" +
                    "0\n" +
                    "1 0\n" +
                    "11 13\n" +
                    "i c 0 0 0 0 0 0 - - - - - \n" +
                    "c i 0 0 0 0 0 0 - - - - - \n" +
                    "0 0 b 0 0 0 0 0 - - - - - \n" +
                    "0 0 0 b 2 0 2 0 - - - - - \n" +
                    "0 0 0 2 2 2 2 0 - - - - - \n" +
                    "0 0 0 0 0 1 2 2 2 0 0 0 0 \n" +
                    "0 0 0 0 0 2 1 2 0 0 0 0 0 \n" +
                    "- - - - - - 2 1 2 b 0 0 0 \n" +
                    "- - - - - - 0 2 1 0 b 0 0 \n" +
                    "- - - - - - 0 0 0 0 0 i c \n" +
                    "- - - - - - 0 0 0 0 0 c i\n" +
                    "7 4 2 <-> 8 5 0\n" +
                    "5 6 4 <-> 6 7 6\n" +
                    "4 6 4 <-> 6 8 6\n" +
                    "7 3 2 <-> 9 5 0";

            boardManager = new BoardManager(mapString, 2);
            boardEvaluator = new BoardEvaluator(boardManager.getBoard());

            moveHandler = new MoveHandler(boardManager);

            HashSet<BoardField> validMoves = moveHandler.getMoves(boardManager.getPlayerPlayingAs().getId(),
                    boardManager.getPlayerPlayingAs().getPositions());

            boardManager.getBoard().print();
            System.out.println("Valid moves: " + validMoves);
            System.out.println("Overrides: " + boardManager.getPlayerPlayingAs().getOverrideStoneCount());
            System.out.println("Current positions: " + moveHandler.getBoard().getPlayer(2).getPositions());

            //BoardField result = moveHandler.minimax(2, boardManager.getPlayerPlayingAs(), moveHandler);
            //System.out.println(result);

            moveHandler.move(boardManager.getBoard().get(3, 3), boardManager.getPlayerPlayingAs());

            boardManager.getBoard().print();
            System.out.println("Current positions: " + moveHandler.getBoard().getPlayer(1).getPositions());

            for (Map.Entry<Integer, Player> entry : boardManager.getBoard().getPlayers().entrySet()) {
                System.out.println("Player " + entry.getKey() + " has " + entry.getValue().getOverrideStoneCount() + " Overrides!");
            }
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
