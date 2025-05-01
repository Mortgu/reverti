package de.oth;

import java.util.HashMap;

import de.oth.board.BoardManager;
import de.oth.board.EvaluationManager;
import de.oth.manager.move.MoveHandler;
import de.oth.networking.Client;

public class Main {

    // Key = argument id (-p, -h, ...), Value = value
    private static HashMap<String, String> arguments;

    public static BoardManager boardManager;
    public static EvaluationManager evaluationManager;
    public static MoveHandler moveHandler;

    public static void printHelp() {
        System.out.println("--- Available parameters ---\n");
        System.out.println("-i\tThe IP address of the server that the client connects to (default: localhost)");
        System.out.println("-p\tThe port of the server that the client connects to (default: 7777)");
    }

    public static void main(String[] args) {
        // handle command line arguments
        String IP = "localhost";
        int port = 7777;
        if (args.length > 0) {
            for (int i = 0; i < args.length; i++) {
                String currentArg = args[i];
                if (currentArg.startsWith("-")) {
                    switch (currentArg) {
                        case "-i":
                            IP = args[i + 1];
                            break;
                        case "-p":
                            port = Integer.parseInt(args[i + 1]);
                            break;
                        case "-h":
                            printHelp();
                            return;
                        default:
                            System.out.println("Not a valid parameter!");
                            printHelp();
                            break;
                    }
                }
            }
        }
        System.out.println("IP: " + IP);
        System.out.println("port: " + port);

        Client client = new Client();
        client.connect(IP, port);
        client.destroyYourEnemies();
        //*/


        // Code fürs lokale testen ohne server

   /*String mapString = "4\n" +
           "0\n" +
           "1 4\n" +
           "21 44\n" +
           "- - 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 3 0 0 0 0 0 0 0 3 0 0 0 0 0 0 0 0 0 0 0 3 0 - -  \n" +
           "- 2 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 3 0 0 0 0 0 0 0 3 0 0 0 0 0 0 0 0 0 3 0 0 i -  \n" +
           "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 3 0 0 0 0 0 0 0 3 0 0 0 0 0 0 0 3 0 0 4 0 0  \n" +
           "0 0 0 0 0 0 0 0 0 - - - - 0 0 0 0 0 0 0 0 0 0 3 0 0 0 0 4 0 3 3 - - - - - 3 0 0 4 0 0 0  \n" +
           "0 0 0 0 0 0 0 - - 0 0 0 0 - - 0 0 0 0 0 0 0 0 0 3 0 0 0 0 3 - - 3 3 4 3 3 - - 4 0 0 0 0  \n" +
           "0 0 0 0 0 0 - 0 0 0 0 0 0 0 0 - 0 0 0 0 0 0 0 0 0 3 0 0 3 - 4 3 3 3 3 3 3 3 4 - 0 0 0 0  \n" +
           "0 0 0 0 0 - 0 0 - - 0 0 0 0 - - - 0 0 0 0 0 0 0 0 0 3 0 - 3 3 4 3 3 3 3 3 4 3 3 - 0 0 3  \n" +
           "0 0 0 0 - 0 0 - 0 0 - 0 0 - 0 0 - - 0 0 0 0 0 0 0 0 0 3 - 3 3 3 4 3 3 3 3 4 3 4 - 0 3 0  \n" +
           "0 0 0 0 - 0 - 0 0 0 0 - - 0 0 0 0 - 0 0 0 0 0 0 0 0 0 - 3 3 4 3 3 4 3 4 3 3 - - 0 3 0 0  \n" +
           "0 0 0 - - 0 - 0 0 i 0 - - 0 0 0 b - 0 0 0 0 0 1 0 0 0 - 4 3 3 3 3 4 4 - - - 3 0 3 0 0 0  \n" +
           "0 0 0 - 0 0 - 0 0 0 b - - 0 0 b 0 - - 0 0 0 1 1 0 0 0 - 4 4 3 3 - - - 4 0 0 0 3 c 0 b 0  \n" +
           "0 0 0 - 0 0 0 - 0 0 - 0 0 - 0 0 - 0 - 0 0 1 1 1 0 0 0 - 4 3 4 3 3 3 4 - - - 3 0 3 0 0 0  \n" +
           "0 0 0 - 0 0 0 0 - - 0 0 0 0 - - 0 0 - 0 0 0 0 0 0 0 0 - 3 4 3 3 3 4 3 4 4 3 - - - 3 0 0  \n" +
           "0 0 0 - 0 0 0 0 0 2 2 2 0 0 0 0 0 0 - 0 0 0 0 0 0 0 0 3 - 4 3 4 4 3 4 4 3 4 3 4 - 0 0 0  \n" +
           "0 0 0 - 0 0 0 0 0 0 2 2 0 0 0 0 0 0 - 0 0 0 0 0 0 4 3 4 - 3 4 4 4 3 3 3 3 4 4 3 - 0 0 0  \n" +
           "0 0 0 - 0 0 0 0 - 2 2 2 0 - 0 0 0 0 - 0 0 0 0 0 0 4 0 0 3 - 4 4 4 4 3 3 3 3 4 - 3 0 0 0  \n" +
           "0 0 0 0 - 0 0 - 0 - 0 0 - 0 - 0 0 - 0 0 0 0 0 0 3 4 0 3 0 4 - - 3 3 3 3 3 - - 4 0 0 0 0  \n" +
           "0 0 0 0 0 - - 0 0 0 - - 0 0 0 - - 0 0 0 0 0 0 3 0 0 4 0 4 0 0 0 - - - - - 3 0 0 4 0 0 0  \n" +
           "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 3 0 0 3 0 4 0 0 0 0 0 0 0 0 0 0 3 0 0 4 0 0  \n" +
           "- b 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 3 0 0 3 0 4 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 c -  \n" +
           "- - 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 - -\n" +
           "6 11 0 <-> 2 20 6\n" +
           "9 8 1 <-> 43 2 0\n" +
           "14 8 7 <-> 43 18 4\n" +
           "38 14 3 <-> 2 0 6";

        boardManager = new BoardManager(mapString, 1);
        moveHandler = new MoveHandler(boardManager);

        evaluationManager = new EvaluationManager(boardManager.getBoard());
        // EVALUATION
        evaluationManager.evaluate(new InitialEvaluation());
        evaluationManager.evaluate(new SituationEvaluation());

        //Minimax minimax = new Minimax();
        //Board copyBoard = new Board(boardManager.getBoard());
        //TreeResult bestField = minimax.minimax(3, 1, copyBoard, boardManager);
        //System.out.println(bestField);

        //System.out.println("(9,8)=" + boardManager.getBoard().get(8, 9).getNeighbour(1));
        //System.out.println("(9,8)=" + boardManager.getBoard().get(8, 9).getNeighbour(5).getNeighbour(5).getNeighbour(5).getCharacterType());
        //System.out.println("(43,18)=" + boardManager.getBoard().get(18, 43).getNeighbour(4));
        //System.out.println("(6,11)=" + boardManager.getBoard().get(11, 6).getNeighbour(1).getNeighbour(1).getNeighbour(1).getNeighbour(1));

        HashSet<BoardField> positions = boardManager.getCurrentPlayerPositions();
        HashSet<BoardField> stones = moveHandler.getMoves(boardManager.getPlayerIdentifier(), positions);
        //System.out.println(stones);
        //System.out.println(stones.size());

        //BoardField random = BoardUtilities.getRandomStone(stones);
        //System.out.println("Random Field: " + random);
        //moveHandler.move(random, boardManager.getPlayerIdentifier());

        int currentPlayerId = boardManager.getPlayerIdentifier();
        boardManager.getBoard().print();
        HashSet<BoardField> moves = moveHandler.getMoves(currentPlayerId, positions);
        System.out.println("Valid Moves (" + moves.size() + "): " + moves);
        System.out.println("positions (" + positions.size() + "): " + positions);

        BoardField random = BoardUtilities.getRandomStone(moves);
        BoardField move = boardManager.getBoard().get(19, 42);
        move.getCharacterType().setServerByte(3);
        moveHandler.move(move, 3);

        HashSet<BoardField> newMoves = moveHandler.getMoves(currentPlayerId, positions);
        System.out.println("Valid Moves (" + newMoves.size() + "): " + newMoves);

        boardManager.getBoard().print();

        //evaluationManager.printEvaluationMap(evaluationManager.getEvaluationMap());
        //System.out.println("--------------------------------------------------------------------------------");
        //evaluationManager.printEvaluationMap(evaluationManager.getEvaluationMap("InitialMap"));
        //System.out.println("--------------------------------------------------------------------------------");
        //evaluationManager.printEvaluationMap(evaluationManager.getEvaluationMap("SituationMap"));
        //BoardField boardField = (BoardField) boardManager.getPlayerPositions().get(1).toArray()[0];
        //System.out.println(boardManager.getBoard().get(9, 10).getCharacter());
        //System.out.println(boardManager.getBoard().get(1, 5).getNeighbour(2).getNeighbour(2));*/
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

    public static EvaluationManager getEvaluationManager() {
        return evaluationManager;
    }

    public static void setBoardManager(BoardManager boardManager) {
        Main.boardManager = boardManager;
    }

    public static void setEvaluationManager(EvaluationManager evaluationManager) {
        Main.evaluationManager = evaluationManager;
    }

    public static MoveHandler getMoveHandler() {
        return moveHandler;
    }

    public static void setMoveHandler(MoveHandler moveHandler) {
        Main.moveHandler = moveHandler;
    }
}
