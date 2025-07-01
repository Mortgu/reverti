package de.oth.networking;

import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.Evaluator;
import de.oth.board.Player;
import de.oth.board.types.FieldType;
import de.oth.game.AlgorithmSettings;
import de.oth.game.TimeLimitExceeded;
import de.oth.game.community.CommunityAnalyzer;
import de.oth.game.community.CommunityMove;
import de.oth.game.engine.BombEngine;
import de.oth.game.engine.IterativeDeepening;
import de.oth.move.CachedMoveHandler;
import de.oth.move.MoveHandler;
import de.oth.utils.BoardUtilities;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.HashSet;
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
    private CachedMoveHandler moveHandler;

    private IterativeDeepening iterativeDeepening;
    private BombEngine bombEngine;
    private CommunityAnalyzer communityAnalyzer;

    private final boolean moveSorting, alphaBetaEnabled, brsSort, killerHeuristik;

    public Client(boolean moveSorting, boolean alphaBetaEnabled, boolean brsSort, boolean killerHeuristik) {
        this.moveSorting = moveSorting;
        this.alphaBetaEnabled = alphaBetaEnabled;
        this.currentPhase = GamePhase.PLAYING;
        this.running = true;

        this.brsSort = brsSort;
        this.killerHeuristik = killerHeuristik;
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

        moveHandler = new CachedMoveHandler(board);
        Evaluator.evaluateStatic(board);

        communityAnalyzer = new CommunityAnalyzer(board, moveHandler);

        iterativeDeepening = new IterativeDeepening(moveHandler, new AlgorithmSettings(alphaBetaEnabled, moveSorting, killerHeuristik, brsSort, true),
                communityAnalyzer);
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

            field.setMessageContent(move.getSpecialStoneType().getValue());
            moveHandler.move(field, board.getPlayer(move.getPlayerID()));

            communityAnalyzer.expandCommunityWithMove(field, move.getPlayerID());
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

        bombEngine = new BombEngine(board);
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
            case ELIMINATION -> sendBombMove(serverMessage);
        }
    }

    /**
     * Selects a random valid move (for now), sends it to the server and paints the
     * board
     */
    public void sendNormalMove(Message serverMessage) {
        long startTime = System.currentTimeMillis();

        int depth = serverMessage.getMaximumSearchDepth();
        long timeLimit = serverMessage.getTimeLimit();

        logger.info(String.format("time limit for move is %d ms., depth limit %d\n", timeLimit, depth));

        BoardField chosenMove = iterativeDeepening.get(startTime, timeLimit);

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

        // Es ist wichtig, dass die Message gesendet wird, bevor der Move lokal gemacht
        // wird.
        Message answer = new Message(Message.MessageType.MOVE_ANSWER);
        answer.setMoveAnswer(chosenMove);
        sendMessage(answer);

        moveHandler.move(chosenMove, board.getPlayerPlayingAs());

        List<IterativeDeepening.Statistics> statistics = iterativeDeepening.getStatistics();
        String output = String.format(
                "currentDepth=%d || duration=%dms || avgBranching=%.2f || estimatedTime=%.2fms || timeLeft=%.2fms || buffer=%dms || timePerState=%dms ",
                statistics.get(statistics.size() - 1).depth(),
                statistics.get(statistics.size() - 1).lastDuration(),
                statistics.get(statistics.size() - 1).averageBranchingFactor(),
                statistics.get(statistics.size() - 1).estimatedTime(),
                (double) statistics.get(statistics.size() - 1).timeLeft(),
                (long) statistics.get(statistics.size() - 1).buffer(),
                statistics.get(statistics.size() - 1).timePerState());
        logger.info(output);

        logger.info("[Client] Move send. " + chosenMove);
        communityAnalyzer.expandCommunityWithMove(chosenMove, board.getPlayerPlayingAsId());

    }

    private BoardField returnBackupRandomMove(Player player, long startTime, long timeLimit) throws TimeLimitExceeded {
        List<BoardField> randomValidMoves = moveHandler.getMoves(player, 0, 0);
        if ((System.currentTimeMillis() - startTime) > timeLimit) {
            throw new TimeLimitExceeded("");
        }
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
     * Selects a random valid bomb (for now), sends it to the server and paints the
     * board
     */
    public void sendBombMove(Message serverMessage) {
        long timeLimit = serverMessage.getTimeLimit();
        long startTime = System.currentTimeMillis();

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
        BoardField bestBombPosition = bombEngine.search(startTime, timeLimit, timeLimit * 0.1);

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
            Message answer = new Message(Message.MessageType.MOVE_ANSWER);
            answer.setMoveAnswer(bestBombPosition);
            sendMessage(answer);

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