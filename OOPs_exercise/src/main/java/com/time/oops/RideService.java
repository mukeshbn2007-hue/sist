package com.time.oops;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * The app itself: registers drivers, books rides, and moves them through their life.
 */
public class RideService {

    /** Roads are longer than the straight line between two points; this turns one into the other. */
    static final double ROAD_FACTOR = 1.3;
    /** Share of each fare that goes to the driver. */
    static final double DRIVER_SHARE = 0.80;
    /** Charged when a rider cancels after a driver has accepted. */
    static final double CANCELLATION_FEE = 20.0;

    private final List<Driver> drivers = new ArrayList<>();
    private int nextRideId = 1;

    public void registerDriver(Driver driver) {
        drivers.add(driver);
    }

    public List<Driver> getDrivers() {
        return Collections.unmodifiableList(drivers);
    }

    /** The free driver with the right vehicle who is nearest to the pickup, if any. */
    public Optional<Driver> findNearestDriver(VehicleType type, Location pickup) {
        return drivers.stream()
                .filter(Driver::isAvailable)
                .filter(driver -> driver.getVehicle().getType() == type)
                .min(Comparator.comparingDouble(driver -> driver.getCurrentLocation().distanceKmTo(pickup)));
    }

    /** What the ride would cost, without booking it. */
    public double estimateFare(VehicleType type, Location pickup, Location drop, LocalTime time) {
        Vehicle sample = drivers.stream().map(Driver::getVehicle).filter(v -> v.getType() == type).findFirst()
                .orElseThrow(() -> new NoDriverAvailableException("No " + type + " is registered"));
        return FareStrategies.forTime(time).calculate(sample, roadDistance(pickup, drop));
    }

    public Ride bookRide(Rider rider, Location pickup, Location drop, VehicleType type, LocalTime time) {
        if (pickup.equals(drop)) {
            throw new IllegalArgumentException("Pickup and drop must be different places");
        }
        Driver driver = findNearestDriver(type, pickup)
                .orElseThrow(() -> new NoDriverAvailableException("No " + type + " is free near " + pickup));
        double distance = roadDistance(pickup, drop);
        FareStrategy pricing = FareStrategies.forTime(time);
        double fare = pricing.calculate(driver.getVehicle(), distance);
        if (rider.getWallet().getBalance() < fare) {
            throw new InsufficientBalanceException(fare, rider.getWallet().getBalance());
        }
        Ride ride = new Ride(nextRideId++, rider, driver, pickup, drop, distance, fare, pricing.name());
        driver.assignRide();
        rider.recordRide(ride);
        return ride;
    }

    public void startRide(Ride ride) {
        ride.start();
    }

    /** Charges the rider, pays the driver their share and frees the driver at the drop point. */
    public void completeRide(Ride ride) {
        if (ride.getStatus() != RideStatus.STARTED) {
            throw new InvalidRideStateException("Cannot complete ride " + ride.getId() + " while it is " + ride.getStatus());
        }
        // Charge first: if the wallet is short this throws and the ride stays STARTED, not "completed but unpaid".
        ride.getRider().getWallet().deduct(ride.getFare());
        ride.complete();
        ride.getDriver().finishRide(ride.getDrop(), round2(ride.getFare() * DRIVER_SHARE));
    }

    /** Only possible before the ride starts. The rider pays the cancellation fee, or less if the wallet is short. */
    public void cancelRide(Ride ride) {
        double fee = Math.min(CANCELLATION_FEE, ride.getRider().getWallet().getBalance());
        ride.cancel(fee);
        if (fee > 0) {
            ride.getRider().getWallet().deduct(fee);
        }
        ride.getDriver().releaseWithoutMoving(round2(fee * DRIVER_SHARE));
    }

    public void rateDriver(Ride ride, int stars) {
        if (ride.getStatus() != RideStatus.COMPLETED) {
            throw new InvalidRideStateException("Only a completed ride can be rated");
        }
        ride.getDriver().addRating(stars);
    }

    private double roadDistance(Location from, Location to) {
        return Math.round(from.distanceKmTo(to) * ROAD_FACTOR * 10.0) / 10.0;
    }

    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
