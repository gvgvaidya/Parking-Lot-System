package com.parkinglot.strategy;

import com.parkinglot.model.*;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Default spot allocation strategy.
 * Maps vehicle types to compatible spot types and iterates floors in order,
 * returning the first available spot found.
 *
 * Mapping:
 *   MOTORCYCLE → COMPACT
 *   CAR        → REGULAR
 *   BUS        → LARGE
 */
public class DefaultSpotAllocationStrategy implements SpotAllocationStrategy {

    private static final Map<VehicleType, SpotType> TYPE_MAPPING = new EnumMap<>(VehicleType.class);

    static {
        TYPE_MAPPING.put(VehicleType.MOTORCYCLE, SpotType.COMPACT);
        TYPE_MAPPING.put(VehicleType.CAR, SpotType.REGULAR);
        TYPE_MAPPING.put(VehicleType.BUS, SpotType.LARGE);
    }

    @Override
    public Optional<ParkingSpot> allocate(List<ParkingFloor> floors, VehicleType vehicleType) {
        SpotType requiredSpotType = TYPE_MAPPING.get(vehicleType);
        if (requiredSpotType == null) {
            return Optional.empty();
        }
        for (ParkingFloor floor : floors) {
            Optional<ParkingSpot> spot = floor.findAvailableSpot(requiredSpotType);
            if (spot.isPresent()) {
                return spot;
            }
        }
        return Optional.empty();
    }

    /**
     * Returns the spot type required for a given vehicle type.
     */
    public static SpotType getSpotTypeForVehicle(VehicleType vehicleType) {
        return TYPE_MAPPING.get(vehicleType);
    }
}

