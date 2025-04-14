package de.oth.networking;

import java.net.Socket;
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

   public byte[] sendMessage(byte[] msg) {
      byte[] response = { 0x00 };
      try {
         output.write(msg);
         input.read(response);
      } catch (IOException e) {
         System.out.println("client: failed to send message to server with error: " + e);
      }
      return response;
   }

   public void decodeMessage() {
      try {
         byte[] serverMessage = new byte[2650];
         // byte[] messageHeader = new byte[5];
         input.read(serverMessage);

         System.out.println("client: server sent following bytes: " + MessageParser.byteArrayToString(serverMessage));

         MessageParser.MessageType type = MessageParser.getMessageType(serverMessage);
         System.out.println("type enum: " + type);

         int messageLength = MessageParser.getMessageLength(serverMessage);
         System.out.println("message length: " + messageLength);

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

         char[][] board = MessageParser.getBoard(serverMessage);
         System.out.println("board:");
         for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 2; col++) {
               System.out.print(board[row][col] + " ");
            }
            System.out.println();
         }
      } catch (IOException e) {
         System.out.println("client: failed to receive bytes from server with error: " + e);
      }
   }

   public static void main(String[] args) {
      Client client = new Client();
      client.connect("localhost", 7777);
      client.decodeMessage();
      client.stop();
   }
}