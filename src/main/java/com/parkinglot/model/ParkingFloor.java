package com.parkinglot.model;

import java.util.*;

public class ParkingFloor {
    private final int floorNumber;
    private final Map<SpotType, List<ParkingSpot>> spotsByType;

    public ParkingFloor(int floorNumber, List<ParkingSpot> spots) {
        this.floorNumber = floorNumber;
        this.spotsByType = new EnumMap<>(SpotType.class);
        for (SpotType type : SpotType.values()) {
            this.spotsByType.put(type, new ArrayList<>());
        }
        for (ParkingSpot spot : spots) {
            this.spotsByType.get(spot.getSpotType()).add(spot);
        }
    }

    public Optional<ParkingSpot> findAvailableSpot(SpotType type) {
        return spotsByType.getOrDefault(type, Collections.emptyList())
                .stream()
                .filter(ParkingSpot::isAvailable)
                .findFirst();
    }

    public int getAvailableCount(SpotType type) {
        return (int) spotsByType.getOrDefault(type, Collections.emptyList())
                .stream()
                .filter(ParkingSpot::isAvailable)
                .count();
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public Map<SpotType, List<ParkingSpot>> getSpotsByType() {
        return Collections.unmodifiableMap(spotsByType);
    }

    @Override
    public String toString() {
        return "ParkingFloor{floor=" + floorNumber + "}";
    }
}

