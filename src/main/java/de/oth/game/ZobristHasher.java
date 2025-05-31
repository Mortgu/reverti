package de.oth.game;

import de.oth.board.Board;
import de.oth.board.BoardField;

import java.util.Random;

// Aktuell nicht verwendet, nur wenn wir die andere implementierung für deepening machen.
public class ZobristHasher {

    private final long[][][] zobristTable;
    private final int width, height;
    private final int playerRange = 8;

    public ZobristHasher(int width, int height) {
        this.width = width;
        this.height = height;
        this.zobristTable = new long[height][width][playerRange];

        initTable();
    }

    private void initTable() {
        Random random = new Random(42);

        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                for (int player = 0; player < playerRange; player++) {
                    zobristTable[row][column][player] = random.nextLong();
                }
            }
        }
    }

    public long hash(Board board) {
        long hash = 0L;

        for (int row = 0; row < board.getHeight(); row++) {
            for (int column = 0; column < board.getWidth(); column++) {
                BoardField field = board.get(row, column);
                char c = field.getCharacter();

                boolean isFieldOfAPlayer = Character.isDigit(field.getCharacter()) && Character.getNumericValue(field.getCharacter()) > 0;

                if (isFieldOfAPlayer) {
                    int playerId = Character.getNumericValue(c); // 1-8
                    hash ^= zobristTable[row][column][playerId - 1];
                }
            }
        }

        return hash;
    }
}
