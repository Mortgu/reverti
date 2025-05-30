package de.oth.game;

public class AlgorithmSettings {

    private boolean pruningEnabled;
    private boolean moveSortingEnabled;
    private boolean killerHeuristikEnabled;

    public AlgorithmSettings(boolean pruningEnabled, boolean moveSortingEnabled, boolean killerHeuristikEnabled) {
        this.pruningEnabled = pruningEnabled;
        this.moveSortingEnabled = moveSortingEnabled;
        this.killerHeuristikEnabled = killerHeuristikEnabled;
    }

    public AlgorithmSettings() {
        this.pruningEnabled = true;
        this.moveSortingEnabled = true;
        this.killerHeuristikEnabled = true;
    }

    @Override
    public String toString() {
        return "AlgorithmSettings{" +
                "pruningEnabled=" + pruningEnabled +
                ", moveSortingEnabled=" + moveSortingEnabled +
                ", killerHeuristikEnabled=" + killerHeuristikEnabled +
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
}
