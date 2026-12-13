package com.time.oops;

/**
 * Inheritance: a MiniCab is a Vehicle with its own capacity and prices.
 */
public class MiniCab extends Vehicle {

    public MiniCab(String registrationNumber) {
        super(registrationNumber);
    }

    @Override
    public VehicleType getType() {
        return VehicleType.MINI_CAB;
    }

    @Override
    public int getPassengerCapacity() {
        return 4;
    }

    @Override
    public double getBaseFare() {
        return 50;
    }

    @Override
    public double getRatePerKm() {
        return 14;
    }
}
