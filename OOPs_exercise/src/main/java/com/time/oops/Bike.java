package com.time.oops;

/**
 * Inheritance: a Bike is a Vehicle with its own capacity and prices.
 */
public class Bike extends Vehicle {

    public Bike(String registrationNumber) {
        super(registrationNumber);
    }

    @Override
    public VehicleType getType() {
        return VehicleType.BIKE;
    }

    @Override
    public int getPassengerCapacity() {
        return 1;
    }

    @Override
    public double getBaseFare() {
        return 20;
    }

    @Override
    public double getRatePerKm() {
        return 8;
    }
}
