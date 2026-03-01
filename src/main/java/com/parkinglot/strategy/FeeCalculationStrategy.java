package com.parkinglot.strategy;

import java.time.Duration;

/**
 * Strategy interface for calculating parking fees.
 * Each vehicle type has its own fee calculation strategy.
 */
public interface FeeCalculationStrategy {

    /**
     * Calculate the parking fee for the given duration of stay.
     *
     * @param duration the time the vehicle spent in the parking lot
     * @return the fee amount
     */
    double calculateFee(Duration duration);
}

