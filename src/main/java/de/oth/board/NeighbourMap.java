package de.oth.board;

import de.oth.board.triggers.utils.DirectionPair;

import java.util.HashMap;

/**
 * The 'NeighbourMap' class extends 'HashMap' to represent a mapping of neighboring fields
 * on a game board. It uses 'DirectionPair' as keys and '{@link de.oth.board.BoardField BoardField}' as values.
 *
 * <p>This class ensures that only one entry per 'outDir' in the 'DirectionPair' exists
 * by overriding the 'put' method to remove any existing entry with the same 'outDir'
 * before adding a new one.</p>
 */
public class NeighbourMap extends HashMap<DirectionPair, BoardField> {

    /**
     * Adds a new entry to the map. If an existing entry with the same 'outDir' in the
     * '{@link de.oth.board.triggers.utils.DirectionPair DirectionPair}' key is found, it is removed before the new entry is added.
     *
     * @param key the 'DirectionPair' representing the direction of the neighbor
     * @param value the '{@link de.oth.board.BoardField BoardField}' representing the neighboring field
     * @return the previous value associated with the key, or 'null' if there was no mapping
     */
    @Override
    public BoardField put(DirectionPair key, BoardField value) {
        // Suche existierenden Eintrag mit gleichem outDir und entferne ihn
        DirectionPair toRemove = null;
        for (DirectionPair existingKey : keySet()) {
            if (existingKey.getOutDir() == key.getOutDir()) {
                toRemove = existingKey;
                break;
            }
        }
        if (toRemove != null) {
            super.remove(toRemove);
        }
        return super.put(key, value);
    }
}
