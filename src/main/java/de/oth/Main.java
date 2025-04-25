package de.oth;

import de.oth.board.Board;
import de.oth.board.Stone;
import de.oth.board.Field;
import de.oth.manager.MoveManager;
import de.oth.networking.Client;
import de.oth.networking.Message;
import de.oth.networking.Move;
import de.oth.networking.Client.GamePhase;
import de.oth.utils.BoardUtilities;

import java.util.HashSet;

public class Main {

    private static Board board;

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
        // client.decodeMessage();
        Message myMessage = new Message(Message.MessageType.GROUP_NUMBER);
        myMessage.setGroupNumber(4);
        client.sendMessage(myMessage);

        Board board = null;
        MoveManager moveManager = null;
        int playerID = 0;
        String boardString = "";

        boolean clientDisqualified = false;
        boolean gameEnded = false;

        while (!clientDisqualified && !gameEnded) {
            Message serverMessage = client.decodeMessage();
            if (serverMessage != null) {
                switch (serverMessage.getType()) {
                    case PLAYING_BOARD:
                        boardString = serverMessage.getBoard();
                        break;
                    case PLAYER_NUMBER:
                        playerID = serverMessage.getPlayerID();
                        board = new Board(boardString, playerID);
                        getBoard().setPlayerIdentifier(serverMessage.getPlayerID());
                        moveManager = new MoveManager(board);
                        break;
                    case MOVE_PROMPT:
                        System.out.println("receiving move prompt");
                        switch (client.currentPhase) {
                            case BUILDING:
                                System.out.println("sending building move");
                                int playerIdentifier = getBoard().getPlayerIdentifier();
                                HashSet<Stone> allowedMoves = moveManager.calculate(playerIdentifier,
                                        BoardUtilities.getPlayerPositions(playerIdentifier, board.getMap()));
                                Stone randomValidStone = BoardUtilities.getRandomStone(allowedMoves);
                                Field fieldType = randomValidStone.getType();

                                System.out.println("fieldType: " + fieldType);
                                Move.SpecialStoneType specialStoneType;
                                switch (fieldType) {
                                    case BONUS:
                                        specialStoneType = Move.SpecialStoneType.BONUS_BOMB;
                                        break;
                                    case CHOICE:
                                        specialStoneType = Move.SpecialStoneType.CHOICE;
                                        specialStoneType.setValue(2); // always swap with p2
                                        break;
                                    default:
                                        specialStoneType = Move.SpecialStoneType.NORMAL;
                                        break;
                                }



                                Move randomMove = new Move(randomValidStone.getColumn(), randomValidStone.getRow(),
                                        specialStoneType, playerID);

                                Message moveAnswer = new Message(Message.MessageType.MOVE_ANSWER);
                                moveAnswer.setMoveAnswer(randomMove);
                                client.sendMessage(moveAnswer);
                                moveManager.move(randomMove);
                                System.out.println(
                                        "player " + playerID + " moving to x,y = " + randomValidStone.getColumn()
                                                + "," + randomValidStone.getRow());
                                System.out.println("board after adding valid random stone:");

                                break;
                            case ELIMINATION:
                                System.out.println("sending elimination move");
                                if (board.getBombCount() > 0) {
                                    Stone randomBomb = moveManager.randomBomb();
                                    Move bombMove = new Move(randomBomb.getColumn(), randomBomb.getRow(),
                                            Move.SpecialStoneType.NORMAL, playerID);
                                    Message bombMessageAnswer = new Message(Message.MessageType.MOVE_ANSWER);
                                    bombMessageAnswer.setMoveAnswer(bombMove);
                                    System.out.println(
                                            "player " + playerID + " throwing bomb on x,y = " + randomBomb.getColumn()
                                                    + "," + randomBomb.getRow());
                                    client.sendMessage(bombMessageAnswer);
                                } else {
                                    System.out.println("no bombs left to throw!");
                                }
                                break;

                        }
                        // send move message with random valid position

                        board.printBoard();

                        break;
                    case MOVE:
                        System.out.println("client: received move");
                        Move otherPlayerMove = serverMessage.getMove();
                        switch (client.currentPhase) {
                            case BUILDING:
                                // update playing board with new stone
                                // check that sent playerID is NOT OUR OWN playerID
                                if (otherPlayerMove.getPlayerID() != playerID) {
                                    System.out.println("player " + otherPlayerMove.getPlayerID() + " moving to x,y = "
                                            + otherPlayerMove.getX() + "," + otherPlayerMove.getY());
                                    System.out.println("client: updating map with move...");
                                    moveManager.move(otherPlayerMove);
                                    System.out.println("board after adding move:");
                                    board.printBoard();
                                }
                                break;

                            case ELIMINATION:
                                System.out
                                        .println("player " + otherPlayerMove.getPlayerID() + " throwing bomb on x,y = "
                                                + otherPlayerMove.getX() + "," + otherPlayerMove.getY());
                                break;
                        }
                        break;
                    case DISQUALIFY:
                        if (playerID == serverMessage.getDisqualifiedPlayerID()) {
                            System.out.println("you are disqualified you idiot :)");
                        }
                        clientDisqualified = true;
                        break;
                    case END_FIRST_PHASE:
                        client.currentPhase = GamePhase.ELIMINATION;
                        break;
                    case END_SECOND_PHASE:
                        gameEnded = true;
                        break;
                    default:
                        break;
                }
            }
        }

        client.stop();
    }

    public static Board getBoard() {
        return board;
    }

    public static void setBoard(Board board) {
        Main.board = board;
    }
}
