package de.oth.move;

public class SearchContext {

    private final long startTime;
    private final long timeLimit;
    private final int targetPlayerId;
    private final ClientConfiguration config;
    private int timeCheckCounter = 0;

    public SearchContext(long startTime, long timeLimit, int targetPlayerId, ClientConfiguration config) {
        this.startTime = startTime;
        this.timeLimit = timeLimit;
        this.targetPlayerId = targetPlayerId;
        this.config = config;
    }

    public boolean shouldCheckTime() {
        return ++timeCheckCounter % config.getTimeCheckFrequency() == 0;
    }

    public boolean isTimeUp() {
        return System.currentTimeMillis() - startTime > (timeLimit - GameConstants.TIME_BUFFER_MS);
    }

    public long getStartTime() {
        return startTime;
    }

    public long getTimeLimit() {
        return timeLimit;
    }

    public int getTargetPlayerId() {
        return targetPlayerId;
    }

    public ClientConfiguration getConfig() {
        return config;
    }
}
