package de.oth.game;

/**
 * Represents a transposition key used in game algorithms.
 * This key is typically used for storing and retrieving game states
 * in a transposition table to optimize decision-making processes.
 *
 * @param zobristHash The Zobrist hash representing the unique state of the game board.
 * @param depth       The depth of the search tree at which this key is relevant.
 */
public record TranspositionKey(long zobristHash, int depth) { }
