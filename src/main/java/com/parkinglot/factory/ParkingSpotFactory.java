package com.parkinglot.factory;

import com.parkinglot.model.ParkingSpot;
import com.parkinglot.model.SpotType;

import java.util.ArrayList;
import java.util.List;

/**
 * Factory for bulk-creating ParkingSpot instances for a floor.
 * Spot IDs are generated as: F{floor}-{typePrefix}{number}
 * e.g., F1-C01 (compact), F1-R01 (regular), F1-L01 (large)
 */
public class ParkingSpotFactory {

    private ParkingSpotFactory() {
        // Utility class — prevent instantiation
    }

    /**
     * Create a list of parking spots for a given floor.
     *
     * @param floorNumber  the floor number
     * @param compactCount number of compact spots (for motorcycles)
     * @param regularCount number of regular spots (for cars)
     * @param largeCount   number of large spots (for buses)
     * @return a list of ParkingSpot instances
     */
    public static List<ParkingSpot> createSpots(int floorNumber, int compactCount, int regularCount, int largeCount) {
        List<ParkingSpot> spots = new ArrayList<>();

        for (int i = 1; i <= compactCount; i++) {
            String id = String.format("F%d-C%02d", floorNumber, i);
            spots.add(new ParkingSpot(id, SpotType.COMPACT));
        }
        for (int i = 1; i <= regularCount; i++) {
            String id = String.format("F%d-R%02d", floorNumber, i);
            spots.add(new ParkingSpot(id, SpotType.REGULAR));
        }
        for (int i = 1; i <= largeCount; i++) {
            String id = String.format("F%d-L%02d", floorNumber, i);
            spots.add(new ParkingSpot(id, SpotType.LARGE));
        }

        return spots;
    }
}

