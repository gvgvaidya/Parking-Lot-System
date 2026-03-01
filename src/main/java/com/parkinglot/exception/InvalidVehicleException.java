package com.parkinglot.exception;

public class InvalidVehicleException extends IllegalArgumentException {
    public InvalidVehicleException(String message) {
        super(message);
    }
}

