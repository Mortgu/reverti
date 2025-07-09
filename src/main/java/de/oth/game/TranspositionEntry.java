package de.oth.game;

import de.oth.board.BoardField;

/**
 * Represents an entry in the transposition table used for game state evaluation.
 * Stores information about the evaluation of a specific game state to optimize future calculations.
 */
public class TranspositionEntry {
    /**
     * The evaluation value of the game state.
     */
    public int value;

    /**
     * The depth at which this evaluation was performed.
     */
    public int depth;

    /**
     * The type of the node (e.g., EXACT, LOWER\_BOUND, UPPER\_BOUND).
     */
    public NodeType type;

    /**
     * The best move associated with this game state.
     */
    public BoardField bestMove;

    /**
     * Constructs a new TranspositionEntry with the specified parameters.
     *
     * @param value    The evaluation value of the game state.
     * @param depth    The depth at which this evaluation was performed.
     * @param type     The type of the node (e.g., EXACT, LOWER\_BOUND, UPPER\_BOUND).
     * @param bestMove The best move associated with this game state.
     */
    public TranspositionEntry(int value, int depth, NodeType type, BoardField bestMove) {
        this.value = value;
        this.depth = depth;
        this.type = type;
        this.bestMove = bestMove;
    }
}