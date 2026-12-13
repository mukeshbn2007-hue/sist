package com.time.oops;

/**
 * Morning and evening office rush: the standard fare times 1.5.
 */
public class PeakHourFare extends StandardFare {

    @Override
    protected double multiplier() {
        return 1.5;
    }

    @Override
    public String name() {
        return "Peak hour x1.5";
    }
}
