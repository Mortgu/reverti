package de.oth.networking;

/**
 * Represents a move in the game, including its position, the type of special stone used,
 * and the ID of the player making the move.
 */
public class Move {

    /**
     * Enum representing the types of special stones that can be used in a move.
     */
    public enum SpecialStoneType {
        NORMAL(0),
        CHOICE(1),
        BONUS_BOMB(20),
        BONUS_OVERWRITE(21);

        private int val;

        SpecialStoneType(int val) {
            this.val = val;
        }

        public int getValue() {
            return val;
        }

        public void setValue(int val) {
            this.val = val;
        }

        /**
         * Retrieves the SpecialStoneType corresponding to the given integer value.
         *
         * @param val The integer value to look up.
         * @return The corresponding SpecialStoneType, or CHOICE if no match is found.
         */
        public static SpecialStoneType getValue(int val) {
            for (SpecialStoneType type : values()) {
                if (type.val == val)
                    return type;
            }
            return SpecialStoneType.CHOICE;
        }
    }

    private final int x, y;
    private final SpecialStoneType specialStone;
    private final int playerID;

    /**
     * Constructs a Move with the specified position, special stone type, and player ID.
     *
     * @param x            The x-coordinate of the move.
     * @param y            The y-coordinate of the move.
     * @param specialStone The type of special stone used in the move.
     * @param playerID     The ID of the player making the move.
     */
    public Move(int x, int y, SpecialStoneType specialStone, int playerID) {
        this.x = x;
        this.y = y;

        this.specialStone = specialStone;
        this.playerID = playerID;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public SpecialStoneType getSpecialStoneType() {
        return specialStone;
    }

    public int getPlayerID(){
        return playerID;
    }
}
