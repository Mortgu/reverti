package de.oth.move;

public class ConfigurationBuilder {

    private int maxSearchDepth = GameConstants.MAX_SEARCH_DEPTH;
    private boolean alphaBetaEnabled = true;
    private boolean moveSortingEnabled = true;
    private long timeCheckFrequency = GameConstants.TIME_CHECK_FREQUENCY;

    public ConfigurationBuilder setMaxSearchDepth(int maxSearchDepth) {
        this.maxSearchDepth = maxSearchDepth;
        return this;
    }

    public ConfigurationBuilder setPruning(boolean value) {
        this.alphaBetaEnabled = value;
        return this;
    }

    public ConfigurationBuilder setMoveSorting(boolean value) {
        this.moveSortingEnabled = value;
        return this;
    }

    public ConfigurationBuilder setTimeCheckFrequency(long frequency) {
        this.timeCheckFrequency = frequency;
        return this;
    }

    public ClientConfiguration build() {
        return new ClientConfiguration(this);
    }

    public static ClientConfiguration getDefaultConfiguration() {
        return new ConfigurationBuilder().build();
    }

    public int getMaxSearchDepth() {
        return maxSearchDepth;
    }

    public boolean isAlphaBetaEnabled() {
        return alphaBetaEnabled;
    }

    public boolean isMoveSortingEnabled() {
        return moveSortingEnabled;
    }

    public long getTimeCheckFrequency() {
        return timeCheckFrequency;
    }
}
