package com.time.oops;

/**
 * Well-known places in Chennai with approximate coordinates. An enum gives a fixed, safe list of choices.
 */
public enum ChennaiArea {
    T_NAGAR("T. Nagar", 13.0418, 80.2341),
    ADYAR("Adyar", 13.0012, 80.2565),
    ANNA_NAGAR("Anna Nagar", 13.0850, 80.2101),
    VELACHERY("Velachery", 12.9815, 80.2180),
    GUINDY("Guindy", 13.0067, 80.2206),
    EGMORE("Egmore", 13.0732, 80.2609),
    MARINA_BEACH("Marina Beach", 13.0500, 80.2824),
    MYLAPORE("Mylapore", 13.0368, 80.2676),
    PORUR("Porur", 13.0382, 80.1565),
    TAMBARAM("Tambaram", 12.9249, 80.1000),
    CHENNAI_AIRPORT("Chennai Airport", 12.9941, 80.1709),
    CENTRAL_STATION("Chennai Central", 13.0827, 80.2750),
    SHOLINGANALLUR("Sholinganallur", 12.9010, 80.2279);

    private final String displayName;
    private final Location location;

    ChennaiArea(String displayName, double latitude, double longitude) {
        this.displayName = displayName;
        this.location = new Location(displayName, latitude, longitude);
    }

    public Location location() {
        return location;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
