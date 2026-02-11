package com.absolute.client.util;

public class Timer {
    private long time = -1L;

    public void reset() {
        this.time = System.currentTimeMillis();
    }

    public boolean passedMs(long ms) {
        return this.getPassedTimeMs() >= ms;
    }

    public boolean passed(double s) { // passed seconds
        return this.getPassedTimeMs() >= (long) (s * 1000);
    }

    public long getPassedTimeMs() {
        return this.getSystemTime() - this.time;
    }

    public long getSystemTime() {
        return System.currentTimeMillis();
    }

    public void setTime(long time) {
        this.time = time;
    }
}
