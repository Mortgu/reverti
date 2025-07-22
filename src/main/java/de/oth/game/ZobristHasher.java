package de.oth.game;

import de.oth.board.Board;
import de.oth.board.BoardField;

import java.util.Random;

/**
 * Implements the Zobrist hashing algorithm for efficient board state representation.
 * Is used to generate a unique hash value for a given board state.
 */
public class ZobristHasher {

    private final long[][][] zobristTable;
    private final int width, height;
    private final int playerRange = 8;

    /**
     * Constructs a ZobristHasher for a board with the specified dimensions.
     *
     * @param width  The width of the board.
     * @param height The height of the board.
     */
    public ZobristHasher(int width, int height) {
        this.width = width;
        this.height = height;
        this.zobristTable = new long[height][width][playerRange];

        // Initialize the Zobrist table with random values.
        initTable();
    }

    /**
     * Initializes the Zobrist table with random values.
     * Each cell in the table is assigned a random long value for each player.
     */
    private void initTable() {
        Random random = new Random(42); // Seeded random generator for reproducibility.

        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                for (int player = 0; player < playerRange; player++) {
                    zobristTable[row][column][player] = random.nextLong();
                }
            }
        }
    }

    /**
     * Computes the Zobrist hash for the current state of the board.
     * The hash is calculated by XORing the random values corresponding to
     * the positions of players on the board.
     *
     * @param board The game board for which the hash is computed.
     * @return The Zobrist hash representing the board state.
     */
    public long hash(Board board) {
        long hash = 0L;

        for (int row = 0; row < board.getHeight(); row++) {
            for (int column = 0; column < board.getWidth(); column++) {
                BoardField field = board.get(row, column);
                char c = field.getCharacter();

                // Check if the field belongs to a player (digits 1-8).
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
