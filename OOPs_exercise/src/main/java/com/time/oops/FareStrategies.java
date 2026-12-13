package com.time.oops;

import java.time.LocalTime;

/**
 * Chooses the pricing for a time of day: peak 8:00-10:59 and 17:00-20:59, night 22:00-04:59, otherwise standard.
 */
public final class FareStrategies {

    private static final FareStrategy STANDARD = new StandardFare();
    private static final FareStrategy PEAK = new PeakHourFare();
    private static final FareStrategy NIGHT = new NightFare();

    private FareStrategies() {
    }

    public static FareStrategy forTime(LocalTime time) {
        int hour = time.getHour();
        if (hour >= 22 || hour < 5) {
            return NIGHT;
        }
        if ((hour >= 8 && hour < 11) || (hour >= 17 && hour < 21)) {
            return PEAK;
        }
        return STANDARD;
    }
}
