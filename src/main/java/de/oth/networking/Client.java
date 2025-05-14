package de.oth.networking;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

import de.oth.Main;
import de.oth.board.*;
import de.oth.move.MoveHandler;
import de.oth.utils.BoardUtilities;

import java.util.HashSet;

public class Client {

    public enum GamePhase {
        PLAYING, // Phase 1 = Playing Phase
        ELIMINATION, // Phase 2 = Bomb Phase
    }

    private Socket socket;
    private OutputStream output;
    private InputStream input;

    public GamePhase currentPhase;
    private String boardString;
    private boolean running;

    public Client(String ip, int port) {
        try {
            socket = new Socket(ip, port);
            System.out.println("[Client] Client connected successfully!");

            output = socket.getOutputStream();
            input = socket.getInputStream();
            currentPhase = GamePhase.PLAYING;
            running = true;

            new Message(Message.MessageType.GROUP_NUMBER).setGroupNumber(3)
                    .send(output);

        } catch (IOException e) {
            System.err.println("[Client] Failed to connect to server with error: " + e);
            System.exit(0);
        }
    }

    public void stop() {
        try {
            socket.close();
            output.close();
            input.close();

            System.out.println("[Client] Client disconnected successfully!");
            System.exit(0);
        } catch (IOException e) {
            System.err.println("[Client] Failed to stop client with error: " + e.getMessage());
            System.exit(1);
        }
    }

    public void listening() {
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
            case MOVE_PROMPT -> sendMoveAnswer(serverMessage);
            case MOVE -> receiveMove(serverMessage);
            case DISQUALIFY -> receiveDisqualify(serverMessage);
            case END_FIRST_PHASE -> receiveFirstPhaseEnding();
            case END_SECOND_PHASE -> receiveSecondPhaseEnding();
            default -> {
            }
        }
    }

    /**
     * Reads in the bytes sent from the server and converts it into an object of
     * type <code> Message </code>.
     *
     * @return The <code> Message </code> object
     */
    public Message decodeMessage() {
        try {
            byte[] messageHeaderBytes = new byte[5];
            byte[] messageContentBytes;

            input.readNBytes(messageHeaderBytes, 0, 5);
            Message message = new Message(messageHeaderBytes);

            int messageLength = message.getLength();

            messageContentBytes = new byte[messageLength];
            input.readNBytes(messageContentBytes, 0, messageLength);
            message.setMessageContent(messageContentBytes);
            return message;
        } catch (IOException e) {
            throw new Error(e.getMessage());
        }
    }

    /*
     * MESSAGE-RECEIVING FUNCTIONS
     */
    public void receiveBoard(Message message) {
        boardString = message.getBoard();
    }

    public void receivePlayerNumber(Message message) {
        BoardManager boardManager = new BoardManager(boardString, message.getPlayerID());
        Board board = boardManager.getBoard();

        Main.setBoardManager(boardManager);

        // Initialize Board Evaluator static evaluation
        Main.setBoardEvaluator(new BoardEvaluator(board));

        Main.setMoveHandler(new MoveHandler(Main.getBoardManager()));
    }

    public void receiveMove(Message message) {
        switch (currentPhase) {
            case PLAYING -> receiveNormalMove(message.getMove());
            case ELIMINATION -> receiveBombMove(message.getMove());
        }
    }

    public void receiveNormalMove(Move move) {
        BoardManager boardManager = Main.getBoardManager();
        Board board = boardManager.getBoard();

        int row = move.getY(), column = move.getX();

        // update playing board with new stone
        // check that sent playerID is NOT OUR OWN playerID
        if (move.getPlayerID() != boardManager.getPlayerPlayingAs()) {
            // System.out.printf("[Client] Player %d moving to x,y = %d,%d\n",
            // move.getPlayerID(), column, row);

            BoardField field = board.get(row, column);

            field.getFieldProcessor().setMessageContent(move.getSpecialStoneType().getValue());
            Main.getMoveHandler().move(field, board.getPlayer(move.getPlayerID()),
                    move.getSpecialStoneType().getValue());

            //System.out.println("");
            //System.out.println("Enemy Move:");
            //board.print();
        }
    }

    public void receiveBombMove(Move move) {
        System.out
                .println("player " + move.getPlayerID() + " throwing bomb on x,y = " + move.getX() + "," + move.getY());
        Main.getMoveHandler().throwBomb(Main.getBoardManager().getBoard().get(move.getY(), move.getX()));
        // TODO:
        // Main.getBoardManager().getBoard().getPlayer(move.getPlayerID()).decreaseBombCount();
    }

    public void receiveDisqualify(Message message) {
        BoardManager boardManager = Main.getBoardManager();
        Board board = boardManager.getBoard();

        board.getPlayer(message.getPlayerID()).setDisqualified(true);
        board.getPlayer(message.getPlayerID()).getPositions().clear();

        if (message.getPlayerID() == boardManager.getPlayerPlayingAs()) {
            System.out.println("[Client] We got disqualified! :(");
            running = false;
        }
    }

    public void receiveFirstPhaseEnding() {
        // System.out.println("Building phase has ended! Bomb phase starts now!");
        currentPhase = GamePhase.ELIMINATION;
    }

    public void receiveSecondPhaseEnding() {
        // System.out.println("Elimination phase has ended! Game is over now!");
        running = false;
    }

    /*
     * MESSAGE-SENDING FUNCTIONS
     */

    public void sendMoveAnswer(Message serverMessage) {
        switch (currentPhase) {
            case PLAYING -> sendNormalMove(serverMessage);
            case ELIMINATION -> sendBombMove();
        }
    }

    /**
     * Selects a random valid move (for now), sends it to the server and paints the
     * board
     */
    public void sendNormalMove(Message serverMessage) {
        int depth = serverMessage.getMaximumSearchDepth();

        BoardManager boardManager = Main.getBoardManager();
        Board board = boardManager.getBoard();

        MoveHandler moveHandler = Main.getMoveHandler();

        Player player = board.getPlayer(boardManager.getPlayerPlayingAs());
        // board.print();
        // System.out.println("[Client] Valid moves: " +
        // moveHandler.getMoves(player.getId(), player.getPositions()));
        // System.out.println("[Client] Player positions: " + player.getPositions());
        BoardField chosenMove = moveHandler.minimax(depth, player, moveHandler);
        moveHandler.getUndoStack().clear();

        // BoardField chosenMove =
        // BoardUtilities.getRandomStone(moveHandler.getMoves(player.getId(),
        // player.getPositions()));

        if (chosenMove == null) {
            System.err.println("[Client] This is fatal!! Received move prompt but found no valid move!");
            // board.print();
            System.out.println("[Client] Valid moves: " + moveHandler.getMoves(player.getId(), player.getPositions()));
            System.out.println("[Client] Player positions: " + player.getPositions());
            System.exit(1);
        }

        System.out.println("[Client] Player positions: " + player.getPositions());
        System.out.println("[Client] Valid moves (" + moveHandler.getMoves(player.getId(), player.getPositions()).size()
                + "): " + moveHandler.getMoves(player.getId(), player.getPositions()));

        // Es ist wichtig, dass die Message gesendet wird, bevor der Move lokal gemacht
        // wird.
        Message answer = new Message(Message.MessageType.MOVE_ANSWER);
        answer.setMoveAnswer(chosenMove);
        answer.send(output);

        moveHandler.move(chosenMove, player, chosenMove.getFieldProcessor().getMessageContent());

        //System.out.println("[Client] Board after own move " + chosenMove + " was executed: ");
        System.out.println(" ");
        //board.print();
        System.out.println(" ");
        System.out.println("[Client] Player positions: " + player.getPositions());
        System.out.println("[Client] Valid moves (" + moveHandler.getMoves(player.getId(), player.getPositions()).size()
                + "): " + moveHandler.getMoves(player.getId(), player.getPositions()));
    }

    /**
     * Selects a random valid bomb (for now), sends it to the server and paints the
     * board
     */
    public void sendBombMove() {
        BoardManager boardManager = Main.getBoardManager();
        Board board = boardManager.getBoard();

        Player player = board.getPlayer(boardManager.getPlayerPlayingAs());

        if (player.getBombStoneCount() <= 0) {
            System.out.println("[Client] Received bomb move request, but there are apparently no bombs left to throw!");
            System.out.println("[Client] Throwing another bomb even though we think we shouldn't have one, without decreasing bomb count. This is a bug and should happen!!!");

            throwBomb();
        } else {
            throwBomb();
            player.decreaseBombCount();
        }
    }

    private void throwBomb() {
        BoardField randomBombPosition = Main.getMoveHandler().getRandomBombPosition();
        // Keinen CHOICE oder BONUS senden -> sonst disqualifiziert. TODO: Reicht es hier das auf 0 zu setzen??
        randomBombPosition.getFieldProcessor().setMessageContent(0);

        System.out.println("[Client] Throwing bomb on (x, y) = " + randomBombPosition.getColumn() + "," + randomBombPosition.getRow());

        // Sending message to server.
        Message answer = new Message(Message.MessageType.MOVE_ANSWER);
        answer.setMoveAnswer(randomBombPosition);
        answer.send(output);

        Main.getMoveHandler().throwBomb(randomBombPosition);
    }
}