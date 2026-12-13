package com.time.oops;

/**
 * Abstraction: every vehicle has a registration number, a seat count and its own price list.
 * Each subclass supplies its own numbers, so code that holds a Vehicle never needs to know which kind it is.
 */
public abstract class Vehicle {

    private final String registrationNumber;

    protected Vehicle(String registrationNumber) {
        if (registrationNumber == null || registrationNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Registration number is required");
        }
        this.registrationNumber = registrationNumber.trim().toUpperCase();
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    /** What a rider asks for when booking. */
    public abstract VehicleType getType();

    /** Seats for riders, not counting the driver. */
    public abstract int getPassengerCapacity();

    /** Rupees charged as soon as the ride starts. */
    public abstract double getBaseFare();

    /** Rupees for each kilometre. */
    public abstract double getRatePerKm();

    @Override
    public String toString() {
        return getType() + " " + registrationNumber;
    }
}
