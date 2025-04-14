package de.oth.networking;

import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;
import java.net.ServerSocket;

import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.BufferedReader;
import java.io.BufferedWriter;

public class Server {
    private ServerSocket serverSocket;
    private Socket clientSocket;

    private InputStreamReader inputStreamReader;
    private OutputStreamWriter outputStreamWriter;
    private BufferedReader bufferedReader;
    private BufferedWriter bufferedWriter;

    public void start(int port) {
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("server: server started successfully!");
            System.out.println("server: awaiting connection from client...");

            clientSocket = serverSocket.accept();
            System.out.println("server: client connected succesfully!");

            inputStreamReader = new InputStreamReader(clientSocket.getInputStream());
            outputStreamWriter = new OutputStreamWriter(clientSocket.getOutputStream());

            bufferedReader = new BufferedReader(inputStreamReader);
            bufferedWriter = new BufferedWriter(outputStreamWriter);

            // String msgFromClient = bufferedReader.readLine();

            // System.out.println("server: client sent message: " + msgFromClient);

            // if (msgFromClient.equals("hello server")) {
            // sendMessage("hello client");
            // } else {
            // sendMessage("unrecognised command");
            // }

        } catch (IOException e) {
            System.out.println("server: Failed to start server with error message: " + e);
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
            System.out.println("server: failed to send message to client with error: " + e);
        }
        return response;
    }

    public void sendScannerMessage() {
        try {
            Scanner sc = new Scanner(System.in);
            bufferedWriter.write(sc.nextLine());
            bufferedWriter.newLine();
            bufferedWriter.flush();
        } catch (IOException e) {
            System.out.println("server: failed to send message to client with error: " + e);
        }
    }

    public void stop() {
        try {
            serverSocket.close();
            clientSocket.close();
            inputStreamReader.close();
            outputStreamWriter.close();
        } catch (IOException e) {
            System.out.println("server: failed to stop server with error message: " + e);
        }
    }

    public static void main(String[] args) {
        Server server = new Server();
        server.start(7777);
        // server.sendMessage("010000000117");
        // server.sendMessage("02000000AB11111111");
        while(true) {
            server.sendScannerMessage();
        }
        // server.stop();
    }

}
