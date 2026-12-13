package com.time.oops;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A person who books rides and pays from a wallet.
 */
public class Rider extends Person {

    private final Wallet wallet;
    private final List<Ride> rideHistory = new ArrayList<>();

    public Rider(String name, String phone, double walletBalance) {
        super(name, phone);
        this.wallet = new Wallet(walletBalance);
    }

    public Wallet getWallet() {
        return wallet;
    }

    /** A read-only view: callers cannot add or remove rides behind the rider's back. */
    public List<Ride> getRideHistory() {
        return Collections.unmodifiableList(rideHistory);
    }

    void recordRide(Ride ride) {
        rideHistory.add(ride);
    }

    @Override
    public String getRole() {
        return "Rider";
    }
}
