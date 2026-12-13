package com.time.oops;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocationTest {

    @Test
    void distanceToSelfIsZero() {
        Location tNagar = ChennaiArea.T_NAGAR.location();
        assertEquals(0.0, tNagar.distanceKmTo(tNagar), 1e-9);
    }

    @Test
    void distanceIsTheSameBothWays() {
        Location a = ChennaiArea.ADYAR.location();
        Location b = ChennaiArea.ANNA_NAGAR.location();
        assertEquals(a.distanceKmTo(b), b.distanceKmTo(a), 1e-9);
    }

    @Test
    void knownChennaiDistancesAreSensible() {
        // straight-line figures, checked against a map: T. Nagar to Adyar about 5 km, Tambaram to Anna Nagar about 21 km
        double tNagarToAdyar = ChennaiArea.T_NAGAR.location().distanceKmTo(ChennaiArea.ADYAR.location());
        double tambaramToAnnaNagar = ChennaiArea.TAMBARAM.location().distanceKmTo(ChennaiArea.ANNA_NAGAR.location());
        assertTrue(tNagarToAdyar > 4 && tNagarToAdyar < 6.5, "T. Nagar to Adyar was " + tNagarToAdyar);
        assertTrue(tambaramToAnnaNagar > 19 && tambaramToAnnaNagar < 24, "Tambaram to Anna Nagar was " + tambaramToAnnaNagar);
    }

    @Test
    void coordinatesOutOfRangeAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Location("Nowhere", 91, 80));
        assertThrows(IllegalArgumentException.class, () -> new Location("Nowhere", 13, 181));
    }

    @Test
    void locationsWithTheSameValuesAreEqual() {
        assertEquals(new Location("X", 13.0, 80.0), new Location("X", 13.0, 80.0));
        assertNotEquals(new Location("X", 13.0, 80.0), new Location("X", 13.0, 80.1));
    }
}
