package com.time.oops;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FareTest {

    @Test
    void eachVehicleKnowsItsOwnPrices() {
        Vehicle[] fleet = {new Bike("tn01a1"), new Auto("tn01a2"), new MiniCab("tn01a3"), new SedanCab("tn01a4")};
        double[] base = {20, 30, 50, 70};
        double[] rate = {8, 15, 14, 18};
        int[] seats = {1, 3, 4, 4};

        for (int i = 0; i < fleet.length; i++) {
            assertEquals(base[i], fleet[i].getBaseFare(), fleet[i].toString());
            assertEquals(rate[i], fleet[i].getRatePerKm(), fleet[i].toString());
            assertEquals(seats[i], fleet[i].getPassengerCapacity(), fleet[i].toString());
        }
    }

    @Test
    void registrationNumberIsTrimmedAndUpperCased() {
        assertEquals("TN 09 AB 1234", new Auto("  tn 09 ab 1234 ").getRegistrationNumber());
        assertThrows(IllegalArgumentException.class, () -> new Auto("  "));
    }

    @Test
    void standardFare_isBasePlusRatePerKm() {
        // auto: 30 + 15 x 5 km
        assertEquals(105.0, new StandardFare().calculate(new Auto("TN1"), 5.0), 0.001);
    }

    @Test
    void peakFare_isOnePointFiveTimesStandard() {
        double standard = new StandardFare().calculate(new SedanCab("TN1"), 10);
        assertEquals(standard * 1.5, new PeakHourFare().calculate(new SedanCab("TN1"), 10), 0.01);
    }

    @Test
    void nightFare_isOnePointTwoFiveTimesStandard() {
        // bike: (20 + 8 x 4) x 1.25 = 65
        assertEquals(65.0, new NightFare().calculate(new Bike("TN1"), 4), 0.001);
    }

    @Test
    void sameCallDifferentStrategy_givesDifferentFares() {
        Vehicle auto = new Auto("TN1");
        FareStrategy[] strategies = {new StandardFare(), new PeakHourFare(), new NightFare()};
        double previous = 0;
        for (FareStrategy strategy : new FareStrategy[]{strategies[0], strategies[2], strategies[1]}) {
            double fare = strategy.calculate(auto, 8);
            assertTrue(fare > previous, strategy.name());
            previous = fare;
        }
    }

    @Test
    void negativeDistance_isRejected() {
        assertThrows(IllegalArgumentException.class, () -> new StandardFare().calculate(new Auto("TN1"), -1));
    }

    @Test
    void strategyChosenByTimeOfDay() {
        assertEquals("Peak hour x1.5", FareStrategies.forTime(LocalTime.of(9, 0)).name());
        assertEquals("Peak hour x1.5", FareStrategies.forTime(LocalTime.of(18, 59)).name());
        assertEquals("Standard", FareStrategies.forTime(LocalTime.of(14, 0)).name());
        assertEquals("Standard", FareStrategies.forTime(LocalTime.of(21, 0)).name());
        assertEquals("Night x1.25", FareStrategies.forTime(LocalTime.of(22, 0)).name());
        assertEquals("Night x1.25", FareStrategies.forTime(LocalTime.of(4, 59)).name());
        assertSame(FareStrategies.forTime(LocalTime.NOON), FareStrategies.forTime(LocalTime.of(15, 0)));
    }
}
