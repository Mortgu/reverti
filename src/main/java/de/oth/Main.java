package de.oth;

import de.oth.board.Board;
import de.oth.game.AlgorithmSettings;
import de.oth.move.CachedMoveHandler;
import de.oth.networking.Client;

import java.util.logging.ConsoleHandler;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {

    /*
     * -h = help
     * -i = host/ip
     * -p = port
     *
     * -n = disables move sorting
     * -ab = disables alpha-beta pruning
     *
     * -q = quite mode/no console outputs
     */

    public static void main(String[] args) {
        AlgorithmSettings algorithmSettings = new AlgorithmSettings();

        // handle command line arguments
        String IP = "localhost";
        int port = 7777;

        // LOGGER CONFIG START
        Logger logger = Logger.getLogger("Bob");
        System.setProperty("java.util.logging.SimpleFormatter.format", "|%1$tT| %5$s%n");
        logger.setUseParentHandlers(false);
        logger.setLevel(Level.FINE);
        ConsoleHandler consoleHandler = new ConsoleHandler();
        consoleHandler.setLevel(Level.FINE);
        logger.addHandler(consoleHandler);
        // LOGGER CONFIG END

        if (args.length > 0) {
            for (int i = 0; i < args.length; i++) {
                String currentArg = args[i];
                if (currentArg.startsWith("-")) {
                    switch (currentArg) {
                        case "-h":
                            printHelp();
                            return;
                        case "-i":
                            IP = args[i + 1];
                            break;
                        case "-p":
                            port = Integer.parseInt(args[i + 1]);
                            break;
                        case "-n":
                            algorithmSettings.setMoveSortingEnabled(false);
                            break;
                        case "-ab":
                            algorithmSettings.setPruningEnabled(false);
                            break;
                        case "-q":
                            logger.setLevel(Level.OFF);
                            consoleHandler.setLevel(Level.OFF);
                            break;
                        case "-brs":
                            algorithmSettings.setBrsEnabled(false);
                            break;
                        case "-kh":
                            algorithmSettings.setKillerHeuristikEnabled(false);
                            break;
                        case "-dpm":
                            algorithmSettings.setPassMovesEnabled(false);
                            break;
                        case "-d":
	                        logger.setLevel(Level.FINER);
                            consoleHandler.setLevel(Level.FINER);
	                        break;
                        default:
                            logger.info("Not a valid parameter!");
                            printHelp();
                            break;
                    }
                }
            }
        }

        Client client = new Client(algorithmSettings);
        client.connect(IP, port);
        client.playReversiXT();
    }

    public static void printHelp() {
        System.out.println("--- Available parameters ---\n");
        System.out.println("-i\tThe IP address of the server that the client connects to (default: localhost)");
        System.out.println("-p\tThe port of the server that the client connects to (default: 7777)");
        System.out.println("-q\tSupress ALL console outputs to improve performance (default: false)");
        System.out.println("-ab\tDisable alpha beta pruning in minimax (default: false)");
        System.out.println("-n\tDisable move sorting in minimax (default: false)");
        System.out.println("-h\tShow this help message");
    }
}
