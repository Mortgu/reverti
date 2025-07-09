package de.oth.game;

import de.oth.exceptions.TimeLimitExceeded;

public class Timer {

    private final double INITIAL_BUFFER_TIME = 50;

    private long startTime;
    private long timeLimit;
    private double buffer;
    private static Timer timerInstance;

    private Timer() {
        startTime = 0;
        timeLimit = 0;
        buffer = INITIAL_BUFFER_TIME;
        timerInstance = null;
    }

    public static Timer getTimer() {
        if (timerInstance == null) {
            timerInstance = new Timer();
        }
        return timerInstance;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public void setTimeLimit(long timeLimit) {
        this.timeLimit = timeLimit;
    }

    public void setBuffer(double buffer) {
        this.buffer = buffer;
    }

    public void calculateBuffer() {
        this.buffer = (timeLimit * 0.15) < 150 ? 150 : (timeLimit * 0.15);
    }

    public long getTimeLimit() {
        return this.timeLimit;
    }

    public long getStartTime() {
        return this.startTime;
    }

    public double getBuffer() {
        return this.buffer;
    }

    public long getTimeLeft() {
        return Math.max(0, timeLimit - (System.currentTimeMillis() - startTime));
    }

    public void checkTimeEx(String errorMessage) throws TimeLimitExceeded {
        if (System.currentTimeMillis() - startTime >= (timeLimit - buffer)) {
            throw new TimeLimitExceeded(errorMessage);
        }
    }

    public boolean isTimeOver(double bufferTime) {
        return (System.currentTimeMillis() - startTime >= (timeLimit - bufferTime));
    }

    public boolean isTimeOver() {
        return (System.currentTimeMillis() - startTime >= (timeLimit - buffer));
    }

}