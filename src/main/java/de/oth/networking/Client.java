package de.oth.networking;

import java.net.Socket;

import de.oth.networking.MessageParser.MessageType;

import java.io.OutputStream;
import java.io.InputStream;

import java.io.IOException;

public class Client {
   private Socket socket;
   private OutputStream output;
   private InputStream input;

   public void connect(String ip, int port) {
      // String formattedIP;
      // if (ip.equals("localhost")) {
      // formattedIP = "127.0.0.1";
      // } else {
      // formattedIP = ip;
      // }

      try {
         // socket = new Socket(formattedIP, port);
         socket = new Socket(ip, port);
         System.out.println("client: client connected succesfully");

         output = socket.getOutputStream();
         input = socket.getInputStream();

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

   public void sendMessage(MessageParser.MessageType type, int length, byte[] content) {
      // construct header
      // header consists of 1 byte for type and 4 bytes of length
      byte[] message = new byte[length + 5];
      message[0] = (byte) (type.ordinal() + 1);
      for (int i = 0; i < 4; i++) {
         message[i + 1] = (byte) (length & (0xFF000000 >> (i * 8)));
      }

      // construct content
      for (int i = 0; i < length; i++) {
         message[i + 5] = content[i];
      }

      try {
         output.write(message);
         // input.read(response);
      } catch (IOException e) {
         System.out.println("client: failed to send message to server with error: " + e);
      }
      // return response;
   }

   public MessageParser.MessageType decodeMessage() {
      byte[] serverMessage = new byte[2650];
      try {
         input.read(serverMessage);

         // int groupNumber = MessageParser.getGroupNumber(serverMessage);
         // System.out.println("group number: " + groupNumber);
         // int timeLimit = MessageParser.getTimeLimit(serverMessage);
         // int searchDepth = MessageParser.getMaximumSearchDepth(serverMessage);
         // System.out.println("time limit: " + timeLimit + " ms");
         // System.out.println("search depth: " + searchDepth);

         // int[] rowCol = MessageParser.getRowColumn(serverMessage);
         // System.out.println("stone at x, y = " + rowCol[1] + ", " + rowCol[0]);
         // int playerMoveID = MessageParser.getMovePlayerID(serverMessage);
         // System.out.println("from player no. " + playerMoveID);

         // MessageParser.SpecialStoneType specialStone =
         // MessageParser.getSpecialStone(serverMessage);
         // switch (specialStone) {
         // case NORMAL:
         // System.out.println("Player No");
         // break;

         // default:
         // break;
         // }

         // char[][] board = MessageParser.getBoard(serverMessage);
         // System.out.println("board:");

         // for (int row = 0; row < 2; row++) {
         // for (int col = 0; col < 2; col++) {
         // System.out.print(board[row][col] + " ");
         // }
         // System.out.println();
         // }
      } catch (IOException e) {
         System.out.println("client: failed to receive bytes from server with error: " + e);
      }

      System.out.println("client: server sent following bytes: " + MessageParser.byteArrayToString(serverMessage));

      MessageParser.MessageType type = MessageParser.getMessageType(serverMessage);
      System.out.println("type enum: " + type);

      int messageLength = MessageParser.getMessageLength(serverMessage);
      System.out.println("message length: " + messageLength);

      return type;
   }

   public static void main(String[] args) {
      Client client = new Client();
      client.connect("localhost", 7777);
      // client.decodeMessage();
      byte[] content = new byte[1];
      content[0] = (byte) 0x04;
      client.sendMessage(MessageType.GROUP_NUMBER, 1, content);
      MessageParser.MessageType type = MessageType.START;
      while (type != MessageType.DISQUALIFY) {
         type = client.decodeMessage();
      }

      // client.stop();
   }
}