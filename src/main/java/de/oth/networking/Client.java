package de.oth.networking;

import java.io.IOException;
import java.net.Socket;

import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.BufferedReader;
import java.io.BufferedWriter;

public class Client {
   private Socket clientSocket;
   private InputStreamReader inputStreamReader;
   private OutputStreamWriter outputStreamWriter;
   private BufferedReader bufferedReader;
   private BufferedWriter bufferedWriter;

   public void connect(String ip, int port) {
      // String formattedIP;
      // if (ip.equals("localhost")) {
      // formattedIP = "127.0.0.1";
      // } else {
      // formattedIP = ip;
      // }

      try {
         // clientSocket = new Socket(formattedIP, port);
         clientSocket = new Socket(ip, port);
         System.out.println("client: client connected succesfully");

         inputStreamReader = new InputStreamReader(clientSocket.getInputStream());
         outputStreamWriter = new OutputStreamWriter(clientSocket.getOutputStream());

         bufferedReader = new BufferedReader(inputStreamReader);
         bufferedWriter = new BufferedWriter(outputStreamWriter);
      } catch (IOException e) {
         System.out.println("client: failed to connect to server with error: " + e);
      }
   }

   public void stop() {
      try {
         clientSocket.close();
         inputStreamReader.close();
         outputStreamWriter.close();
      } catch (IOException e) {
         System.out.println("client: failed to stop client with error: " + e);
      }
   }

   public String sendMessage(String msg) {
      String response = "";
      try {
         bufferedWriter.write(msg);
         bufferedWriter.newLine();
         bufferedWriter.flush();
         response = bufferedReader.readLine();
      } catch (IOException e) {
         System.out.println("client: failed to send message to server with error: " + e);
      }
      return response;
   }


   public void decodeBytes() {
      try {
         String bytes = bufferedReader.readLine();
         if (bytes != null) {
            System.out.println("client: server sent following bytes: " + bytes);

            MessageParser.MessageType type = MessageParser.getMessageType(bytes);
            System.out.println("type enum: " + type);

            int messageLength = MessageParser.getMessageLength(bytes);
            System.out.println("message length: " + messageLength);
         }
      } catch (IOException e) {
         System.out.println("client: failed to receive bytes from server with error: " + e);
      }
   }

   public static void main(String[] args) {
      Client client = new Client();
      client.connect("localhost", 7777);
      while (true) {
         client.decodeBytes();
      }
      // client.stop();
   }
}