package de.oth;

import de.oth.networking.Client;
import de.oth.utils.ArgumentUtilities;

import java.util.HashMap;

public class Main {

    // Key = argument id (-p, -h, ...), Value = value
    private static HashMap<String, String> arguments;

    public static void main(String[] args) {
        // handle command line arguments
        arguments = ArgumentUtilities.parseProgrammOption(args);

        String IP = arguments.getOrDefault("-h", "localhost");
        int port = Integer.parseInt(arguments.getOrDefault("-p", "7777"));

        System.out.println("IP: " + IP);
        System.out.println("port: " + port);
        Client client = new Client();
        client.connect(IP, port);
        client.destroyYourEnemies();
    }

    public static String getProgramArgument(String key) {
        return arguments.getOrDefault(key, null);
    }

    public static HashMap<String, String> getArguments() {
        return arguments;
    }
}
