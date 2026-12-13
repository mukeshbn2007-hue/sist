package com.time.oops;

/**
 * Late night: the standard fare times 1.25.
 */
public class NightFare extends StandardFare {

    @Override
    protected double multiplier() {
        return 1.25;
    }

    @Override
    public String name() {
        return "Night x1.25";
    }
}
