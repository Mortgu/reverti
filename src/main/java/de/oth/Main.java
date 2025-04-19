package de.oth;

import de.oth.board.Board;
import de.oth.board.Stone;
import de.oth.board.Field;
import de.oth.manager.MoveManager;
import de.oth.networking.Client;
import de.oth.networking.Message;
import de.oth.networking.Move;
import de.oth.networking.Message.MessageType;

import java.util.Scanner;

public class Main {

    private static Board board;
    private static MoveManager moveManager;

    public static void main(String[] args) {
        Client client = new Client();
        client.connect("localhost", 7777);
        // client.decodeMessage();
        Message myMessage = new Message(Message.MessageType.GROUP_NUMBER, 1);
        myMessage.setGroupNumber(4);
        client.sendMessage(myMessage);

        int playerID = 0;
        String boardString = "";

        boolean clientDisqualified = false;

        while (!clientDisqualified) {
            Message serverMessage = client.decodeMessage();
            if (serverMessage != null) {
                Message.MessageType messageType = serverMessage.getType();
                switch (messageType) {
                    case PLAYING_BOARD:
                        boardString = serverMessage.getBoard();
                        break;
                    case PLAYER_NUMBER:
                        playerID = serverMessage.getPlayerID();
                        board = new Board(boardString, playerID);
                        moveManager = new MoveManager();
                        break;
                    case MOVE_PROMPT:
                        System.out.println("receiving move prompt");
                        // send move message with random valid position
                        Message moveAnswer = new Message(Message.MessageType.MOVE_ANSWER, 5);

                        Stone randomValidStone = moveManager.randomStone();
                        Field fieldType = randomValidStone.getType();
                        Move.SpecialStoneType specialStoneType;
                        switch (fieldType) {
                            case BONUS:
                                specialStoneType = Move.SpecialStoneType.BONUS_BOMB;
                                break;
                            case CHOICE:
                                specialStoneType = Move.SpecialStoneType.CHOICE;
                                break;
                            default:
                                specialStoneType = Move.SpecialStoneType.NORMAL;
                                break;
                        }

                        Move randomMove = new Move(randomValidStone.getColumn(), randomValidStone.getRow(),
                                specialStoneType, playerID);

                        if (randomMove.getX() != -1 && randomMove.getY() != -1) {
                            System.out.println("player " + playerID +  " moving to x,y = " + randomValidStone.getColumn() + "," + randomValidStone.getRow());
                            moveAnswer.setMoveAnswer(randomMove);
                            client.sendMessage(moveAnswer);
                            moveManager.move(randomMove.getY(), randomMove.getX(),
                                    randomMove.getPlayerID());
                            System.out.println("board after adding valid random stone:");
                            board.printBoard();

                        }
                        break;
                    case MOVE:
                        System.out.println("client: received move");
                        // update playing board with new stone
                        // check that sent playerID is NOT OUR OWN playerID
                        Move otherPlayerMove = serverMessage.getMove();
                        if (otherPlayerMove.getPlayerID() != playerID) {
                            System.out.println("player " + otherPlayerMove.getPlayerID() +  " moving to x,y = " + otherPlayerMove.getX() + "," + otherPlayerMove.getY());
                            System.out.println("client: updating map with move...");
                            moveManager.move(otherPlayerMove.getY(), otherPlayerMove.getX(),
                                    otherPlayerMove.getPlayerID());
                            System.out.println("board after adding move:");
                            board.printBoard();
                        }
                        break;
                    case DISQUALIFY:
                        clientDisqualified = true;
                        break;
                    case END_FIRST_PHASE:
                        break;
                    case END_SECOND_PHASE:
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

    public static MoveManager getMoveManager() {
        return moveManager;
    }
}
