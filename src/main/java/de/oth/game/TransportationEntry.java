package de.oth.game;

public class TransportationEntry {
    int value, depth, nodeType, playerIdentifier, score;

    public TransportationEntry(int value, int depth, int nodeType, int playerIdentifier) {
        this.value = value;
        this.depth = depth;
        this.nodeType = nodeType;
        this.playerIdentifier = playerIdentifier;
    }

    @Override
    public String toString() {
        return "TransportationEntry{" +
                "value=" + value +
                ", depth=" + depth +
                ", nodeType=" + nodeType +
                ", playerIdentifier=" + playerIdentifier +
                ", score=" + score +
                '}';
    }

    public int getValue() {
        return value;
    }

    public int getDepth() {
        return depth;
    }

    public int getNodeType() {
        return nodeType;
    }

    public int getPlayerIdentifier() {
        return playerIdentifier;
    }
}
