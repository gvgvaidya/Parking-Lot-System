package com.parkinglot.factory;

import com.parkinglot.exception.InvalidVehicleException;
import com.parkinglot.model.Vehicle;
import com.parkinglot.model.VehicleType;

/**
 * Factory for creating Vehicle instances with input validation.
 */
public class VehicleFactory {

    private VehicleFactory() {
        // Utility class — prevent instantiation
    }

    /**
     * Create a vehicle with the given license plate and type.
     *
     * @param licensePlate the vehicle's license plate (must not be null or blank)
     * @param type the type of vehicle
     * @return a new Vehicle instance
     * @throws InvalidVehicleException if licensePlate is null or blank
     */
    public static Vehicle createVehicle(String licensePlate, VehicleType type) {
        if (licensePlate == null || licensePlate.trim().isEmpty()) {
            throw new InvalidVehicleException("License plate cannot be null or blank.");
        }
        if (type == null) {
            throw new InvalidVehicleException("Vehicle type cannot be null.");
        }
        return new Vehicle(licensePlate.trim().toUpperCase(), type);
    }
}

