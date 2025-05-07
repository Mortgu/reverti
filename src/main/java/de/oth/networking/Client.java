package de.oth.networking;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

import de.oth.Main;
import de.oth.board.*;
import de.oth.board.types.CharacterType;
import de.oth.move.MoveHandler;
import de.oth.move.TreeResult;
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

    String boardString;

    boolean running;

    public void connect(String ip, int port) {
        try {
            socket = new Socket(ip, port);
            System.out.println("[Client] Client connected successfully!");

            output = socket.getOutputStream();
            input = socket.getInputStream();
            currentPhase = GamePhase.PLAYING;
            running = true;

            Message message = new Message(Message.MessageType.GROUP_NUMBER);
            message.setGroupNumber(3);
            sendMessage(message);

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
            case MOVE_PROMPT -> sendMoveAnswer(serverMessage);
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

        // update playing board with new stone
        // check that sent playerID is NOT OUR OWN playerID
        if (move.getPlayerID() != boardManager.getPlayerPlayingAs().getId()) {
            int row = move.getY(), column = move.getX();

            System.out.printf("[Client] Player %d moving to x,y = %d,%d\n", move.getPlayerID(), column, row);

            BoardField field = board.get(row, column);
            field.getCharacterType().setServerByte(move.getSpecialStoneType().getValue());
            Main.getMoveHandler().move(field, move.getPlayerID());

            board.print();
        }
    }

    public void receiveBombMove(Move move) {
        System.out.println("player " + move.getPlayerID() + " throwing bomb on x,y = " + move.getX() + "," + move.getY());
        Main.getMoveHandler().throwBomb(Main.getBoardManager().getBoard().get(move.getY(), move.getX()));
    }

    public void receiveDisqualify(Message message) {
        BoardManager boardManager = Main.getBoardManager();
        Board board = boardManager.getBoard();

        running = false;

        board.getPlayer(message.getPlayerID()).setDisqualified(true);
        board.getPlayer(message.getPlayerID()).getPositions().clear();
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

    public void sendMoveAnswer(Message serverMessage) {
        switch (currentPhase) {
            case PLAYING -> sendNormalMove(serverMessage);
            case ELIMINATION -> sendBombMove();
        }

        //BoardUtilities.printMap(Main.getBoardManager().getMap());
    }

    /**
     * Selects a random valid move (for now), sends it to the server and paints the
     * board
     */
    public void sendNormalMove(Message serverMessage) {
        BoardManager boardManager = Main.getBoardManager();
        Board board = boardManager.getBoard();
        MoveHandler moveHandler = Main.getMoveHandler();

        Player playerPlayingAs = boardManager.getPlayerPlayingAs();
        int playerId = playerPlayingAs.getId();

        HashSet<BoardField> playerPositions = playerPlayingAs.getPositions();
        System.out.println("[Client] Player " + playerId + " with " + playerPositions.size() + " positions!");
        System.out.println("[Client] Positions: " + playerPositions);

        HashSet<BoardField> moves = moveHandler.getMoves(playerId, playerPositions);

        System.out.println("[Client] Overrides " + playerPlayingAs.getOverrideStoneCount());
        System.out.println("[Client] " + moves.size() + " valid positions.");
        System.out.println("[Client] Valid positions: " + moves);

        //TreeResult bestMove = moveHandler.minimax(serverMessage.getMaximumSearchDepth(), boardManager.getPlayerPlayingAs(), moveHandler);
        BoardField bestMove = BoardUtilities.getRandomStone(moves);
        System.out.println("[Client] " + bestMove);

        if (bestMove != null) {
            Message moveAnswer = new Message(Message.MessageType.MOVE_ANSWER);
            moveAnswer.setMoveAnswer(bestMove);
            sendMessage(moveAnswer);

            System.out.println("[Client] Player " + playerId + " moving to (x, y) = " + bestMove.getColumn() + "," + bestMove.getRow());
            moveHandler.move(bestMove, playerId);

            board.print();
            System.out.println(board.getPlayer(playerId).getPositions());
        }

        for (BoardField position : board.getPositionsOf(playerId)) {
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
        BoardManager boardManager = Main.getBoardManager();
        Board board = boardManager.getBoard();

        Player playingAs = boardManager.getPlayerPlayingAs();
        int playerId = playingAs.getId();

        System.out.println("sending elimination move");
        if (board.getBombCount() > 0) {
            BoardField randomBombPosition = Main.getMoveHandler().getRandomBombPosition();

            Message bombMessageAnswer = new Message(Message.MessageType.MOVE_ANSWER);
            bombMessageAnswer.setMoveAnswer(randomBombPosition);

            System.out.println("[Client] Player " + playerId + " throwing bomb on (x, y) = " + randomBombPosition.getColumn() + "," + randomBombPosition.getRow());

            sendMessage(bombMessageAnswer);
            Main.getMoveHandler().throwBomb(randomBombPosition);

        } else {
            System.out.println("no bombs left to throw! bye!");
            System.exit(0);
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
    // TODO: IS THIS NEEDED?
    /*public Move.SpecialStoneType getSpecialStoneType(Stone stone) {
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
    }*/
}