package de.oth.board;

import de.oth.board.types.CharacterType;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;

import static de.oth.utils.BoardUtilities.directionToDelta;

public class BoardEvaluator {

    private final Board board;

    public BoardEvaluator(Board board) {
        this.board = board;
    }

    public int getScore(int player) {
        int myScore = board.getPositionsOf(player).size() * 10;

        int maxOpponent = board.getPlayerPositions().values().stream()
                .mapToInt(Set::size)
                .max()
                .orElse(0); // Fallback falls leer

        return myScore - maxOpponent;
    }

    public void printMap(int[][] map) {
        for (int row = 0; row < board.getHeight(); row++) {
            for (int column = 0; column < board.getWidth(); column++) {
                int score = map[row][column];
                if (score == 0) System.out.printf("%03d ", score);
                else if (score > 0) System.out.printf(TerminalColors.ANSI_GREEN + "%03d" + TerminalColors.ANSI_RESET + " ", score);
                else System.out.printf(TerminalColors.ANSI_RED + "%03d" + TerminalColors.ANSI_RESET + " ", score);
            }
            System.out.println(" ");
        }
    }
}
