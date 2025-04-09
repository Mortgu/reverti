package de.oth.utils;

import java.util.Arrays;

public class BoardUtilities {

    public boolean inBounds(int x, int y, int width, int height) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    public static int[] directionToDelta(int direction) {
        int delta_x = 0, delta_y = 0;

        switch (direction) {
            case 0:
                delta_y = -1;
                break; // UP
            case 1:
                delta_x = 1;
                delta_y = -1;
                break; // UP RIGHT
            case 2:
                delta_x = 1;
                break; // RIGHT
            case 3:
                delta_x = 1;
                delta_y = 1;
                break; // DOWN RIGHT
            case 4:
                delta_y = 1;
                break; // DOWN
            case 5:
                delta_x = -1;
                delta_y = 1;
                break; // DOWN LEFT
            case 6:
                delta_x = -1;
                break; // LEFT
            case 7:
                delta_x = -1;
                delta_y = -1;
                break; // UP LEFT
        }

        return new int[]{delta_x, delta_y};
    }

    public static int deltaToDirection(int[] deltaDirection) {
        String deltaDirectionString = Arrays.toString(deltaDirection);
        return switch (deltaDirectionString) {
            case "[0, -1]" -> 0; // UP
            case "[1, -1]" -> 1; // UP RIGHT
            case "[1, 0]" -> 2; // RIGHT
            case "[1, 1]" -> 3; // DOWN RIGHT
            case "[0, 1]" -> 4; // DOWN
            case "[-1, 1]" -> 5; // DOWN LEFT
            case "[-1, 0]" -> 6; // LEFT
            case "[-1, -1]" -> 7; // UP LEFT
            default -> -1;
        };
    }

    public static String mapDirection(int[] deltaDirection) {
        String deltaDirectionString = Arrays.toString(deltaDirection);
        return switch (deltaDirectionString) {
            case "[0, -1]" -> "UP";
            case "[1, -1]" -> "UP RIGHT";
            case "[1, 0]" -> "RIGHT";
            case "[1, 1]" -> "DOWN RIGHT";
            case "[0, 1]" -> "DOWN";
            case "[-1, 1]" -> "DOWN LEFT";
            case "[-1, 0]" -> "LEFT";
            case "[-1, -1]" -> "UP LEFT";
            default -> "Direction not found.";
        };
    }

    private String mapDirection(int direction) {
        return mapDirection(directionToDelta(direction));
    }

    public static int[] invertDeltaDirection(int[] deltaDirection) {
        return Arrays.stream(deltaDirection).map(e -> e * (-1)).toArray();
    }

    public static int invertDeltaDirection(int direction) {
        int[] deltaDirection = invertDeltaDirection(directionToDelta(direction));
        return deltaToDirection(deltaDirection);
    }

}
