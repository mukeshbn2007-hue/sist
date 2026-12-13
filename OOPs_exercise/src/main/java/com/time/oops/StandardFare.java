package com.time.oops;

/**
 * Base fare plus rate per kilometre.
 */
public class StandardFare implements FareStrategy {

    @Override
    public double calculate(Vehicle vehicle, double distanceKm) {
        if (distanceKm < 0) {
            throw new IllegalArgumentException("Distance cannot be negative");
        }
        return round2(multiplier() * (vehicle.getBaseFare() + vehicle.getRatePerKm() * distanceKm));
    }

    /** Subclasses change the price by overriding this one method. */
    protected double multiplier() {
        return 1.0;
    }

    @Override
    public String name() {
        return "Standard";
    }

    protected static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
