package com.time.oops;

/**
 * Inheritance: a Auto is a Vehicle with its own capacity and prices.
 */
public class Auto extends Vehicle {

    public Auto(String registrationNumber) {
        super(registrationNumber);
    }

    @Override
    public VehicleType getType() {
        return VehicleType.AUTO;
    }

    @Override
    public int getPassengerCapacity() {
        return 3;
    }

    @Override
    public double getBaseFare() {
        return 30;
    }

    @Override
    public double getRatePerKm() {
        return 15;
    }
}
