package com.parkinglot.strategy;

import java.time.Duration;

/**
 * Fee calculation for motorcycles.
 * Base rate: $1.00 per hour (prorated per minute).
 */
public class MotorcycleFeeStrategy implements FeeCalculationStrategy {

    private static final double RATE_PER_HOUR = 1.00;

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

