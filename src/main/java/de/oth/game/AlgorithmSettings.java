package de.oth.game;

public class AlgorithmSettings {

    private boolean pruningEnabled = true;
    private boolean moveSortingEnabled = true;
    private boolean killerHeuristikEnabled = true;

    public AlgorithmSettings(boolean pruningEnabled, boolean moveSortingEnabled, boolean killerHeuristikEnabled) {
        this.pruningEnabled = pruningEnabled;
        this.moveSortingEnabled = moveSortingEnabled;
        this.killerHeuristikEnabled = killerHeuristikEnabled;
    }

    public AlgorithmSettings() { }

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
}
