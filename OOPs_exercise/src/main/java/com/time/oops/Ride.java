package com.time.oops;

/**
 * One trip. Its status only moves forward through the methods below; any other move is refused.
 */
public class Ride {

    private final int id;
    private final Rider rider;
    private final Driver driver;
    private final Location pickup;
    private final Location drop;
    private final double distanceKm;
    private final double fare;
    private final String fareLabel;
    private RideStatus status = RideStatus.ACCEPTED;
    private double amountCharged;

    Ride(int id, Rider rider, Driver driver, Location pickup, Location drop, double distanceKm,
         double fare, String fareLabel) {
        this.id = id;
        this.rider = rider;
        this.driver = driver;
        this.pickup = pickup;
        this.drop = drop;
        this.distanceKm = distanceKm;
        this.fare = fare;
        this.fareLabel = fareLabel;
    }

    public int getId() {
        return id;
    }

    public Rider getRider() {
        return rider;
    }

    public Driver getDriver() {
        return driver;
    }

    public Location getPickup() {
        return pickup;
    }

    public Location getDrop() {
        return drop;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public double getFare() {
        return fare;
    }

    public String getFareLabel() {
        return fareLabel;
    }

    public RideStatus getStatus() {
        return status;
    }

    /** What the rider was actually charged: the fare, the cancellation fee, or nothing. */
    public double getAmountCharged() {
        return amountCharged;
    }

    void start() {
        require(RideStatus.ACCEPTED, "start");
        status = RideStatus.STARTED;
    }

    void complete() {
        require(RideStatus.STARTED, "complete");
        status = RideStatus.COMPLETED;
        amountCharged = fare;
    }

    void cancel(double fee) {
        require(RideStatus.ACCEPTED, "cancel");
        status = RideStatus.CANCELLED;
        amountCharged = fee;
    }

    private void require(RideStatus expected, String action) {
        if (status != expected) {
            throw new InvalidRideStateException("Cannot " + action + " ride " + id + " while it is " + status);
        }
    }

    @Override
    public String toString() {
        return String.format("Ride #%d %s -> %s, %.1f km, Rs %.2f (%s) [%s]",
                id, pickup, drop, distanceKm, fare, fareLabel, status);
    }
}
