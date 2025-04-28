package de.oth.board;

import java.util.HashSet;

public class Player {

    private final int identifier;
    private final HashSet<Stone> positions;
    private boolean disqualified;

    public Player(int identifier) {
        this.identifier = identifier;
        this.positions = new HashSet<>();
    }

    @Override
    public String toString() {
        return "player=" + identifier + ";positions=" + positions;
    }

    public void addPosition(Stone stone) {
        this.positions.add(stone);
    }

    public HashSet<Stone> getPositions() {
        return positions;
    }
    
    public void disqualify() {
        this.disqualified = true;
    }

    public boolean isDisqualified() {
        return disqualified;
    }
}
