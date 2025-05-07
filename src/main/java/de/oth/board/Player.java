package de.oth.board;

import java.util.HashSet;
import java.util.Objects;

public class Player {

    private final int id;

    private int overrideStoneCount;
    private boolean disqualified;

    private HashSet<BoardField> positions;

    public Player(int id) {
        this.id = id;
        this.disqualified = false;
        this.overrideStoneCount = 0;
        this.positions = new HashSet<>();
    }

    /// COPY CONSTRUCTOR
    public Player(Player player) {
        this.id = player.id;
        this.disqualified = player.isDisqualified();
        this.overrideStoneCount = player.getOverrideStoneCount();

        this.positions = new HashSet<>();

        for (BoardField field : player.getPositions()) {
            this.positions.add(new BoardField(field));
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Player player = (Player) obj;
        return id == player.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public int getId() {
        return id;
    }

    public boolean isDisqualified() {
        return disqualified;
    }

    public void setDisqualified(boolean disqualified) {
        this.disqualified = disqualified;
    }

    public boolean hasOverrideStones() {
        return overrideStoneCount > 0;
    }

    public int getOverrideStoneCount() {
        return overrideStoneCount;
    }

    public void setOverrideStoneCount(int overrideStoneCount) {
        this.overrideStoneCount = overrideStoneCount;
    }

    public void increaseOverrideStoneCount() {
        this.overrideStoneCount += 1;
    }

    public void decreaseOverrideStoneCount() {
        this.overrideStoneCount -= 1;
    }

    public void addPosition(BoardField field) {
        this.positions.add(field);
    }

    public void addPositions(HashSet<BoardField> fields) {
        for (BoardField field : fields) {
            this.addPosition(field);
        }
    }

    public void removePosition(BoardField field) {
        this.positions.remove(field);
    }

    public HashSet<BoardField> getPositions() {
        return positions;
    }

    public void setPositions(HashSet<BoardField> positions) {
        this.positions = positions;
    }
}
