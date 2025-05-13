package de.oth.networking;

public class Move {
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
