package de.oth.networking;

import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.Evaluator;
import de.oth.board.Player;
import de.oth.board.types.FieldType;
import de.oth.game.AlgorithmSettings;
import de.oth.exceptions.TimeLimitExceeded;
import de.oth.game.BombHandler;
import de.oth.game.IterativeDeepening;
import de.oth.move.CachedMoveHandler;
import de.oth.utils.BoardUtilities;
import de.oth.game.Timer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.List;
import java.util.logging.Logger;

public class Client {

    public enum GamePhase {
        BUILDING,
        ELIMINATION,
    }

    private final Logger logger = Logger.getLogger("Bob");
    private Timer timer = Timer.getTimer();

    private Socket socket;
    private OutputStream output;
    private InputStream input;

    public GamePhase currentPhase;
    private String boardString;
    private boolean running;

    private AlgorithmSettings algorithmSettings;

    private Board board;
    private CachedMoveHandler moveHandler;

    private IterativeDeepening iterativeDeepening;
    private BombHandler bombHandler;

    public Client(AlgorithmSettings algorithmSettings) {
        this.algorithmSettings = algorithmSettings;
    }

    private void init() {
        currentPhase = GamePhase.BUILDING;
        running = true;
        transmitGroupNumber(3);
    }

    /**
     * Opens a java socket and connects to the specified <code> IP </code> and
     * <code> port </code>.
     * 
     * @param IP   the IP address address to connect to (e.g. localhost,
     *             192.168.174.77)
     * @param port
     */
    public void connect(String IP, int port) {
        try {
            socket = new Socket(IP, port);
            logger.info("[Client] Client connected successfully!");

            output = socket.getOutputStream();
            input = socket.getInputStream();
            init();

        } catch (IOException e) {
            logger.severe("[Client] Failed to connect to server with error: " + e.getMessage());
            System.exit(0);
        }
    }

    /**
     * Closes the java socket.
     */
    public void stop() {
        try {
            socket.close();
            output.close();
            input.close();

            logger.info("[Client] Client disconnected successfully!");
            String mural = "                                                                               \n" + //
                    "                                                                 .--,-``-.     \n" + //
                    "  ,----..                                                       /   /     '.   \n" + //
                    " /   /   \\                                   ,-.----.          / ../        ;  \n" + //
                    "|   :     :   __  ,-.   ,---.           ,--, \\    /  \\         \\ ``\\  .`-    ' \n" + //
                    ".   |  ;. / ,' ,'/ /|  '   ,'\\        ,'_ /| |   :    |         \\___\\/   \\   : \n" + //
                    ".   ; /--`  '  | |' | /   /   |  .--. |  | : |   | .\\ :              \\   :   | \n" + //
                    ";   | ;  __ |  |   ,'.   ; ,. :,'_ /| :  . | .   : |: |              /  /   /  \n" + //
                    "|   : |.' .''  :  /  '   | |: :|  ' | |  . . |   |  \\ :              \\  \\   \\  \n" + //
                    ".   | '_.' :|  | '   '   | .; :|  | ' |  | | |   : .  |          ___ /   :   | \n" + //
                    "'   ; : \\  |;  : |   |   :    |:  | : ;  ; | :     |`-'         /   /\\   /   : \n" + //
                    "'   | '/  .'|  , ;    \\   \\  / '  :  `--'   \\:   : :           / ,,/  ',-    . \n" + //
                    "|   :    /   ---'      `----'  :  ,      .-./|   | :           \\ ''\\        ;  \n" + //
                    " \\   \\ .'                       `--`----'    `---'.|            \\   \\     .'   \n" + //
                    "  `---`                                        `---`             `--`-,,-'     \n" + //
                    "                                                                               ";
            logger.info(mural);
            System.exit(0);
        } catch (IOException e) {
            logger.severe("[Client] Failed to stop client with error: " + e.getMessage());
            System.exit(1);
        }
    }

    /**
     * Converts the {@link} Message to a byte array and sends it via the output
     * stream.
     * 
     * @param message the message to be sent to the connected to the server
     */
    public void transmitMessage(Message message) {
        try {
            output.write(message.toByteArray());
        } catch (IOException e) {
            logger.severe("[Client] Failed to send message to server with error: " + e.getMessage());
            System.exit(1);
        }
    }

    public void transmitMove(BoardField field) {
        Message moveMessage = new Message(Message.MessageType.TX_MOVE_ANSWER);
        moveMessage.setMoveAnswer(field);
        transmitMessage(moveMessage);
    }

    public void transmitGroupNumber(int groupNumber) {
        Message groupMessage = new Message(Message.MessageType.TX_GROUP_NUMBER);
        groupMessage.setGroupNumber(3);
        transmitMessage(groupMessage);
    }

    /**
     * The Main Game Loop of our ReversiXT Client
     */

    public void playReversiXT() {
        while (running) {
            handleMessage();
        }
        stop();
    }

    /**
     * Message handler that reacts to all of the received messages and passes
     * control to the corresponding logic.
     */
    public void handleMessage() {
        Message serverMessage = decodeMessage();

        switch (serverMessage.getType()) {
            case RX_PLAYING_BOARD -> receiveBoard(serverMessage);
            case RX_PLAYER_NUMBER -> receivePlayerNumber(serverMessage);
            case RX_MOVE_PROMPT -> sendMoveAnswer(serverMessage);
            case RX_MOVE -> receiveMove(serverMessage);
            case RX_DISQUALIFY -> receiveDisqualify(serverMessage);
            case RX_END_FIRST_PHASE -> receiveFirstPhaseEnding();
            case RX_END_SECOND_PHASE -> receiveSecondPhaseEnding();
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

    // ### MESSAGE RX FUNCTIONS ###

    public void receiveBoard(Message message) {
        boardString = message.getBoard();
    }

    public void receivePlayerNumber(Message message) {
        logger.info("" + algorithmSettings);

        board = new Board(boardString);
        board.setPlayerPlayingAsId(message.getPlayerID());

        moveHandler = new CachedMoveHandler(board);
        Evaluator.evaluateStatic(board);

        iterativeDeepening = new IterativeDeepening(moveHandler, algorithmSettings);
    }

    public void receiveMove(Message message) {
        switch (currentPhase) {
            case BUILDING -> receiveNormalMove(message.getMove());
            case ELIMINATION -> receiveBombMove(message.getMove());
        }
    }

    public void receiveNormalMove(Move move) {
        int row = move.getY(), column = move.getX();

        // update playing board with new stone
        // check that sent playerID is NOT OUR OWN playerID
        if (move.getPlayerID() != board.getPlayerPlayingAsId()) {
            BoardField field = board.get(row, column);

            field.setMessageContent(move.getSpecialStoneType().getValue());
            moveHandler.move(field, board.getPlayer(move.getPlayerID()));
        }
    }

    public void receiveBombMove(Move move) {
        logger.info("player " + move.getPlayerID() + " throwing bomb on x,y = " + move.getX() + "," + move.getY());

        BoardField field = board.get(move.getY(), move.getX());
        if (field.isAFieldOfAPlayer()) {
            int owner = field.getOwnerId();
            board.getPlayer(owner).removePosition(field);
        }

        moveHandler.throwBomb(board.getBombStrength(), board.get(move.getY(), move.getX()));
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

        bombHandler = new BombHandler(board);
    }

    public void receiveSecondPhaseEnding() {
        running = false;
    }

    /*
     * MESSAGE-SENDING FUNCTIONS
     */

    public void sendMoveAnswer(Message serverMessage) {
        switch (currentPhase) {
            case BUILDING -> sendNormalMove(serverMessage);
            case ELIMINATION -> sendBombMove(serverMessage);
        }
    }

    /**
     * (BUILDING Phase) Sends the best calculated move to the server and places it
     * on the board locally.
     * 
     * @param serverMessage the message from the server containing the move prompt
     */
    public void sendNormalMove(Message serverMessage) {
        long startTime = System.currentTimeMillis();
        long timeLimit = serverMessage.getTimeLimit();
        timer.setStartTime(startTime);
        timer.setTimeLimit(timeLimit);

        int depth = serverMessage.getMaximumSearchDepth();

        logger.info(String.format("time limit for move is %d ms., depth limit %d\n", timeLimit, depth));

        BoardField chosenMove = iterativeDeepening.get();

        moveHandler.getUndoStack().clear();

        if (chosenMove == null) {
            logger.info("[Client] This is fatal!! Received move prompt but minimax found no valid move! minimax="
                    + chosenMove);
            logger.info("[Client] Override stone count: " + board.getPlayerPlayingAs().getOverrideStoneCount()
                    + ", BombCount: " + board.getPlayerPlayingAs().getBombStoneCount());
            logger.info("[Client] Trying to make random move...");
            // board.print();

            // Backup implementation?
            try {
                chosenMove = returnBackupRandomMove(board.getPlayerPlayingAs(), startTime, timeLimit);
            } catch (TimeLimitExceeded e) {
                throw new RuntimeException(e);
            }
        }

        if (chosenMove.isFieldType(FieldType.CHOICE)) {
            int payload = Evaluator.evaluateChoice(board.getPlayerPlayingAs(), board);
            chosenMove.setMessageContent(payload);
        }

        transmitMove(chosenMove);

        moveHandler.move(chosenMove, board.getPlayerPlayingAs());

        logger.info("[Client] Move send. " + chosenMove);
    }

    private BoardField returnBackupRandomMove(Player player, long startTime, long timeLimit) throws TimeLimitExceeded {
        List<BoardField> randomValidMoves = moveHandler.getMoves(player);
        timer.checkTimeEx("returnBackupRandomMove: TimeLimitExceeded");
        BoardField randomMove = BoardUtilities.getRandomStone(randomValidMoves);

        if (randomValidMoves == null || randomValidMoves.isEmpty() || randomMove == null) {
            logger.severe(
                    "[Client](returnBackupRandomMove) Failed again. No Valid moves found, but there should be at least one!!!");
            stop();
        }

        logger.info("[Client] Recalculated valid moves: " + randomValidMoves);
        logger.info("[Client] Player positions: " + player.getPositions());
        logger.info("[Client] Calculated random backup move: " + randomMove);

        return randomMove;
    }

    /**
     * (ELIMINATION Phase) Sends the best calculated move to the server and placed
     * it on the board locally.
     * 
     * @param serverMessage the message from the server containing the move prompt
     */

    public void sendBombMove(Message serverMessage) {
        long startTime = System.currentTimeMillis();
        long timeLimit = serverMessage.getTimeLimit();
        timer.setStartTime(startTime);
        timer.setTimeLimit(timeLimit);

        if (board.getPlayerPlayingAs().getBombStoneCount() <= 0) {
            logger.info(
                    "[Client](sendBombMove): Received bomb move request, but there are apparently no bombs left to throw!");
            logger.info(
                    "[Client](sendBombMove): Throwing another bomb even though we think we shouldn't have one, without decreasing bomb count. This is a bug and should happen!!!");

            throwBomb(startTime, timeLimit);
        } else {
            throwBomb(startTime, timeLimit);
            board.getPlayerPlayingAs().decreaseBombCount();
        }
    }

    private void throwBomb(long startTime, long timeLimit) {
        BoardField bestBombPosition = bombHandler.search(startTime, timeLimit, timeLimit * 0.1);

        if (bestBombPosition == null) {
            logger.warning("bestBombPosition is null!");

            for (int row = 0; row < board.getHeight(); row++) {
                for (int column = 0; column < board.getWidth(); column++) {
                    BoardField boardField = board.get(row, column);

                    if (!boardField.isFieldType(FieldType.WALL)) {
                        bestBombPosition = boardField;
                    }
                }
            }
        }

        if (bestBombPosition != null) {
            bestBombPosition.setMessageContent(0);

            logger.info("[Client](throwBomb): Throwing bomb on " + bestBombPosition);

            // Sending message to server.
            transmitMove(bestBombPosition);

            // Throwing bomb local
            moveHandler.throwBomb(board.getBombStrength(), bestBombPosition);
        } else {
            logger.info("[Client](throwBomb): BestBombPosition is null");
        }
    }

    public void sendMessage(Message m) {
        try {
            output.write(m.toByteArray());
        } catch (IOException e) {
            logger.severe("[Client] Failed to send message to server with error: " + e.getMessage());
            System.exit(1);
        }
    }
}