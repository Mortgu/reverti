package de.oth.map;

import de.oth.utils.Coordinate;
import de.oth.utils.Transition;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;

public class Map {

    // TODO: set this back to final once valid moves algorithm is fully tested and working
    private char[][] map;
    private final HashMap<Transition, Transition> transitions;

    private final int playerCount;
    private final int initialOverwrites;
    private final int initialBombs, bombStrength;
    private final int height, width;

    public Map(String fileName) {
        transitions = new HashMap<>();

        try (FileReader fileReader = new FileReader(fileName);
                BufferedReader bufferedReader = new BufferedReader(fileReader)) {

            // Read playerCount from Line 1
            playerCount = Integer.parseInt(bufferedReader.readLine().trim());
            initialOverwrites = Integer.parseInt(bufferedReader.readLine().trim());

            String[] bombSpecs = bufferedReader.readLine().trim().split(" ");
            initialBombs = Integer.parseInt(bombSpecs[0]);
            bombStrength = Integer.parseInt(bombSpecs[1]);

            String[] dimension = bufferedReader.readLine().trim().split(" ");
            height = Integer.parseInt(dimension[0]);
            width = Integer.parseInt(dimension[1]);

            map = new char[height][width];

            //System.out.println(width + ", " + height);

            for (int row = 0; row < height; row++) {
                String[] line = bufferedReader.readLine().trim().split(" ");
                for (int col = 0; col < width; col++) {
                   map[row][col] = line[col].charAt(0);
                }
            }

            String line;
            while ((line = bufferedReader.readLine()) != null) {
                String[] transitions = line.trim().split(" <-> ");

                String[] left = transitions[0].trim().split(" ");
                String[] right = transitions[0].trim().split(" ");

                Transition direction1 = new Transition(
                        new Coordinate(Integer.parseInt(left[0]), Integer.parseInt(left[1])),
                        Integer.parseInt(left[2]));
                Transition direction2 = new Transition(
                        new Coordinate(Integer.parseInt(right[0]), Integer.parseInt(right[1])),
                        Integer.parseInt(right[2]));

                this.transitions.put(direction1, direction2);
                this.transitions.put(direction2, direction1);
            }

        } catch (IOException exception) {
            throw new Error(exception.getMessage());
        }
    }

    public HashMap<Transition, Transition> getTransitions() {
        return transitions;
    }

    public char getField(int row, int col) {
        return map[row][col];
    }

    // TODO: remove this function once valid moves algorithm is fully tested and working
    public void setField(int row, int col, char c) {
        map[row][col] = c;
    }

    public void printMap() {
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                System.out.print(getField(row, col) + " ");
            }
            System.out.println(" ");
        }
    }

    public int getPlayerCount() {
        return playerCount;
    }

    public int getInitialOverwrites() {
        return initialOverwrites;
    }

    public int getInitialBombs() {
        return initialBombs;
    }

    public int getBombStrength() {
        return bombStrength;
    }

    public int getHeight() {
        return height;
    }

    public int getWidth() {
        return width;
    }
}
