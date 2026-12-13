package com.time.oops;

/**
 * Anything that riders can rate from 1 to 5 stars.
 */
public interface Rateable {

    void addRating(int stars);

    /** Average of all ratings, or 0 when nobody has rated yet. */
    double getAverageRating();
}
