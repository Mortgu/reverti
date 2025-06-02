package de.oth.game;

public class AlgorithmSettings {

    private boolean pruningEnabled;
    private boolean moveSortingEnabled;
    private boolean killerHeuristikEnabled;
    private boolean brsDisabled;

    public AlgorithmSettings(boolean pruningEnabled, boolean moveSortingEnabled, boolean killerHeuristikEnabled, boolean brsDisabled) {
        this.pruningEnabled = pruningEnabled;
        this.moveSortingEnabled = moveSortingEnabled;
        this.killerHeuristikEnabled = killerHeuristikEnabled;
        this.brsDisabled = brsDisabled;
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

    public boolean isBrsDisabled() {
        return brsDisabled;
    }

    public void setBrsDisabled(boolean brsDisabled) {
        this.brsDisabled = brsDisabled;
    }
}
