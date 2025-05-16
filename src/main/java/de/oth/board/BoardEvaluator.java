package de.oth.board;

import de.oth.board.types.FieldProcessor;
import de.oth.utils.TerminalColors;

import static de.oth.utils.BoardUtilities.directionToDelta;

public class BoardEvaluator {

    private final Board board;

    public BoardEvaluator(Board board) {
        this.board = board;

        long startTime = System.nanoTime();
        int[][] evaluationMap = initialize();

        for (int row = 0; row < evaluationMap.length; row++) {
            for (int column = 0; column < evaluationMap[0].length; column++) {
                board.get(row, column).setScore(evaluationMap[row][column]);
            }
        }

        long duration = System.nanoTime() - startTime;
        System.out.println("duration: " + (duration / 1_000_000.0) + "ms.");

        //printMap(evaluationMap);
    }

    public int getScore(int playerId) {
        int score = 0;
        Player player = board.getPlayer(playerId);

        score += player.getPositions().size() * 100;

        score += player.getOverrideStoneCount() * 50;
        score += player.getBombStoneCount() * 30;

        for (BoardField field : player.getPositions()) {
            score += field.getThreateningMovesCount() * 10;
        }

        score += board.getPositionsOf(playerId).size() * 10;

        return score;
    }

    /* Erstellt eine statische, über das Spiel gleichbleibende, Bewertungsarray, welches als Grundlage für die Dynamischen maps fungiert. */
    public int[][] initialize() {
        int height = board.getHeight();
        int width = board.getWidth();
        int[][] map = new int[height][width];

        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                BoardField currentField = board.get(row, column);
                if (currentField.isFieldProcessor(FieldProcessor.WALL)) continue;

                int walls = 0;
                for (int direction = 0; direction < 8; direction++) {
                    int[] delta = directionToDelta(direction);
                    int nextRow = row + delta[0], nextCol = column + delta[1];
                    BoardField neighbour = currentField.getNeighbour(direction);

                    if (!board.inBounds(nextRow, nextCol) || (neighbour != null && neighbour.isFieldProcessor(FieldProcessor.WALL))) {
                        walls++;
                        continue;
                    }
                    if (neighbour == null) continue;

                    if (neighbour.isFieldProcessor(FieldProcessor.PLAYER)) {
                        map[neighbour.getRow()][neighbour.getColumn()] += 4;
                        map[row][column] += 10 * neighbour.getCapturedStonesCount();
                    }
                    if (neighbour.isFieldProcessor(FieldProcessor.EXPANSION)) {
                        map[row][column] = 2;
                    }
                    if (neighbour.isFieldProcessor(FieldProcessor.BONUS) ||
                            neighbour.isFieldProcessor(FieldProcessor.CHOICE) ||
                            neighbour.isFieldProcessor(FieldProcessor.INVERSION)) {
                        reduceSurrounding(nextRow, nextCol, map);
                        map[nextRow][nextCol] = 10;
                    }
                }
                map[row][column] += walls * 20;
            }
        }
        return map;
    }

    private void reduceSurrounding(int row, int column, int[][] map) {
        if (!board.inBounds(row, column)) return;
        for (int direction = 0; direction < 8; direction++) {
            int[] delta = directionToDelta(direction);
            if (!board.inBounds(row + delta[0], column + delta[1])) return;
            map[row + delta[0]][column + delta[1]] += -2;
        }
    }

    public void printMap(int[][] map) {
        for (int row = 0; row < board.getHeight(); row++) {
            for (int column = 0; column < board.getWidth(); column++) {
                int score = map[row][column];
                if (score == 0) System.out.printf("%03d ", score);
                else if (score > 0)
                    System.out.printf(TerminalColors.ANSI_GREEN + "%03d" + TerminalColors.ANSI_RESET + " ", score);
                else System.out.printf(TerminalColors.ANSI_RED + "%03d" + TerminalColors.ANSI_RESET + " ", score);
            }
            System.out.println(" ");
        }
    }
}
