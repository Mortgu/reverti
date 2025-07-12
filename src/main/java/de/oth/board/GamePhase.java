package de.oth.board;

public enum GamePhase {
    EARLY(75, 100, 25, 100), 
    MID(100, 65, 100, 100), 
    LATE(175, 20, 75, 125);

    private final int stoneWeight, mobilityWeight, stabilityWeight, cornerWeight;

    GamePhase(int stone, int mobility, int stability, int corner) {
        this.stoneWeight = stone;
        this.mobilityWeight = mobility;
        this.stabilityWeight = stability;
        this.cornerWeight = corner;
    }

    public static GamePhase of(double ratio) {
        if (ratio < 0.3) return EARLY;
        if (ratio < 0.7) return MID;
        return LATE;
    }

    public int getStoneWeight() {
        return stoneWeight;
    }

    public int getMobilityWeight() {
        return mobilityWeight;
    }

    public int getStabilityWeight() {
        return stabilityWeight;
    }

    public int getCornerWeight() {
        return cornerWeight;
    }

    
}
