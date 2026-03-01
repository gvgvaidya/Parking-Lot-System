package com.parkinglot.display;

import com.parkinglot.model.SpotType;

import java.util.Map;

/**
 * Observer interface for parking lot availability changes.
 */
public interface ParkingObserver {

    /**
     * Called when parking lot availability changes.
     *
     * @param availability a map of spot types to their available count
     */
    void update(Map<SpotType, Integer> availability);
}

