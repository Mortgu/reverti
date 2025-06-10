package de.oth.game.community;

import de.oth.board.BoardField;

import java.util.*;

public class Community {

    private final int id;
    private final FastLinkedList fields;
    private boolean[][] reachabilityMap;
    private Map<Integer, Integer> playerStones;

    public Community(int id) {
        this.id = id;
        this.fields = new FastLinkedList();
        this.playerStones = new HashMap<>();
    }

    /**
     * Copy Constructor
     */
    public Community(Community other) {
        this.id = other.id;
        this.fields = new FastLinkedList(other.fields); // Shallow copy mit shared pointers
        this.reachabilityMap = other.reachabilityMap; // Reuse old reachability map
        this.playerStones = new HashMap<>(other.playerStones);
    }

    public void addField(BoardField field) {
        fields.addFirst(field);
    }

    public void removeField(BoardField field) {
        fields.remove(field);
    }

    public void addPlayerStone(int playerId) {
        playerStones.put(playerId, playerStones.getOrDefault(playerId, 0) + 1);
    }

    public int getPlayerStones(int playerId) {
        return playerStones.getOrDefault(playerId, 0);
    }

    public void setPlayerStones(int playerId, int playerStones) {
        this.playerStones.put(playerId, playerStones);
    }

    @Override
    public String toString() {
        return "Community{" +
                "id=" + id +
                ", fields=" + fields +
                ", reachabilityMap=" + Arrays.toString(reachabilityMap) +
                ", playerStones=" + playerStones +
                '}';
    }

    public void setReachabilityMap(boolean[][] reachabilityMap) {
        this.reachabilityMap = reachabilityMap;
    }

    public boolean[][] getReachabilityMap() {
        return reachabilityMap;
    }

    public Set<BoardField> getFields() {
        return fields.toSet();
    }

    public int getId() {
        return id;
    }

    public Map<Integer, Integer> getPlayerStones() {
        return playerStones;
    }
}
