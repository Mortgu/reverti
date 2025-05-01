package de.oth.board.utils;

import de.oth.board.BoardField;

import java.util.HashMap;
import java.util.HashSet;

// Used for PlayerPositions to track changes and make undoMove for minimax possible
public class ObservableMap extends HashMap<Integer, HashSet<BoardField>> {

    @Override
    public HashSet<BoardField> put(Integer key, HashSet<BoardField> value) {
        return super.put(key, value);
    }

    @Override
    public HashSet<BoardField> remove(Object key) {
        return super.remove(key);
    }
}
