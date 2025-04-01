package de.oth.map;

import de.oth.utils.playerStone;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.ArrayList;

public class Map {

    private final char[][] map;
    private final HashMap<Integer, Integer> transitionList;
    // HashMap filled with the transitions. Key is the 1D-Value of the field and
    // value is the 1D-value of the target
    // This index is multiplied by 10 and the direction is added

    private ArrayList<Object> stoneList;

    private final int playerCount;

    private final int initialOverwrites;

    private final int initialBombs, bombStrength;

    private final int height, width;

    public Map(String fileName) {
        transitionList = new HashMap<>();
        stoneList = new ArrayList<>(); // meant to keep track of all the own stones
        // reading the map and specifications
        try (FileReader fileReader = new FileReader(fileName);
                BufferedReader bufferedReader = new BufferedReader(fileReader)) {

            // Read playerCount from Line 1
            playerCount = Integer.parseInt(bufferedReader.readLine().trim());
            // Read Overwrite Stones
            initialOverwrites = Integer.parseInt(bufferedReader.readLine().trim());

            String[] bombSpecs = bufferedReader.readLine().trim().split(" ");
            initialBombs = Integer.parseInt(bombSpecs[0]);
            bombStrength = Integer.parseInt(bombSpecs[1]);

            String[] dimension = bufferedReader.readLine().trim().split(" ");
            height = Integer.parseInt(dimension[0]);
            width = Integer.parseInt(dimension[1]);

            map = new char[height][width];

            // System.out.println(width + ", " + height);
            // filling the array with the map
            for (int row = 0; row < height; row++) {
                String[] line = bufferedReader.readLine().trim().split(" ");
                for (int col = 0; col < width; col++) {
                    if (line[col].charAt(0) == '1') {
                        stoneList.add(new playerStone(row, col));

                    }
                    map[row][col] = line[col].charAt(0);
                }
            }
            // Transitions are getting parsed and saved
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                String[] transitions = line.trim().split(" <-> ");

                String[] left = transitions[0].trim().split(" ");
                String[] right = transitions[1].trim().split(" ");
                // preparing the values for the HashMap
                int startX = Integer.parseInt(left[0]);
                int startY = Integer.parseInt(left[1]);
                int startDir = Integer.parseInt(left[2]);

                int endX = Integer.parseInt(right[0]);
                int endY = Integer.parseInt(right[1]);
                int endDir = Integer.parseInt(right[2]);
                // key is start in 1D * 10 + direction, value is goal in 1D * 10
                transitionList.put((startX + startY * width) * 10 + startDir, (endX + endY * width) * 10 + endDir);
                transitionList.put((endX + endY * width) * 10 + endDir, (startX + startY * width) * 10 + startDir);

            }
            System.out.println("Transitions: " + transitionList);

        } catch (IOException exception) {
            throw new Error(exception.getMessage());
        }

    }

    public HashMap<Integer, Integer> getTransitions() {
        return transitionList;
    }

    public int isTransition(int row, int col, int dir) {
        int key = 10 * (row * width + col) + dir;

        return transitionList.get(key); // returns number if a transition exists otherwise returns null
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
