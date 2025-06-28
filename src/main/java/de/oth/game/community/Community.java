package de.oth.game.community;

import de.oth.board.BoardField;

import java.util.*;

public class Community {

    private final int id;
    private final List<BoardField> fields;
    private boolean[][] reachabilityMap;
    private Map<Integer, Integer> playerStones;

    public Community(int id) {
        this.id = id;
        this.fields = new ArrayList<>();
        this.playerStones = new HashMap<>();
    }

    /**
     * Copy Constructor
     */
    public Community(Community other) {
        this.id = other.id;
        this.fields = new ArrayList<>(other.fields);
        this.reachabilityMap = other.reachabilityMap;
        this.playerStones = new HashMap<>(other.playerStones);
    }

    public void addField(BoardField field) {
        fields.add(0, field);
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

    public List<BoardField> getFields() {
        return fields;
    }

    public int getId() {
        return id;
    }

    public Map<Integer, Integer> getPlayerStones() {
        return playerStones;
    }
}
