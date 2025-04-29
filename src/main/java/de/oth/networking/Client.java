package de.oth.networking;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import de.oth.Main;
import de.oth.board.BoardManager;
import de.oth.board.Stone;
import de.oth.manager.move.MoveManager;
import de.oth.utils.BoardUtilities;

import java.util.HashSet;

public class Client {
   private Socket socket;
   private OutputStream output;
   private InputStream input;


    public enum GamePhase {
      BUILDING, // Phase 1
      ELIMINATION, // Phase 2
   }

   public GamePhase currentPhase;

   String boardString;

   int playerID;
   boolean running;

   public void connect(String ip, int port) {
      try {
         socket = new Socket(ip, port);
         System.out.println("client: client connected succesfully");

         output = socket.getOutputStream();
         input = socket.getInputStream();
         currentPhase = GamePhase.BUILDING;
         running = true;

         Message myMessage = new Message(Message.MessageType.GROUP_NUMBER);
         myMessage.setGroupNumber(3);
         sendMessage(myMessage);

      } catch (IOException e) {
         System.out.println("client: failed to connect to server with error: " + e);
      }
   }

   public void stop() {
      try {
         socket.close();
         output.close();
         input.close();
      } catch (IOException e) {
         System.out.println("client: failed to stop client with error: " + e);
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
         default -> { }
      }
   }

   public void sendMessage(Message message) {
      // construct header
      // header consists of 1 byte for type and 4 bytes of length

      try {
         output.write(message.toByteArray());
      } catch (IOException e) {
         System.out.println("client: failed to send message to server with error: " + e);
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
         System.out.println(
               "client: server sent following message header: "
                     + MessageParser.byteArrayToString(serverMessage.toByteArray()));
         int messageLength = serverMessage.getLength();
         System.out.println("client: content length is: " + messageLength);

         messageContentBytes = new byte[messageLength];
         input.readNBytes(messageContentBytes, 0, messageLength);
         System.out.println("client: OK. successfully read " + messageLength + " bytes");
         serverMessage.setMessageContent(messageContentBytes);
         System.out
               .println(
                     "client: server sent following bytes fully: "
                           + MessageParser.byteArrayToString(serverMessage.toByteArray()));
      } catch (IOException e) {
         System.out.println("client: failed to receive bytes from server with error: " + e);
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
      Main.setMoveManager(new MoveManager(Main.getBoardManager().getBoard()));

      //TreeResult result =  Main.getMoveManager().minimax(3, playerID);
      //System.out.println(result);
   }

   public void receiveMove(Message m) {
      Move otherPlayerMove = m.getMove();
      switch (currentPhase) {
         case BUILDING -> receiveNormalMove(otherPlayerMove);
         case ELIMINATION -> receiveBombMove(otherPlayerMove);
      }

      // TODO: When client is called without a flag. Map should not be printed!
      //BoardUtilities.printMap(Main.getBoardManager().getMap());
   }

   public void receiveNormalMove(Move move) {
      // update playing board with new stone
      // check that sent playerID is NOT OUR OWN playerID
      if (move.getPlayerID() != playerID) {
         System.out.println("player " + move.getPlayerID() + " moving to x,y = "
               + move.getX() + "," + move.getY());
         System.out.println("client: updating map with move..");
        // Stone stone = new Stone(move.getY(), move.getX(), Main.getBoardManager().);
         //Main.getMoveManager().move(stone, playerID, Main.getBoardManager().getMap());
         System.out.println("board after adding move:");
      }
   }

   public void receiveBombMove(Move move) {
      System.out
            .println("player " + move.getPlayerID() + " throwing bomb on x,y = "
                  + move.getX() + "," + move.getY());
      Main.getMoveManager().throwBomb(move);
   }

   public void receiveDisqualify(Message m) {
      System.out.println("player " + m.getPlayerID() + " has been disqualified!");
      running = false;
   }

   public void receiveFirstPhaseEnding() {
      System.out.println("Building phase has ended! Bomb phase starts now!");
      currentPhase = GamePhase.ELIMINATION;
   }

   public void receiveSecondPhaseEnding() {
      System.out.println("Elimination phase has ended! Game is over now!");
      running = false;
   }

   /*
    * MESSAGE-SENDING FUNCTIONS
    */

   public void sendMoveAnswer() {
      switch (currentPhase) {
         case BUILDING -> sendNormalMove();
         case ELIMINATION -> sendBombMove();
      }

      //BoardUtilities.printMap(Main.getBoardManager().getMap());
   }

   /**
    * Selects a random valid move (for now), sends it to the server and paints the
    * board
    */
   public void sendNormalMove() {
      System.out.println("sending building move");
      //HashSet<Stone> validMoves = Main.getMoveManager().calculateValidMoves(playerID, Main.getBoardManager().getCurrentPlayerPositions());
      /*System.out.println("valid moves: " + validMoves);

      Stone randomValidStone = BoardUtilities.getRandomStone(validMoves);
      System.out.println("you have " + Main.getBoardManager().getOverwriteStoneCount() + " overwrite stone for this move!");
      if (randomValidStone.isNeedOverwriteStone()) {
         Main.getBoardManager().decreaseOverwriteStoneCount();
      }

      Move.SpecialStoneType specialStoneType = getSpecialStoneType(randomValidStone);
      Move randomMove = new Move(randomValidStone.getColumn(), randomValidStone.getRow(),
            specialStoneType, playerID);

      Message moveAnswer = new Message(Message.MessageType.MOVE_ANSWER);
      moveAnswer.setMoveAnswer(randomMove);

      sendMessage(moveAnswer);

     // Stone stone = new Stone(randomMove.getY(), randomMove.getX(), Main.getBoardManager().);
      //Main.getMoveManager().move(stone, playerID, Main.getBoardManager().getMap());

      System.out.println(
            "player " + playerID + " moving to x,y = " + randomValidStone.getColumn()
                  + "," + randomValidStone.getRow());
*/
      System.out.println("board after adding valid random stone:");

   }

   /**
    * Selects a random valid bomb (for now), sends it to the server and paints the
    * board
    */
   public void sendBombMove() {
      System.out.println("sending elimination move");
      if (Main.getBoardManager().getBombCount() > 0) {
         Stone randomBomb = Main.getMoveManager().randomBomb();
         Move bombMove = new Move(randomBomb.getColumn(), randomBomb.getRow(),
               Move.SpecialStoneType.NORMAL, playerID);
         Message bombMessageAnswer = new Message(Message.MessageType.MOVE_ANSWER);
         bombMessageAnswer.setMoveAnswer(bombMove);
         System.out.println(
               "player " + playerID + " throwing bomb on x,y = " + randomBomb.getColumn()
                     + "," + randomBomb.getRow());
         sendMessage(bombMessageAnswer);
         Main.getMoveManager().throwBomb(bombMove);
      } else {
         System.out.println("no bombs left to throw!");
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
            result.setValue((Main.getBoardManager().getPlayerIdentifier() % Main.getBoardManager().getPlayerCount()) + 1); // always swap with p2
            break;
         default:
            result = Move.SpecialStoneType.NORMAL;
            break;
      }
      return result;
   }
}