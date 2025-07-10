package de.oth.board;

import java.util.HashSet;

/**
 * Represents a player in the game, including their attributes and actions.
 */
public class Player {

    private final int id; // Unique identifier for the player.

    // Player's resources and abilities.
    private int overrideStoneCount, bombStoneCount, bombStrength;

    // Indicates if the player is disqualified.
    private boolean disqualified;

    // The positions occupied by the player on the board.
    private HashSet<BoardField> positions;

    /**
     * Constructs a new Player with the specified ID.
     *
     * @param id The unique identifier for the player.
     */
    public Player(int id) {
        this.id = id;
        this.disqualified = false;
        this.overrideStoneCount = 0;
        this.bombStoneCount = 0;
        this.bombStrength = 0;
        this.positions = new HashSet<>();
    }

    /**
     * Copy constructor to create a new Player based on an existing one.
     *
     * @param player The player to copy.
     */
    public Player(Player player) {
        this.id = player.id;
        this.disqualified = player.isDisqualified();
        this.overrideStoneCount = player.getOverrideStoneCount();
        this.bombStoneCount = player.getBombStoneCount();
        this.bombStrength = player.getBombStrength();

        this.positions = new HashSet<>();

        // Deep copy of the positions.
        for (BoardField field : player.getPositions()) {
            this.positions.add(new BoardField(field));
        }
    }

    /**
     * Checks if this player is equal to another object.
     *
     * @param obj The object to compare.
     * @return True if the object is a Player with the same ID, false otherwise.
     */
    @Override
    public boolean equals(Object obj) {
        return (obj instanceof Player) && ((Player) obj).id == this.id;
    }

    /**
     * Generates a hash code for the player based on their ID.
     *
     * @return The hash code.
     */
    @Override
    public int hashCode() {
        return this.id;
    }

    /**
     * Gets the player's unique ID.
     *
     * @return The player's ID.
     */
    public int getId() {
        return id;
    }

    /**
     * Checks if the player is disqualified.
     *
     * @return True if the player is disqualified, false otherwise.
     */
    public boolean isDisqualified() {
        return disqualified;
    }

    /**
     * Returns a string representation of the player.
     *
     * @return A string containing the player's attributes.
     */
    @Override
    public String toString() {
        return "Player{" +
                "disqualified=" + disqualified +
                ", bombStoneCount=" + bombStoneCount +
                ", overrideStoneCount=" + overrideStoneCount +
                ", id=" + id +
                '}';
    }

    /**
     * Sets the player's disqualified status.
     *
     * @param disqualified True to disqualify the player, false otherwise.
     */
    public void setDisqualified(boolean disqualified) {
        this.disqualified = disqualified;
    }

    /**
     * Checks if the player has override stones available.
     *
     * @return True if the player has override stones, false otherwise.
     */
    public boolean hasOverrideStones() {
        return overrideStoneCount > 0;
    }

    /**
     * Gets the number of override stones the player has.
     *
     * @return The number of override stones.
     */
    public int getOverrideStoneCount() {
        return overrideStoneCount;
    }

    /**
     * Sets the number of override stones the player has.
     *
     * @param overrideStoneCount The new count of override stones.
     */
    public void setOverrideStoneCount(int overrideStoneCount) {
        this.overrideStoneCount = overrideStoneCount;
    }

    /**
     * Increases the player's override stone count by one.
     */
    public void increaseOverrideStoneCount() {
        this.overrideStoneCount += 1;
    }

    /**
     * Decreases the player's override stone count by one.
     */
    public void decreaseOverrideStoneCount() {
        this.overrideStoneCount -= 1;
    }

    /**
     * Increases the player's bomb stone count by one.
     */
    public void increaseBombCount() {
        this.bombStoneCount += 1;
    }

    /**
     * Decreases the player's bomb stone count by one.
     */
    public void decreaseBombCount() {
        this.bombStoneCount -= 1;
    }

    /**
     * Adds a position to the player's occupied positions.
     *
     * @param field The position to add.
     */
    public void addPosition(BoardField field) {
        this.positions.add(field);
    }

    /**
     * Adds multiple positions to the player's occupied positions.
     *
     * @param fields The positions to add.
     */
    public void addPositions(HashSet<BoardField> fields) {
        for (BoardField field : fields) {
            this.addPosition(field);
        }
    }

    /**
     * Removes a position from the player's occupied positions.
     *
     * @param field The position to remove.
     */
    public void removePosition(BoardField field) {
        if (!positions.contains(field)) return;
        this.positions.remove(field);
    }

    /**
     * Gets the positions occupied by the player.
     *
     * @return A set of positions.
     */
    public HashSet<BoardField> getPositions() {
        return positions;
    }

    /**
     * Sets the positions occupied by the player.
     *
     * @param positions The new set of positions.
     */
    public void setPositions(HashSet<BoardField> positions) {
        this.positions = positions;
    }

    /**
     * Gets the number of bomb stones the player has.
     *
     * @return The number of bomb stones.
     */
    public int getBombStoneCount() {
        return bombStoneCount;
    }

    /**
     * Sets the number of bomb stones the player has.
     *
     * @param bombStoneCount The new count of bomb stones.
     */
    public void setBombStoneCount(int bombStoneCount) {
        this.bombStoneCount = bombStoneCount;
    }

    /**
     * Gets the strength of the player's bombs.
     *
     * @return The bomb strength.
     */
    public int getBombStrength() {
        return bombStrength;
    }

    /**
     * Sets the strength of the player's bombs.
     *
     * @param bombStrength The new bomb strength.
     */
    public void setBombStrength(int bombStrength) {
        this.bombStrength = bombStrength;
    }
}