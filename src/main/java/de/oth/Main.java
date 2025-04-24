package de.oth;

import de.oth.board.Board;
import de.oth.board.Stone;
import de.oth.board.Field;
import de.oth.manager.MoveManager;
import de.oth.networking.Client;
import de.oth.networking.Message;
import de.oth.networking.Move;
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

        MoveManager moveManager = null;
        int playerID = 0;
        String boardString = "";

        boolean clientDisqualified = false;

        while (!clientDisqualified) {
            Message serverMessage = client.decodeMessage();
            if (serverMessage != null) {
                // Message.MessageType messageType = serverMessage.getType();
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
                        // send move message with random valid position

                        int playerIdentifier = getBoard().getPlayerIdentifier();
                        System.out.println("playerIdentifier: " + playerIdentifier);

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
                        System.out.println("player " + playerID + " moving to x,y = " + randomValidStone.getColumn()
                                + "," + randomValidStone.getRow());
                        System.out.println("board after adding valid random stone:");
                        board.printBoard();

                        break;
                    case MOVE:
                        System.out.println("client: received move");
                        // update playing board with new stone
                        // check that sent playerID is NOT OUR OWN playerID
                        Move otherPlayerMove = serverMessage.getMove();
                        if (otherPlayerMove.getPlayerID() != playerID) {
                            System.out.println("player " + otherPlayerMove.getPlayerID() + " moving to x,y = "
                                    + otherPlayerMove.getX() + "," + otherPlayerMove.getY());
                            System.out.println("client: updating map with move...");
                            moveManager.move(otherPlayerMove);
                            System.out.println("board after adding move:");
                            board.printBoard();
                        }
                        break;
                    case DISQUALIFY:
                        if (playerID == serverMessage.getDisqualifiedPlayerID()) {
                            System.out.println("you are disqualified you idiot :)");
                        }
                        clientDisqualified = true;
                        break;
                    case END_FIRST_PHASE:
                        break;
                    case END_SECOND_PHASE:
                        clientDisqualified = true;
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
