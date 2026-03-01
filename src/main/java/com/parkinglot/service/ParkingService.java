package com.parkinglot.service;

import com.parkinglot.model.ParkingLot;
import com.parkinglot.model.Ticket;
import com.parkinglot.model.Vehicle;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * High-level service / facade for parking operations.
 * Coordinates between the ParkingLot singleton and the FeeCalculationService.
 */
public class ParkingService {

    private final ParkingLot parkingLot;
    private final FeeCalculationService feeService;

    public ParkingService(ParkingLot parkingLot, FeeCalculationService feeService) {
        this.parkingLot = parkingLot;
        this.feeService = feeService;
    }

    /**
     * Park a vehicle — find a spot, issue a ticket.
     *
     * @param vehicle the vehicle to park
     * @return the parking ticket
     */
    public Ticket parkVehicle(Vehicle vehicle) {
        return parkingLot.checkIn(vehicle);
    }

    /**
     * Unpark a vehicle — calculate the fee, free the spot, close the ticket.
     *
     * @param licensePlate the vehicle's license plate
     * @return the closed ticket (with fee and exit time)
     */
    public Ticket unparkVehicle(String licensePlate) {
        Ticket ticket = parkingLot.getActiveTicket(licensePlate);
        if (ticket == null) {
            throw new com.parkinglot.exception.VehicleNotFoundException(
                    "No active ticket for: " + licensePlate);
        }

        Duration duration = Duration.between(ticket.getEntryTime(), LocalDateTime.now());
        double fee = feeService.calculateFee(ticket.getVehicle().getType(), duration);

        return parkingLot.checkOut(licensePlate, fee);
    }
}

