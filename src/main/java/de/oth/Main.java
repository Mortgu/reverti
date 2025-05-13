package de.oth;

import de.oth.board.BoardEvaluator;
import de.oth.board.BoardManager;
import de.oth.move.MoveHandler;
import de.oth.networking.Client;
import java.util.*;

public class Main {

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

        Client client = new Client(ip, port);
        client.listening();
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
}
