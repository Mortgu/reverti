package de.oth.map;

import de.oth.utils.Coordinate;
import de.oth.utils.Transition;
import de.oth.utils.TransitionGraph;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;

public class Map {

    private final char[][] map;
    private final TransitionGraph transitionGraph;

    private final int playerCount;
    private final int initialOverwrites;
    private final int initialBombs, bombStrength;
    private final int height, width;

    public Map(String fileName) {
        transitionGraph = new TransitionGraph();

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
                String[] right = transitions[1].trim().split(" ");

                int x1 = Integer.parseInt(left[0]);
                int y1 = Integer.parseInt(left[1]);
                int dir1 = Integer.parseInt(left[2]);

                int x2 = Integer.parseInt(right[0]);
                int y2 = Integer.parseInt(right[1]);
                int dir2 = Integer.parseInt(right[2]);

                transitionGraph.addTransition(x1, y1, dir1, x2, y2, dir2);
            }

        } catch (IOException exception) {
            throw new Error(exception.getMessage());
        }
    }

    public char getField(int row, int col) {
        return map[row][col];
    }

    public void printMap() {
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                System.out.print(getField(row, col) + " ");
            }
            System.out.println(" ");
        }
    }

    public void printTransition() {
        System.out.println("Übergänge von (8, 14, 2): " + this.getTransitionGraph().getTransitions(8, 14, 2));
        System.out.println("Übergänge von (1, 1, 6): " + this.getTransitionGraph().getTransitions(1, 1, 6));
    }

    public char[][] getMap() {
        return map;
    }

    public TransitionGraph getTransitionGraph() {
        return transitionGraph;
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
