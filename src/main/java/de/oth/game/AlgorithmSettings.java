package de.oth.game;

/**
 * Class representing the settings for the algorithm used in the game.
 * This class allows enabling or disabling various features such as pruning, move sorting, and heuristics.
 */
public class AlgorithmSettings {

    private boolean pruningEnabled; // Indicates if pruning is enabled.
    private boolean moveSortingEnabled; // Indicates if move sorting is enabled.
    private boolean killerHeuristikEnabled; // Indicates if the killer heuristic is enabled.
    private boolean brsEnabled; // Indicates if the BRS (Best-Reply Search) is enabled.
    private boolean isPassMovesEnabled; // Indicates if pass moves are enabled.

    /**
     * Constructor to initialize the algorithm settings with specific values.
     *
     * @param pruningEnabled         Whether pruning is enabled.
     * @param moveSortingEnabled     Whether move sorting is enabled.
     * @param killerHeuristikEnabled Whether the killer heuristic is enabled.
     * @param brsEnabled             Whether BRS is enabled.
     * @param isPassMovesEnabled     Whether pass moves are enabled.
     */

    public AlgorithmSettings(boolean pruningEnabled, boolean moveSortingEnabled, boolean killerHeuristikEnabled, boolean brsEnabled, boolean isPassMovesEnabled) {
        this.pruningEnabled = pruningEnabled;
        this.moveSortingEnabled = moveSortingEnabled;
        this.killerHeuristikEnabled = killerHeuristikEnabled;
        this.brsEnabled = brsEnabled;
        this.isPassMovesEnabled = isPassMovesEnabled;
    }

    /**
     * Default constructor initializing all settings to true.
     */
    public AlgorithmSettings() {
        this.pruningEnabled = true;
        this.moveSortingEnabled = true;
        this.killerHeuristikEnabled = true;
        this.isPassMovesEnabled = true;
        this.brsEnabled = true;
    }

    /**
     * Returns a string representation of the algorithm settings.
     *
     * @return A string containing the current settings.
     */
    @Override
    public String toString() {
        return "AlgorithmSettings{" +
                "pruningEnabled=" + pruningEnabled +
                ", moveSortingEnabled=" + moveSortingEnabled +
                ", killerHeuristikEnabled=" + killerHeuristikEnabled +
                ", brsEnabled=" + brsEnabled +
                ", isPassMovesEnabled=" + isPassMovesEnabled +
                '}';
    }

    /**
     * Sets whether pruning is enabled.
     *
     * @param value True to enable pruning, false to disable it.
     */
    public void setPruningEnabled(boolean value) {
        this.pruningEnabled = value;
    }

    /**
     * Sets whether move sorting is enabled.
     *
     * @param value True to enable move sorting, false to disable it.
     */
    public void setMoveSortingEnabled(boolean value) {
        this.moveSortingEnabled = value;
    }

    /**
     * Sets whether the killer heuristic is enabled.
     *
     * @param killerHeuristikEnabled True to enable the killer heuristic, false to disable it.
     */
    public void setKillerHeuristikEnabled(boolean killerHeuristikEnabled) {
        this.killerHeuristikEnabled = killerHeuristikEnabled;
    }

    /**
     * Checks if pruning is enabled.
     *
     * @return True if pruning is enabled, false otherwise.
     */
    public boolean isPruningEnabled() {
        return pruningEnabled;
    }

    /**
     * Checks if move sorting is enabled.
     *
     * @return True if move sorting is enabled, false otherwise.
     */
    public boolean isMoveSortingEnabled() {
        return moveSortingEnabled;
    }

    /**
     * Checks if the killer heuristic is enabled.
     *
     * @return True if the killer heuristic is enabled, false otherwise.
     */
    public boolean isKillerHeuristikEnabled() {
        return killerHeuristikEnabled;
    }

    /**
     * Checks if BRS is enabled.
     *
     * @return True if BRS is enabled, false otherwise.
     */
    public boolean isBrsEnabled() {
        return brsEnabled;
    }

    /**
     * Sets whether BRS is enabled.
     *
     * @param brsEnabled True to enable BRS, false to disable it.
     */
    public void setBrsEnabled(boolean brsEnabled) {
        this.brsEnabled = brsEnabled;
    }

    /**
     * Checks if pass moves are enabled.
     *
     * @return True if pass moves are enabled, false otherwise.
     */
    public boolean isPassMovesEnabled() {
        return isPassMovesEnabled;
    }

    /**
     * Sets whether pass moves are enabled.
     *
     * @param passMovesEnabled True to enable pass moves, false to disable them.
     */
    public void setPassMovesEnabled(boolean passMovesEnabled) {
        isPassMovesEnabled = passMovesEnabled;
    }
}