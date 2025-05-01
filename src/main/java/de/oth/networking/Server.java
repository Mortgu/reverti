package de.oth.networking;

import java.net.ServerSocket;
import java.net.Socket;

import java.io.OutputStream;
import java.io.InputStream;

import java.io.IOException;

public class Server {
    private ServerSocket serverSocket;
    private Socket clientSocket;

    private OutputStream output;
    private InputStream input;

    public void start(int port) {
        try {
            serverSocket = new ServerSocket(port);
            //System.out.println("server: server started successfully!");
            //System.out.println("server: awaiting connection from client...");

            clientSocket = serverSocket.accept();
            //System.out.println("server: client connected succesfully!");

            output = clientSocket.getOutputStream();
            input = clientSocket.getInputStream();

        } catch (IOException e) {
            //System.out.println("server: Failed to start server with error message: " + e);
        }
    }

    public byte[] sendMessage(byte[] msg) {
        byte[] response = { 0x00 };
        try {
            output.write(msg);
            input.read(response);
        } catch (IOException e) {
            //System.out.println("client: failed to send message to server with error: " + e);
        }
        return response;
    }

    public void decodeMessage() {
        try {
            byte[] clientMessage = new byte[2650];
            input.read(clientMessage);
            System.out
                    .println("server: client sent following bytes: " + MessageParser.byteArrayToString(clientMessage));
        } catch (IOException e) {
            //System.out.println("client: failed to receive bytes from server with error: " + e);
        }
    }

    public void stop() {
        try {
            serverSocket.close();
            clientSocket.close();
            output.close();
            input.close();
        } catch (IOException e) {
            //System.out.println("server: failed to stop server with error message: " + e);
        }
    }

    public static void main(String[] args) {
        Server server = new Server();
        server.start(7777);
        // group number message
        // byte[] msg = { (byte) 0x01, (byte) 0x00, (byte) 0x00, (byte) 0xab, (byte)
        // 0x64, (byte) 0x03 };
        // move prompt message
        // byte[] msg = { (byte) 0x04, (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte)
        // 0x05, (byte) 0x00, (byte) 0x00, (byte) 0xea, (byte) 0x60, (byte) 0x00};

        // move message
        // player 2 sets stone on bomb field x,y = 2,0
        // byte[] msg = { (byte) 0x06, (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x06, (byte) 0x00, (byte) 0x02,
        //         (byte) 0x00, (byte) 0x00, (byte) 0x14, (byte) 0x02 };

        // map message
        // 2*2 map with 2 line feeds
        // byte[] msg = { (byte) 0x02, (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte)
        // 0x06, (byte) 0x61, (byte) 0x62,
        // (byte) 0x0A, (byte) 0x63, (byte) 0x64, (byte) 0x0A };

        // server.sendMessage(msg);
        server.decodeMessage();
        server.stop();
    }

}