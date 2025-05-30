package de.oth.game;

import de.oth.board.BoardField;

public class TranspositionEntry {
    public int value;
    public int depth;
    public NodeType type;
    public BoardField bestMove;


    public TranspositionEntry(int value, int depth, NodeType type, BoardField bestMove) {
        this.value = value;
        this.depth = depth;
        this.type = type;
        this.bestMove = bestMove;
    }
}
