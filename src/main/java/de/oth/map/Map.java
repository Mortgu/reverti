package de.oth.map;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Map {

    private final int rows, columns;
    private final int width, height;
    private final char[][] map;

    private final int playerCount, initialOverwriteStones, initialBombs, bombStrength;

    public Map(String fileName) {
        try (FileReader fileReader = new FileReader(fileName);
             BufferedReader bufferedReader = new BufferedReader(fileReader)) {

            this.playerCount = Integer.parseInt(bufferedReader.readLine().trim());
            this.initialOverwriteStones = Integer.parseInt(bufferedReader.readLine().trim());

            String[] bombStats = bufferedReader.readLine().trim().split(" ");
            this.initialBombs = Integer.parseInt(bombStats[0]);
            this.bombStrength = Integer.parseInt(bombStats[1]);

            String[] dimensions = bufferedReader.readLine().trim().split(" ");
            this.rows = Integer.parseInt(dimensions[0]);
            this.columns = Integer.parseInt(dimensions[1]);
            this.width = this.rows - 1;
            this.height = this.columns - 1;

            /* Initialize and read map */
            this.map = new char[rows][columns];
            for (int row = 0; row < rows; row++) {
                String[] line = bufferedReader.readLine().trim().split(" ");
                for (int column = 0; column < columns; column++) {
                    char character = line[column].charAt(0);
                    this.map[row][column] = character;
                }
            }

            /* Read transitions */
            String currentLine;
            while ((currentLine = bufferedReader.readLine()) != null) {
                String[] transitions = currentLine.trim().split(" <-> ");
            }

        } catch (IOException exception) {
            throw new Error(exception.getMessage());
        }
    }

    public char getCharacterAt(int row, int column) {
        return this.map[row][column];
    }

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }

    public int getPlayerCount() {
        return playerCount;
    }

    public int getInitialOverwriteStones() {
        return initialOverwriteStones;
    }

    public int getInitialBombs() {
        return initialBombs;
    }

    public int getBombStrength() {
        return bombStrength;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public char[][] getMap() {
        return map;
    }
}
