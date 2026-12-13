package com.time.oops;

import java.time.LocalTime;

/**
 * A short walk through the Chennai Ride App.
 */
public class Main {

    public static void main(String[] args) {
        RideService app = new RideService();
        app.registerDriver(new Driver("Murugan", "9840012345", new Auto("TN 09 AB 1234"), ChennaiArea.T_NAGAR.location()));
        app.registerDriver(new Driver("Selvam", "9841123456", new Auto("TN 10 CD 5678"), ChennaiArea.ADYAR.location()));
        app.registerDriver(new Driver("Karthi", "9444234567", new Bike("TN 07 EF 4321"), ChennaiArea.GUINDY.location()));
        app.registerDriver(new Driver("Fathima", "9962345678", new SedanCab("TN 22 GH 9876"), ChennaiArea.CHENNAI_AIRPORT.location()));

        Rider divya = new Rider("Divya", "9876543210", 500);
        Rider arun = new Rider("Arun", "9123456789", 60);

        System.out.println("== Divya books an auto from T. Nagar to Marina Beach at 9:30 (peak hour)");
        Ride morning = app.bookRide(divya, ChennaiArea.T_NAGAR.location(), ChennaiArea.MARINA_BEACH.location(),
                VehicleType.AUTO, LocalTime.of(9, 30));
        System.out.println(morning + " with " + morning.getDriver());
        app.startRide(morning);
        app.completeRide(morning);
        app.rateDriver(morning, 5);
        System.out.printf("Wallet left: Rs %.2f | %s earned Rs %.2f, rating %.1f%n", divya.getWallet().getBalance(),
                morning.getDriver().getName(), morning.getDriver().getEarnings(), morning.getDriver().getAverageRating());

        System.out.println("\n== Same trip at 14:00 costs less (standard fare)");
        System.out.printf("Estimate: Rs %.2f%n", app.estimateFare(VehicleType.AUTO, ChennaiArea.T_NAGAR.location(),
                ChennaiArea.MARINA_BEACH.location(), LocalTime.of(14, 0)));

        System.out.println("\n== Arun asks for a cab to the airport at 23:30 with Rs 60 in his wallet");
        try {
            app.bookRide(arun, ChennaiArea.ANNA_NAGAR.location(), ChennaiArea.CHENNAI_AIRPORT.location(),
                    VehicleType.SEDAN_CAB, LocalTime.of(23, 30));
        } catch (RideException e) {
            System.out.println("Refused: " + e.getMessage());
        }

        System.out.println("\n== Arun books a bike from Guindy to Velachery, then cancels");
        Ride bike = app.bookRide(arun, ChennaiArea.GUINDY.location(), ChennaiArea.VELACHERY.location(),
                VehicleType.BIKE, LocalTime.of(13, 0));
        System.out.println(bike);
        app.cancelRide(bike);
        System.out.printf("%s, charged Rs %.2f, wallet left Rs %.2f%n", bike.getStatus(), bike.getAmountCharged(),
                arun.getWallet().getBalance());

        System.out.println("\n== No MINI_CAB is registered");
        try {
            app.bookRide(divya, ChennaiArea.PORUR.location(), ChennaiArea.TAMBARAM.location(),
                    VehicleType.MINI_CAB, LocalTime.of(12, 0));
        } catch (RideException e) {
            System.out.println("Refused: " + e.getMessage());
        }
    }
}
