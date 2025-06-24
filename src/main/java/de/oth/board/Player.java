package de.oth.board;

import java.util.HashSet;
import java.util.Objects;

public class Player {

    private final int id;

    private int overrideStoneCount, bombStoneCount, bombStrength;
    private boolean disqualified;

    private HashSet<BoardField> positions;

    public Player(int id) {
        this.id = id;
        this.disqualified = true;
        this.overrideStoneCount = 0;
        this.bombStoneCount = 0;
        this.bombStrength = 0;
        this.positions = new HashSet<>();
    }

    /// COPY CONSTRUCTOR
    public Player(Player player) {
        this.id = player.id;
        this.disqualified = player.isDisqualified();
        this.overrideStoneCount = player.getOverrideStoneCount();
        this.bombStoneCount = player.getBombStoneCount();
        this.bombStrength = player.getBombStrength();

        this.positions = new HashSet<>();

        for (BoardField field : player.getPositions()) {
            this.positions.add(new BoardField(field));
        }
    }

    @Override
    public boolean equals(Object obj) {
        /* if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Player player = (Player) obj;
        return id == player.id;

         */
        return (obj instanceof Player) && ((Player) obj).id == this.id;
    }

    @Override
    public int hashCode() {
        //return Objects.hash(id);
        return this.id;
    }

    public int getId() {
        return id;
    }

    public boolean isDisqualified() {
        return disqualified;
    }

    @Override
    public String toString() {
        return "Player{" +
                "id=" + id +
                ", disqualified=" + disqualified +
                ", bombStoneCount=" + bombStoneCount +
                ", overrideStoneCount=" + overrideStoneCount +
                ", positions=" + positions.size() +
                '}';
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

    public void increaseBombCount() {
        this.bombStoneCount += 1;
    }

    public void decreaseBombCount() {
        this.bombStoneCount -= 1;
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
        if (!positions.contains(field)) return;
        this.positions.remove(field);
    }

    public HashSet<BoardField> getPositions() {
        return positions;
    }

    public void setPositions(HashSet<BoardField> positions) {
        this.positions = positions;
    }

    public int getBombStoneCount() {
        return bombStoneCount;
    }

    public void setBombStoneCount(int bombStoneCount) {
        this.bombStoneCount = bombStoneCount;
    }

    public int getBombStrength() {
        return bombStrength;
    }

    public void setBombStrength(int bombStrength) {
        this.bombStrength = bombStrength;
    }
}
