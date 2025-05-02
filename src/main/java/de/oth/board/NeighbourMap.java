package de.oth.board;

import de.oth.board.triggers.utils.DirectionPair;

import java.util.HashMap;

public class NeighbourMap extends HashMap<DirectionPair, BoardField> {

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
