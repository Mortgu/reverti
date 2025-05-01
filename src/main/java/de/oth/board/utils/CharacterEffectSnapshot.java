package de.oth.board.utils;

import de.oth.board.BoardField;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class CharacterEffectSnapshot {
    private int targetPlayer;
    Map<BoardField, Integer> oldOwners = new HashMap<>();
    public final Map<Integer, Set<BoardField>> playerPositionsBefore = new HashMap<>();

    public Map<BoardField, Integer> getOldOwners() {
        return oldOwners;
    }

    public void setOldOwners(Map<BoardField, Integer> oldOwners) {
        this.oldOwners = oldOwners;
    }

    public Map<Integer, Set<BoardField>> getPlayerPositionsBefore() {
        return playerPositionsBefore;
    }

    public int getTargetPlayer() {
        return targetPlayer;
    }

    public void setTargetPlayer(int targetPlayer) {
        this.targetPlayer = targetPlayer;
    }
}