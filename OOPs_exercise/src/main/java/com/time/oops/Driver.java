package com.time.oops;

/**
 * A person who drives one vehicle. Drivers can be rated, so Driver implements Rateable.
 */
public class Driver extends Person implements Rateable {

    private final Vehicle vehicle;
    private Location currentLocation;
    private boolean available = true;
    private double earnings;
    private int ratingCount;
    private int ratingTotal;

    public Driver(String name, String phone, Vehicle vehicle, Location startLocation) {
        super(name, phone);
        if (vehicle == null || startLocation == null) {
            throw new IllegalArgumentException("Vehicle and start location are required");
        }
        this.vehicle = vehicle;
        this.currentLocation = startLocation;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public Location getCurrentLocation() {
        return currentLocation;
    }

    public boolean isAvailable() {
        return available;
    }

    public double getEarnings() {
        return earnings;
    }

    void assignRide() {
        available = false;
    }

    void finishRide(Location dropLocation, double amountEarned) {
        currentLocation = dropLocation;
        earnings += amountEarned;
        available = true;
    }

    void releaseWithoutMoving(double amountEarned) {
        earnings += amountEarned;
        available = true;
    }

    @Override
    public void addRating(int stars) {
        if (stars < 1 || stars > 5) {
            throw new IllegalArgumentException("Rating must be 1 to 5 stars");
        }
        ratingCount++;
        ratingTotal += stars;
    }

    @Override
    public double getAverageRating() {
        return ratingCount == 0 ? 0 : (double) ratingTotal / ratingCount;
    }

    @Override
    public String getRole() {
        return "Driver";
    }
}
