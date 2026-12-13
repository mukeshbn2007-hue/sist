package com.time.oops;

/**
 * One way of pricing a ride. Different strategies can be swapped without touching the booking code (polymorphism).
 */
public interface FareStrategy {

    /** Fare in rupees for a vehicle over the given road distance, rounded to paise. */
    double calculate(Vehicle vehicle, double distanceKm);

    /** A short label shown on the receipt. */
    String name();
}
