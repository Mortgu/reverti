package de.oth.board;

import de.oth.exceptions.TimeLimitExceeded;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class EvaluatorTester {

    public static void main(String[] args) throws TimeLimitExceeded, IOException {
        String mapString;
        boolean readFromFile = false;
        if (!readFromFile) {
            mapString = "2\n" +
                    "0\n" +
                    "0 0\n" +
                    "15 15\n" +
                    "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
                    "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
                    "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
                    "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
                    "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
                    "0 0 0 0 0 2 2 0 0 0 0 0 0 0 0 \n" +
                    "0 0 0 0 2 1 1 1 0 0 0 0 0 0 0 \n" +
                    "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
                    "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
                    "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
                    "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
                    "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
                    "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
                    "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 \n" +
                    "0 0 0 0 0 0 0 0 0 0 0 0 0 0 0\n";
        } else {
            mapString = Files.readString(Paths.get(
                    "/Users/finnnubler/Programmieren/Codes/4. Semester/ZOCK/revxt-ss25-g03/maps/testingMaps/2025_rwth_g6_2_pikatchu.map"));
        }

        Board board = new Board(mapString);
        Evaluator.evaluateStatic(board);

        board.setPlayerPlayingAsId(1);
        System.out.println(Evaluator.canBeTaken(board.getPlayerPlayingAs(), board.get(6, 5), board)[0]);
        System.out.println(Evaluator.canBeTaken(board.getPlayerPlayingAs(), board.get(6, 5), board)[1]);

    }

}
