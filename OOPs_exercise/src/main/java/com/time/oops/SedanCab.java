package com.time.oops;

/**
 * Inheritance: a SedanCab is a Vehicle with its own capacity and prices.
 */
public class SedanCab extends Vehicle {

    public SedanCab(String registrationNumber) {
        super(registrationNumber);
    }

    @Override
    public VehicleType getType() {
        return VehicleType.SEDAN_CAB;
    }

    @Override
    public int getPassengerCapacity() {
        return 4;
    }

    @Override
    public double getBaseFare() {
        return 70;
    }

    @Override
    public double getRatePerKm() {
        return 18;
    }
}
