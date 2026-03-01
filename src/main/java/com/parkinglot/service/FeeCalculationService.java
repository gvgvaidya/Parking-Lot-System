package com.parkinglot.service;

import com.parkinglot.model.VehicleType;
import com.parkinglot.strategy.*;

import java.time.Duration;
import java.util.EnumMap;
import java.util.Map;

/**
 * Service responsible for selecting the appropriate fee strategy
 * and computing the parking fee.
 */
public class FeeCalculationService {

    private final Map<VehicleType, FeeCalculationStrategy> strategyMap;

    public FeeCalculationService() {
        strategyMap = new EnumMap<>(VehicleType.class);
        strategyMap.put(VehicleType.MOTORCYCLE, new MotorcycleFeeStrategy());
        strategyMap.put(VehicleType.CAR, new CarFeeStrategy());
        strategyMap.put(VehicleType.BUS, new BusFeeStrategy());
    }

    /**
     * Calculate the fee for a vehicle type and parking duration.
     *
     * @param vehicleType the type of vehicle
     * @param duration    how long the vehicle was parked
     * @return the computed fee
     */
    public double calculateFee(VehicleType vehicleType, Duration duration) {
        FeeCalculationStrategy strategy = strategyMap.get(vehicleType);
        if (strategy == null) {
            throw new IllegalArgumentException("No fee strategy for vehicle type: " + vehicleType);
        }
        return strategy.calculateFee(duration);
    }

    /**
     * Register a custom fee strategy for a vehicle type (Open/Closed principle).
     */
    public void registerStrategy(VehicleType type, FeeCalculationStrategy strategy) {
        strategyMap.put(type, strategy);
    }
}

