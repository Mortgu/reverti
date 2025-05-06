package de.oth.board;

import java.util.Objects;

public class Player {

    private final int id;

    private int overrideStoneCount;
    private boolean disqualified;

    public Player(int id) {
        this.id = id;
        this.disqualified = false;
        this.overrideStoneCount = 0;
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

    public int getOverrideStoneCount() {
        return overrideStoneCount;
    }

    public void setOverrideStoneCount(int overrideStoneCount) {
        this.overrideStoneCount = overrideStoneCount;
    }
}
