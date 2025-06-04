package de.oth.game;

public class AlgorithmSettings {

    private boolean pruningEnabled;
    private boolean moveSortingEnabled;
    private boolean killerHeuristikEnabled;
    private boolean brsEnabled;
    private boolean isPassMovesEnabled;

    public AlgorithmSettings(boolean pruningEnabled, boolean moveSortingEnabled, boolean killerHeuristikEnabled, boolean brsEnabled, boolean isPassMovesEnabled) {
        this.pruningEnabled = pruningEnabled;
        this.moveSortingEnabled = moveSortingEnabled;
        this.killerHeuristikEnabled = killerHeuristikEnabled;
        this.brsEnabled = brsEnabled;
        this.isPassMovesEnabled = isPassMovesEnabled;
    }

    public AlgorithmSettings() {
        this.pruningEnabled = true;
        this.moveSortingEnabled = true;
        this.killerHeuristikEnabled = true;
        this.isPassMovesEnabled = true;
        this.brsEnabled = true;
    }

    @Override
    public String toString() {
        return "AlgorithmSettings{" +
                "pruningEnabled=" + pruningEnabled +
                ", moveSortingEnabled=" + moveSortingEnabled +
                ", killerHeuristikEnabled=" + killerHeuristikEnabled +
                ", brsDisabled=" + brsEnabled +
                '}';
    }

    public void setPruningEnabled(boolean value) {
        this.pruningEnabled = value;
    }

    public void setMoveSortingEnabled(boolean value) {
        this.moveSortingEnabled = value;
    }

    public void setKillerHeuristikEnabled(boolean killerHeuristikEnabled) {
        this.killerHeuristikEnabled = killerHeuristikEnabled;
    }

    public boolean isPruningEnabled() {
        return pruningEnabled;
    }

    public boolean isMoveSortingEnabled() {
        return moveSortingEnabled;
    }

    public boolean isKillerHeuristikEnabled() {
        return killerHeuristikEnabled;
    }

    public boolean isBrsEnabled() {
        return brsEnabled;
    }

    public void setBrsEnabled(boolean brsEnabled) {
        this.brsEnabled = brsEnabled;
    }

    public boolean isPassMovesEnabled() {
        return isPassMovesEnabled;
    }

    public void setPassMovesEnabled(boolean passMovesEnabled) {
        isPassMovesEnabled = passMovesEnabled;
    }
}
