package de.oth.move;

public class ClientConfiguration {

    private final int maxSearchDepth;
    private final boolean alphaBetaEnabled;
    private final boolean moveSortingEnabled;

    private final long timeCheckFrequency;

    public ClientConfiguration(ConfigurationBuilder builder) {
        this.maxSearchDepth = builder.getMaxSearchDepth();
        this.alphaBetaEnabled = builder.isAlphaBetaEnabled();
        this.moveSortingEnabled = builder.isMoveSortingEnabled();
        this.timeCheckFrequency = builder.getTimeCheckFrequency();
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

    public ClientConfiguration getDefaultConfiguration() {
        return new ConfigurationBuilder().build();
    }

    @Override
    public String toString() {
        return "ClientConfiguration{" +
                "maxSearchDepth=" + maxSearchDepth +
                ", alphaBetaEnabled=" + alphaBetaEnabled +
                ", moveSortingEnabled=" + moveSortingEnabled +
                ", timeCheckFrequency=" + timeCheckFrequency +
                '}';
    }
}
