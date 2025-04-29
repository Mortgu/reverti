package de.oth.utils;

import de.oth.board.BoardField;
import de.oth.board.Stone;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;

public class BoardUtilities {

    // [row, column]
    public static int[] directionToDelta(int direction) {
        int delta_column = 0, delta_row = 0;

        switch (direction) {
            case 0:
                delta_row = -1;
                break; // UP
            case 1:
                delta_column = 1;
                delta_row = -1;
                break; // UP RIGHT
            case 2:
                delta_column = 1;
                break; // RIGHT
            case 3:
                delta_column = 1;
                delta_row = 1;
                break; // DOWN RIGHT
            case 4:
                delta_row = 1;
                break; // DOWN
            case 5:
                delta_column = -1;
                delta_row = 1;
                break; // DOWN LEFT
            case 6:
                delta_column = -1;
                break; // LEFT
            case 7:
                delta_column = -1;
                delta_row = -1;
                break; // UP LEFT
        }

        return new int[]{ delta_row, delta_column };
    }

    // [row, column]
    public static int deltaToDirection(int[] deltaDirection) {
        String deltaDirectionString = Arrays.toString(deltaDirection);
        return switch (deltaDirectionString) {
            case "[-1, 0]" -> 0; // UP
            case "[-1, 1]" -> 1; // UP RIGHT
            case "[0, 1]" -> 2; // RIGHT
            case "[1, 1]" -> 3; // DOWN RIGHT
            case "[1, 0]" -> 4; // DOWN
            case "[1, -1]" -> 5; // DOWN LEFT
            case "[0, -1]" -> 6; // LEFT
            case "[-1, -1]" -> 7; // UP LEFT
            default -> -1;
        };
    }

    public static String mapDirection(int[] deltaDirection) {
        String deltaDirectionString = Arrays.toString(deltaDirection);
        return switch (deltaDirectionString) {
            case "[-1, 0]" -> "UP";
            case "[-1, 1]" -> "UP RIGHT";
            case "[0, 1]" -> "RIGHT";
            case "[1, 1]" -> "DOWN RIGHT";
            case "[1, 0]" -> "DOWN";
            case "[1, -1]" -> "DOWN LEFT";
            case "[0, -1]" -> "LEFT";
            case "[-1, -1]" -> "UP LEFT";
            default -> "Direction not found.";
        };
    }

    // private String mapDirection(int direction) {
    //     return mapDirection(directionToDelta(direction));
    // }

    public static int[] invertDeltaDirection(int[] deltaDirection) {
        return Arrays.stream(deltaDirection).map(e -> e * (-1)).toArray();
    }

    public static int invertDirection(int direction) {
        int[] deltaDirection = directionToDelta(direction);
        return deltaToDirection(invertDeltaDirection(deltaDirection));
    }

    public static HashSet<Stone> getPlayerPositions(int playerIdentifier, char[][] map) {
        HashSet<Stone> positions = new HashSet<>();

        for (int row = 0; row < map.length; row++) {
            for (int column = 0; column < map[0].length; column++) {
                if (Character.isDigit(map[row][column]) && Character.getNumericValue(map[row][column]) == playerIdentifier) {
                    positions.add(new Stone(row, column));
                }
            }
        }

        return positions;
    }

    public static void printMap(char[][] map) {
        for (int row = 0; row < map.length; row++) {
            for (int column = 0; column < map[0].length; column++) {
                System.out.print(map[row][column] + " ");
            }
            System.out.println(" ");
        }
    }

    public static BoardField getRandomStone(HashSet<BoardField> fields) {
        if (fields == null || fields.isEmpty()) return null;

        int randomIndex = new Random().nextInt(fields.size());
        int i = 0;
        for (BoardField field : fields) {
            if (i == randomIndex) {
                return field;
            }
            i++;
        }
        return null;
    }
}
