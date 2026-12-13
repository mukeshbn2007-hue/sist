package com.time.oops;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RideServiceTest {

    private static final LocalTime NOON = LocalTime.NOON;

    private RideService app;
    private Driver nearAuto;
    private Driver farAuto;
    private Driver bike;
    private Rider divya;
    private final Location pickup = ChennaiArea.T_NAGAR.location();
    private final Location drop = ChennaiArea.MARINA_BEACH.location();

    @BeforeEach
    void setUp() {
        app = new RideService();
        nearAuto = new Driver("Murugan", "9840012345", new Auto("TN 09 AB 1234"), ChennaiArea.GUINDY.location());
        farAuto = new Driver("Selvam", "9841123456", new Auto("TN 10 CD 5678"), ChennaiArea.TAMBARAM.location());
        bike = new Driver("Karthi", "9444234567", new Bike("TN 07 EF 4321"), ChennaiArea.T_NAGAR.location());
        app.registerDriver(farAuto);
        app.registerDriver(nearAuto);
        app.registerDriver(bike);
        divya = new Rider("Divya", "9876543210", 1000);
    }

    @Test
    void booking_picksTheNearestFreeDriverOfTheRightVehicle() {
        Ride ride = app.bookRide(divya, pickup, drop, VehicleType.AUTO, NOON);

        assertSame(nearAuto, ride.getDriver());
        assertEquals(RideStatus.ACCEPTED, ride.getStatus());
        assertFalse(nearAuto.isAvailable());
        assertTrue(farAuto.isAvailable());
    }

    @Test
    void secondBooking_goesToTheNextDriverWhileTheFirstIsBusy() {
        app.bookRide(divya, pickup, drop, VehicleType.AUTO, NOON);

        Ride second = app.bookRide(new Rider("Arun", "9123456789", 1000), pickup, drop, VehicleType.AUTO, NOON);

        assertSame(farAuto, second.getDriver());
    }

    @Test
    void booking_withNoDriverForThatVehicle_isRefused() {
        assertThrows(NoDriverAvailableException.class,
                () -> app.bookRide(divya, pickup, drop, VehicleType.SEDAN_CAB, NOON));
        assertEquals(Optional.empty(), app.findNearestDriver(VehicleType.MINI_CAB, pickup));
    }

    @Test
    void booking_whenAllDriversAreBusy_isRefused() {
        app.bookRide(divya, pickup, drop, VehicleType.BIKE, NOON);

        assertThrows(NoDriverAvailableException.class,
                () -> app.bookRide(new Rider("Arun", "9123456789", 1000), pickup, drop, VehicleType.BIKE, NOON));
    }

    @Test
    void booking_pickupEqualToDrop_isRefused() {
        assertThrows(IllegalArgumentException.class, () -> app.bookRide(divya, pickup, pickup, VehicleType.AUTO, NOON));
    }

    @Test
    void booking_withTooLittleMoney_isRefusedAndTheDriverStaysFree() {
        Rider broke = new Rider("Arun", "9123456789", 10);

        assertThrows(InsufficientBalanceException.class, () -> app.bookRide(broke, pickup, drop, VehicleType.AUTO, NOON));
        assertTrue(nearAuto.isAvailable());
        assertTrue(broke.getRideHistory().isEmpty());
    }

    @Test
    void peakHourBooking_costsMoreThanTheSameTripAtNoon() {
        double noon = app.estimateFare(VehicleType.AUTO, pickup, drop, NOON);
        double peak = app.estimateFare(VehicleType.AUTO, pickup, drop, LocalTime.of(9, 0));

        assertEquals(noon * 1.5, peak, 0.02);
    }

    @Test
    void fullRide_chargesTheRider_paysTheDriver_andMovesTheDriverToTheDrop() {
        Ride ride = app.bookRide(divya, pickup, drop, VehicleType.AUTO, NOON);
        double fare = ride.getFare();

        app.startRide(ride);
        app.completeRide(ride);

        assertEquals(RideStatus.COMPLETED, ride.getStatus());
        assertEquals(1000 - fare, divya.getWallet().getBalance(), 0.001);
        assertEquals(fare, ride.getAmountCharged(), 0.001);
        assertEquals(fare * 0.8, nearAuto.getEarnings(), 0.01);
        assertEquals(drop, nearAuto.getCurrentLocation());
        assertTrue(nearAuto.isAvailable());
        assertEquals(1, divya.getRideHistory().size());
    }

    @Test
    void ride_cannotSkipStepsOrRepeatThem() {
        Ride ride = app.bookRide(divya, pickup, drop, VehicleType.AUTO, NOON);

        assertThrows(InvalidRideStateException.class, () -> app.completeRide(ride));   // not started yet
        app.startRide(ride);
        assertThrows(InvalidRideStateException.class, () -> app.startRide(ride));      // already started
        assertThrows(InvalidRideStateException.class, () -> app.cancelRide(ride));     // too late to cancel
        app.completeRide(ride);
        assertThrows(InvalidRideStateException.class, () -> app.completeRide(ride));   // cannot be charged twice
        assertEquals(1000 - ride.getFare(), divya.getWallet().getBalance(), 0.001);
    }

    @Test
    void completing_whenTheWalletIsNowShort_leavesTheRideStartedAndUnpaid() {
        Rider rider = new Rider("Arun", "9123456789", 200);
        Ride ride = app.bookRide(rider, pickup, drop, VehicleType.AUTO, NOON);
        app.startRide(ride);
        rider.getWallet().deduct(190);   // spends the money during the ride

        assertThrows(InsufficientBalanceException.class, () -> app.completeRide(ride));
        assertEquals(RideStatus.STARTED, ride.getStatus());
        assertEquals(0.0, ride.getAmountCharged(), 0.0);
    }

    @Test
    void cancelling_beforeTheStart_chargesTheFeeAndFreesTheDriverWhereTheyWere() {
        Ride ride = app.bookRide(divya, pickup, drop, VehicleType.AUTO, NOON);

        app.cancelRide(ride);

        assertEquals(RideStatus.CANCELLED, ride.getStatus());
        assertEquals(20.0, ride.getAmountCharged(), 0.001);
        assertEquals(980.0, divya.getWallet().getBalance(), 0.001);
        assertTrue(nearAuto.isAvailable());
        assertEquals(ChennaiArea.GUINDY.location(), nearAuto.getCurrentLocation());
        assertEquals(16.0, nearAuto.getEarnings(), 0.001);
    }

    @Test
    void rating_onlyAfterACompletedRide_andOnlyOneToFiveStars() {
        Ride ride = app.bookRide(divya, pickup, drop, VehicleType.AUTO, NOON);
        assertThrows(InvalidRideStateException.class, () -> app.rateDriver(ride, 5));

        app.startRide(ride);
        app.completeRide(ride);
        assertThrows(IllegalArgumentException.class, () -> app.rateDriver(ride, 6));
        app.rateDriver(ride, 5);
        app.rateDriver(ride, 4);

        assertEquals(4.5, nearAuto.getAverageRating(), 0.001);
    }

    @Test
    void personDetails_areValidated() {
        assertThrows(IllegalArgumentException.class, () -> new Rider(" ", "9876543210", 0));
        assertThrows(IllegalArgumentException.class, () -> new Rider("Divya", "12345", 0));
        assertThrows(IllegalArgumentException.class, () -> new Rider("Divya", "9876543210", -1));
    }

    @Test
    void rideHistory_cannotBeChangedFromOutside() {
        app.bookRide(divya, pickup, drop, VehicleType.AUTO, NOON);

        assertThrows(UnsupportedOperationException.class, () -> divya.getRideHistory().clear());
    }

    @Test
    void walletRules_rejectBadAmounts() {
        Wallet wallet = new Wallet(100);
        assertThrows(IllegalArgumentException.class, () -> wallet.add(0));
        assertThrows(IllegalArgumentException.class, () -> wallet.deduct(-5));
        assertThrows(InsufficientBalanceException.class, () -> wallet.deduct(100.01));
        wallet.deduct(100);
        assertEquals(0.0, wallet.getBalance(), 0.0);
    }

    @Test
    void peopleAndDriversShowTheirOwnRole() {
        Person[] people = {divya, nearAuto};
        assertEquals("Rider", people[0].getRole());
        assertEquals("Driver", people[1].getRole());
        assertTrue(people[1] instanceof Rateable);
    }
}
