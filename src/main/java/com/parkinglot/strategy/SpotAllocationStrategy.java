package com.parkinglot.strategy;

import com.parkinglot.model.ParkingFloor;
import com.parkinglot.model.ParkingSpot;
import com.parkinglot.model.VehicleType;

import java.util.List;
import java.util.Optional;

/**
 * Strategy interface for allocating a parking spot to a vehicle.
 */
public interface SpotAllocationStrategy {

    /**
     * Find and return an available parking spot for the given vehicle type.
     *
     * @param floors the list of parking floors to search
     * @param vehicleType the type of vehicle requesting a spot
     * @return an Optional containing the allocated spot, or empty if none available
     */
    Optional<ParkingSpot> allocate(List<ParkingFloor> floors, VehicleType vehicleType);
}

