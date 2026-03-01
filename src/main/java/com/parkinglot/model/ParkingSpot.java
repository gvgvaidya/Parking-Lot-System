package com.parkinglot.model;

public class ParkingSpot {
    private final String spotId;
    private final SpotType spotType;
    private SpotStatus status;
    private Vehicle currentVehicle;

    public ParkingSpot(String spotId, SpotType spotType) {
        this.spotId = spotId;
        this.spotType = spotType;
        this.status = SpotStatus.AVAILABLE;
        this.currentVehicle = null;
    }

    public boolean isAvailable() {
        return status == SpotStatus.AVAILABLE;
    }

    public void assignVehicle(Vehicle vehicle) {
        if (!isAvailable()) {
            throw new IllegalStateException("Spot " + spotId + " is not available.");
        }
        this.currentVehicle = vehicle;
        this.status = SpotStatus.OCCUPIED;
    }

    public void freeSpot() {
        this.currentVehicle = null;
        this.status = SpotStatus.AVAILABLE;
    }

    public String getSpotId() {
        return spotId;
    }

    public SpotType getSpotType() {
        return spotType;
    }

    public SpotStatus getStatus() {
        return status;
    }

    public Vehicle getCurrentVehicle() {
        return currentVehicle;
    }

    public void setStatus(SpotStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "ParkingSpot{id='" + spotId + "', type=" + spotType + ", status=" + status + "}";
    }
}

