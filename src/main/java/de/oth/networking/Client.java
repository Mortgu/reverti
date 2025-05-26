package de.oth.networking;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import de.oth.board.*;
import de.oth.move.ArtificialIntelligence;
import de.oth.move.ClientConfiguration;
import de.oth.move.ConfigurationBuilder;
import de.oth.move.MoveHandler;
import de.oth.utils.BoardUtilities;

import java.util.List;
import java.util.logging.Logger;

public class Client {

    public enum GamePhase {
        PLAYING, // Phase 1 = Playing Phase
        ELIMINATION, // Phase 2 = Bomb Phase
    }

    private final Logger logger = Logger.getLogger("Bob");

    private Socket socket;
    private OutputStream output;
    private InputStream input;

    public GamePhase currentPhase;
    private String boardString;
    private boolean running;

    private Board board;

    private final ClientConfiguration clientConfiguration;
    private MoveHandler moveHandler;
    private ArtificialIntelligence ai;

    public Client(boolean moveSorting, boolean alphaBetaEnabled) {
        this.clientConfiguration = new ConfigurationBuilder()
                .setMoveSorting(moveSorting).setPruning(alphaBetaEnabled).build();

        System.out.println(clientConfiguration);

        this.currentPhase = GamePhase.PLAYING;
        this.running = true;
    }

    public void connect(String IP, int port) {
        try {
            socket = new Socket(IP, port);
            logger.info("[Client] Client connected successfully!");

            output = socket.getOutputStream();
            input = socket.getInputStream();
            currentPhase = GamePhase.PLAYING;
            running = true;

            Message groupMessage = new Message(Message.MessageType.GROUP_NUMBER).setGroupNumber(3);
            sendMessage(groupMessage);

        } catch (IOException e) {
            logger.severe("[Client] Failed to connect to server with error: " + e.getMessage());
            System.exit(0);
        }
    }

    public void stop() {
        try {
            socket.close();
            output.close();
            input.close();

            logger.info("[Client] Client disconnected successfully!");
            System.exit(0);
        } catch (IOException e) {
            logger.severe("[Client] Failed to stop client with error: " + e.getMessage());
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
        byte[] messageHeaderBytes = new byte[5];
        byte[] messageContentBytes;
        Message serverMessage = null;
        try {

            input.readNBytes(messageHeaderBytes, 0, 5);
            serverMessage = new Message(messageHeaderBytes);

            int messageLength = serverMessage.getLength();

            messageContentBytes = new byte[messageLength];
            input.readNBytes(messageContentBytes, 0, messageLength);
            serverMessage.setMessageContent(messageContentBytes);
        } catch (IOException e) {
            logger.severe("[Client] Failed to send message with error: " + e.getMessage());
            System.exit(1);
        }
        return serverMessage;
    }

    /*
     * MESSAGE-RECEIVING FUNCTIONS
     */
    public void receiveBoard(Message message) {
        boardString = message.getBoard();
    }

    public void receivePlayerNumber(Message message) {
        board = new Board(boardString);
        board.setPlayerPlayingAsId(message.getPlayerID());

        moveHandler = new MoveHandler(board);
        ai = new ArtificialIntelligence(moveHandler, clientConfiguration);
    }

    public void receiveMove(Message message) {
        switch (currentPhase) {
            case PLAYING -> receiveNormalMove(message.getMove());
            case ELIMINATION -> receiveBombMove(message.getMove());
        }
    }

    public void receiveNormalMove(Move move) {
        int row = move.getY(), column = move.getX();

        // update playing board with new stone
        // check that sent playerID is NOT OUR OWN playerID
        if (move.getPlayerID() != board.getPlayerPlayingAsId()) {
            BoardField field = board.get(row, column);

            field.getFieldType().setMessageContent(move.getSpecialStoneType().getValue());
            moveHandler.move(field, board.getPlayer(move.getPlayerID()));
            moveHandler.getUndoStack().clear();
        }
    }

    public void receiveBombMove(Move move) {
        logger.info("player " + move.getPlayerID() + " throwing bomb on x,y = " + move.getX() + "," + move.getY());
        //moveHandler.throwBomb(board.get(move.getY(), move.getX()));
        BoardField field = board.get(move.getY(), move.getX());
        if (field.isAFieldOfAPlayer())
            board.getPlayer(Character.getNumericValue(field.getCharacter()))
                    .removePosition(field);

        ai.bombPattern(board.getBombStrength(), field);
    }

    public void receiveDisqualify(Message message) {
        board.getPlayer(message.getPlayerID()).setDisqualified(true);
        // Dürfen wir nicht, da wir im falle einer rotation die Positionen noch
        // brauchen!
        // board.getPlayer(message.getPlayerID()).getPositions().clear();

        if (message.getPlayerID() == board.getPlayerPlayingAsId()) {
            logger.info("[Client] We got disqualified! :(");
            running = false;
        }
    }

    public void receiveFirstPhaseEnding() {
        currentPhase = GamePhase.ELIMINATION;
    }

    public void receiveSecondPhaseEnding() {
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
        long timeLimit = serverMessage.getTimeLimit();

        logger.info(String.format("time limit for move is %d sec., depth limit %d\n", timeLimit, depth));

        Player player = board.getPlayer(board.getPlayerPlayingAsId());
        logger.info("Board before minimax");
        board.print();

        long startTime = System.currentTimeMillis();
        // DeepeningTree deepeningTree = new DeepeningTree(moveHandler);
        BoardField chosenMove = ai.iterativeDeepening(player, timeLimit);;

        moveHandler.getUndoStack().clear();
        // logger.info("Board before move " + chosenMove);
        // board.print();

        // BoardField chosenMove =
        // BoardUtilities.getRandomStone(moveHandler.getMoves(player.getId(),
        // player.getPositions()));

        if (chosenMove == null) {
            logger.info("[Client] This is fatal!! Received move prompt but minimax found no valid move! minimax="
                    + chosenMove);
            logger.info("[Client] Override stone count: " + player.getOverrideStoneCount() + ", BombCount: "
                    + player.getBombStoneCount());
            logger.info("[Client] Trying to make random move...");
            // board.print();

            // Backup implementation?
            chosenMove = returnBackupRandomMove(player);
        }

        // Es ist wichtig, dass die Message gesendet wird, bevor der Move lokal gemacht
        // wird.
        Message answer = new Message(Message.MessageType.MOVE_ANSWER);
        answer.setMoveAnswer(chosenMove);
        sendMessage(answer);

        moveHandler.move(chosenMove, player);
        moveHandler.getUndoStack().clear();

        logger.info("Board after move " + chosenMove);
        board.print();

        logger.info("[Client] Move send. " + chosenMove);

    }

    private BoardField returnBackupRandomMove(Player player) {
        board.print();
        List<BoardField> randomValidMoves = moveHandler.getAllMoves(player);
        BoardField randomMove = BoardUtilities.getRandomStone(randomValidMoves);

        if (randomValidMoves == null || randomValidMoves.isEmpty() || randomMove == null) {
            logger.severe("[Client] Failed again. No Valid moves found, but there should be at least one!!!");
            stop();
        }

        logger.info("[Client] Recalculated valid moves: " + randomValidMoves);
        logger.info("[Client] Player positions: " + player.getPositions());
        logger.info("[Client] Calculated random backup move: " + randomMove);

        return randomMove;
    }

    /**
     * Selects a random valid bomb (for now), sends it to the server and paints the
     * board
     */
    public void sendBombMove() {
        Player player = board.getPlayer(board.getPlayerPlayingAsId());

        if (player.getBombStoneCount() <= 0) {
            logger.info("[Client] Received bomb move request, but there are apparently no bombs left to throw!");
            logger.info(
                    "[Client] Throwing another bomb even though we think we shouldn't have one, without decreasing bomb count. This is a bug and should happen!!!");

            throwBomb();
        } else {
            throwBomb();
            player.decreaseBombCount();
        }
    }

    private void throwBomb() {
        BoardField randomBombPosition;
        if (board.getBombStrength() <= 0) {
            randomBombPosition = ai.throwSingleFieldBomb();
        } else {
            randomBombPosition = ai.findBestBombPositionDetailed();
        }

        randomBombPosition.getFieldType().setMessageContent(0);

        logger.info("[Client] Throwing bomb on (x, y) = " + randomBombPosition.getColumn() + ","
                + randomBombPosition.getRow());

        // Sending message to server.
        Message answer = new Message(Message.MessageType.MOVE_ANSWER);
        answer.setMoveAnswer(randomBombPosition);
        sendMessage(answer);

        moveHandler.bombPattern(board.getBombStrength(), randomBombPosition);
    }

    public void sendMessage(Message m) {
        try {
            output.write(m.toByteArray());
        } catch (IOException e) {
            logger.severe("[Client] Failed to send message to server with error: " + e.getMessage());
            System.exit(1);
        }
    }

    public ClientConfiguration getClientConfiguration() {
        return clientConfiguration;
    }
}