package de.oth.game;

import de.oth.exceptions.TimeLimitExceededException;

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

    /**
     * Calculates a time buffer in milliseconds for sending a move to the server in
     * time.
     * Based on the value of the current given time limit.
     */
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

    /**
     * Caluclates the time difference between the time limit and elapsed time to get
     * the time left for the current move.
     */
    public long getTimeLeft() {
        return Math.max(0, timeLimit - (System.currentTimeMillis() - startTime));
    }

    /**
     * Checks whether the time (including the buffer) has elapses and throws an
     * exception if this is the case.
     * 
     * @param errorMessage An error message which gets logged when the exception is
     *                     handled
     * @throws TimeLimitExceededException
     */
    public void checkTimeEx(String errorMessage) throws TimeLimitExceededException {
        if (System.currentTimeMillis() - startTime >= (timeLimit - buffer)) {
            throw new TimeLimitExceededException(errorMessage);
        }
    }

    /**
     * Alternative to {@link #checkTimeEx(String errorMessage)} for gracefully
     * returning when time is over.
     * 
     * @param bufferTime Custom bufferTime if the internally calculated buffer time
     *                   is too large.
     * @return boolean to determine whether time is over
     */
    public boolean isTimeOver(double bufferTime) {
        return (System.currentTimeMillis() - startTime >= (timeLimit - bufferTime));
    }

    /**
     * 
     * Same behaviour as {@link #isTimeOver(double bufferTime)} but using the
     * internally calculated buffer.
     * 
     * @return boolean to determine whether time is over
     */
    public boolean isTimeOver() {
        return (System.currentTimeMillis() - startTime >= (timeLimit - buffer));
    }

}