package de.oth.map;

import de.oth.utils.Coordinate;
import de.oth.utils.Transition;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;

public class Map {

    private final LinkedHashMap<Integer, Field> map;
    private final HashMap<Transition, Transition> transitions;

    private final int playerCount;
    private final int initialOverwrites;
    private final int initialBombs, bombStrength;
    private final int height, width;

    public Map(String fileName) {
        map = new LinkedHashMap<>();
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

            for (int y = 0; y < height; y++) {
                String[] line = bufferedReader.readLine().trim().split(" ");

                for (int x = 0; x < width; x++) {
                    Coordinate coordinate = new Coordinate(x, y);
                    Field field = new Field(line[x].charAt(0), coordinate);

                    map.put(coordinate.hashCode(), field);
                 // System.out.println("added: (" + coordinate.getX() + ", " + coordinate.getY() + ") with hashCode = " + coordinate.hashCode() + " and type = " + line[j].charAt(0));
                }
            }

            String line;
            while ((line = bufferedReader.readLine()) != null) {
                String[] transitions = line.trim().split(" <-> ");

                String[] left = transitions[0].trim().split(" ");
                String[] right = transitions[0].trim().split(" ");

                Transition direction1 = new Transition(
                        new Coordinate(Integer.parseInt(left[0]), Integer.parseInt(left[1])), Integer.parseInt(left[2]));
                Transition direction2 = new Transition(
                        new Coordinate(Integer.parseInt(right[0]), Integer.parseInt(right[1])), Integer.parseInt(right[2]));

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

    public char getField(int x, int y) {
        Coordinate coordinate = new Coordinate(x, y);
        return map.get(coordinate.hashCode()) != null ? map.get(coordinate.hashCode()).getType() : '\0';
    }

    public char getField(Coordinate coordinate) {
        //System.out.println("get Field " + coordinate.getX() + ", " + coordinate.getY());
        return map.get(coordinate.hashCode()).getType();
    }

    public void printMap() {
        for (int x = 0; x <= width - 1; x++) {
            for (int y = 0; y <= height - 1; y++) {
                //System.out.println("(" + x + ", " + y + ")");
                System.out.print(getField(x, y));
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
