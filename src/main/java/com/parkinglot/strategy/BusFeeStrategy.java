package com.parkinglot.strategy;

import java.time.Duration;

/**
 * Fee calculation for buses.
 * Base rate: $5.00 per hour (rounded up to the next full hour).
 */
public class BusFeeStrategy implements FeeCalculationStrategy {

    private static final double RATE_PER_HOUR = 5.00;

    @Override
    public double calculateFee(Duration duration) {
        long minutes = duration.toMinutes();
        if (minutes <= 0) {
            return 0.0;
        }
        double hours = Math.ceil(minutes / 60.0);
        return hours * RATE_PER_HOUR;
    }
}

