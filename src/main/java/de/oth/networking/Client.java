package de.oth.networking;

import java.net.Socket;

import java.io.OutputStream;
import java.io.InputStream;

import java.io.IOException;

public class Client {
   private Socket socket;
   private OutputStream output;
   private InputStream input;

   public enum GamePhase {
      BUILDING,    // Phase 1
      ELIMINATION, // Phase 2
   }

   public GamePhase currentPhase;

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
         currentPhase = GamePhase.BUILDING;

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

   public void sendMessage(Message message) {
      // construct header
      // header consists of 1 byte for type and 4 bytes of length

      try {
         output.write(message.toByteArray());
         // input.read(response);
      } catch (IOException e) {
         System.out.println("client: failed to send message to server with error: " + e);
      }
      // return response;
   }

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

   // public static void main(String[] args) {
   //    Client client = new Client();
   //    client.connect("localhost", 7777);
   //    // client.decodeMessage();
   //    Message myMessage = new Message(Message.MessageType.GROUP_NUMBER, 50);
   //    myMessage.setGroupNumber(3);
   //    client.sendMessage(myMessage);

   //    // client.stop();
   // }
}