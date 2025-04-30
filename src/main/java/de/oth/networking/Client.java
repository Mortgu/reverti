package de.oth.networking;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ConnectException;
import java.net.Socket;

import de.oth.Main;
import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.BoardManager;
import de.oth.board.Stone;
import de.oth.board.types.CharacterType;
import de.oth.board.utils.MoveField;
import de.oth.manager.move.MoveManager;
import de.oth.utils.BoardUtilities;

import java.net.UnknownHostException;
import java.util.HashSet;
import java.util.Set;

public class Client {

    public enum GamePhase {
        PLAYING, // Phase 1 = Playing Phase
        ELIMINATION, // Phase 2 = Bomb Phase
    }

    private Socket socket;
    private OutputStream output;
    private InputStream input;

    public GamePhase currentPhase;

    String boardString;

    int playerID;
    boolean running;

    public void connect(String ip, int port) {
        try {
            socket = new Socket(ip, port);
            System.out.println("[Client] Client connected successfully!");

            output = socket.getOutputStream();
            input = socket.getInputStream();
            currentPhase = GamePhase.PLAYING;
            running = true;

            Message myMessage = new Message(Message.MessageType.GROUP_NUMBER);
            myMessage.setGroupNumber(3);
            sendMessage(myMessage);

        } catch (UnknownHostException | ConnectException exception) {
            System.err.println("[Client] Client failed to connect to socket! Unknown host!");
        } catch (IOException e) {
            System.err.println("[Client] Failed to connect to server with error: " + e);
        } finally {
            try {
                if (socket != null) {
                    socket.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void stop() {
        try {
            socket.close();
            output.close();
            input.close();
        } catch (IOException e) {
            // System.out.println("client: failed to stop client with error: " + e);
        }
    }

    public void destroyYourEnemies() {
        while (running) {
            handleMessage();
        }
        stop();
    }

    // normal game loop
    public void handleMessage() {
        Message serverMessage = decodeMessage();
        switch (serverMessage.getType()) {
            case PLAYING_BOARD -> receiveBoard(serverMessage);
            case PLAYER_NUMBER -> receivePlayerNumber(serverMessage);
            case MOVE_PROMPT -> sendMoveAnswer();
            case MOVE -> receiveMove(serverMessage);
            case DISQUALIFY -> receiveDisqualify(serverMessage);
            case END_FIRST_PHASE -> receiveFirstPhaseEnding();
            case END_SECOND_PHASE -> receiveSecondPhaseEnding();
            default -> {
            }
        }
    }

    public void sendMessage(Message message) {
        // construct header
        // header consists of 1 byte for type and 4 bytes of length

        try {
            output.write(message.toByteArray());
        } catch (IOException e) {
            //System.out.println("client: failed to send message to server with error: " + e);
        }
    }

    /**
     * Reads in the bytes sent from the server and converts it into an object of
     * type <code> Message </code>.
     *
     * @return The <code> Message </code> object
     */
    public Message decodeMessage() {
        byte[] messageHeaderBytes = new byte[5];
        byte[] messageContentBytes;
        Message serverMessage = null;
        try {
            input.readNBytes(messageHeaderBytes, 0, 5);
            serverMessage = new Message(messageHeaderBytes);
            //System.out.println("client: server sent following message header: "
            //            + MessageParser.byteArrayToString(serverMessage.toByteArray()));
            int messageLength = serverMessage.getLength();
            //System.out.println("client: content length is: " + messageLength);

            messageContentBytes = new byte[messageLength];
            input.readNBytes(messageContentBytes, 0, messageLength);
            //System.out.println("client: OK. successfully read " + messageLength + " bytes");
            serverMessage.setMessageContent(messageContentBytes);
            //System.out.println("client: server sent following bytes fully: "
            //                + MessageParser.byteArrayToString(serverMessage.toByteArray()));
        } catch (IOException e) {
            //System.out.println("client: failed to receive bytes from server with error: " + e);
        }

        return serverMessage;
    }

    /*
     * MESSAGE-RECEIVING FUNCTIONS
     */

    public void receiveBoard(Message m) {
        boardString = m.getBoard();
    }

    public void receivePlayerNumber(Message m) {
        playerID = m.getPlayerID();

        // Main.getBoardManager(). initialize!
        Main.setBoardManager(new BoardManager(boardString, playerID));
        Main.setMoveManager(new MoveManager(Main.getBoardManager().getBoard(), Main.getBoardManager()));

        //TreeResult result =  Main.getMoveManager().minimax(3, playerID);
        //System.out.println(result);
    }

    public void receiveMove(Message m) {
        Move otherPlayerMove = m.getMove();
        switch (currentPhase) {
            case PLAYING -> receiveNormalMove(otherPlayerMove);
            case ELIMINATION -> receiveBombMove(otherPlayerMove);
        }

        // TODO: When client is called without a flag. Map should not be printed!
        //BoardUtilities.printMap(Main.getBoardManager().getMap());
    }

    public void receiveNormalMove(Move move) {
        // update playing board with new stone
        // check that sent playerID is NOT OUR OWN playerID
        if (move.getPlayerID() != playerID) {
            BoardManager bm = Main.getBoardManager();
            Board board = bm.getBoard();
            int row = move.getY(), column = move.getX();

            //System.out.printf("player %d moving to x,y = %d,%d\n", move.getPlayerID(), column, row);
            //System.out.println("client: updating map with move..");

            BoardField field = board.get(row, column);
            Main.getMoveManager().move(new MoveField(field, false), move.getPlayerID(), board);

            //System.out.println("board after adding move:");
            board.print();
        }
    }

    public void receiveBombMove(Move move) {
        //System.out.println("player " + move.getPlayerID() + " throwing bomb on x,y = " + move.getX() + "," + move.getY());
        Main.getMoveManager().throwBomb(Main.getBoardManager().getBoard().get(move.getY(), move.getX()));
    }

    public void receiveDisqualify(Message m) {
        //System.out.println("player " + m.getPlayerID() + " has been disqualified!");
        running = false;
    }

    public void receiveFirstPhaseEnding() {
        //System.out.println("Building phase has ended! Bomb phase starts now!");
        currentPhase = GamePhase.ELIMINATION;
    }

    public void receiveSecondPhaseEnding() {
        //System.out.println("Elimination phase has ended! Game is over now!");
        running = false;
    }

    /*
     * MESSAGE-SENDING FUNCTIONS
     */

    public void sendMoveAnswer() {
        switch (currentPhase) {
            case PLAYING -> sendNormalMove();
            case ELIMINATION -> sendBombMove();
        }

        //BoardUtilities.printMap(Main.getBoardManager().getMap());
    }

    /**
     * Selects a random valid move (for now), sends it to the server and paints the
     * board
     */
    public void sendNormalMove() {
        HashSet<BoardField> playerPositions = Main.getBoardManager().getCurrentPlayerPositions();
        System.out.println("player " + playerID + " positions: " + playerPositions.size());
        System.out.println(playerPositions);

        Set<MoveField> validMoves = Main.getMoveManager().calculateMoves(playerID, playerPositions);
        System.out.println("valid positions: " + validMoves.size());
        System.out.println(validMoves);

        MoveField randomMoveField = BoardUtilities.getRandomStone(validMoves);
        BoardField randomField = randomMoveField.getBoardField();
        // randomField.getCharacterType().getServerByte()

        Message moveAnswer = new Message(Message.MessageType.MOVE_ANSWER);
        moveAnswer.setMoveAnswer(randomField);
        sendMessage(moveAnswer);

        Main.getMoveManager().move(randomMoveField, playerID, Main.getBoardManager().getBoard());

        // Stone stone = new Stone(randomMove.getY(), randomMove.getX(), Main.getBoardManager().);
        //Main.getMoveManager().move(stone, playerID, Main.getBoardManager().getMap());

        //System.out.println(
        //     "player " + playerID + " moving to x,y = " + randomField.getColumn()
        //            + "," + randomField.getRow());

        //System.out.println("board after adding valid random stone:");
        Main.getBoardManager().getBoard().print();

        for (BoardField position : Main.getBoardManager().getBoard().getPositionsOf(playerID)) {
            if (!position.isCharacterType(CharacterType.PLAYER)) {
                System.err.println("Kein Spielstein an der Position: " + position);
            }
        }
    }

    /**
     * Selects a random valid bomb (for now), sends it to the server and paints the
     * board
     */
    public void sendBombMove() {
        Board board = Main.getBoardManager().getBoard();

        //System.out.println("sending elimination move");
        if (board.getBombCount() > 0) {
            BoardField randomBombPosition = Main.getMoveManager().getRandomBombPosition();

            //Move bombMove = new Move(randomBombPosition.getColumn(), randomBombPosition.getRow(), Move.SpecialStoneType.NORMAL, playerID);

            Message bombMessageAnswer = new Message(Message.MessageType.MOVE_ANSWER);
            bombMessageAnswer.setMoveAnswer(randomBombPosition);

            //System.out.println("player " + playerID + " throwing bomb on x,y = " + randomBombPosition.getColumn() + "," + randomBombPosition.getRow());

            sendMessage(bombMessageAnswer);

            Main.getMoveManager().throwBomb(randomBombPosition);

        } else {
            //System.out.println("no bombs left to throw!");
        }

    }

    /**
     * Takes the <code> Field </code> type of the <code> Stone </code> object and
     * converts it into a value that the server can interpret
     * Example: Stone is of type <code> BONUS </code> -> server expects either a 20
     * for an extra bomb or 21 for extra overwrite stone
     *
     * @param stone the stone which contains the type of field it is on
     * @return
     */
    public Move.SpecialStoneType getSpecialStoneType(Stone stone) {
        Move.SpecialStoneType result;
        switch (stone.getType()) {
            case BONUS:
                result = Move.SpecialStoneType.BONUS_BOMB;
                break;
            case CHOICE:
                result = Move.SpecialStoneType.CHOICE;
                result.setValue((Main.getBoardManager().getPlayerIdentifier() % Main.getBoardManager().getBoard().getPlayerCount()) + 1); // always swap with p2
                break;
            default:
                result = Move.SpecialStoneType.NORMAL;
                break;
        }
        return result;
    }
}