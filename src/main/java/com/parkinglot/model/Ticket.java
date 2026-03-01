package com.parkinglot.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class Ticket {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String ticketId;
    private final Vehicle vehicle;
    private final ParkingSpot spot;
    private final LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private double fee;

    public Ticket(Vehicle vehicle, ParkingSpot spot, LocalDateTime entryTime) {
        this.ticketId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.vehicle = vehicle;
        this.spot = spot;
        this.entryTime = entryTime;
    }

    public void closeTicket(LocalDateTime exitTime, double fee) {
        this.exitTime = exitTime;
        this.fee = fee;
    }

    public String getTicketId() {
        return ticketId;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public ParkingSpot getSpot() {
        return spot;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public double getFee() {
        return fee;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("+======================================+\n");
        sb.append("|          PARKING TICKET              |\n");
        sb.append("+======================================+\n");
        sb.append(String.format("| Ticket ID : %-24s |%n", ticketId));
        sb.append(String.format("| Vehicle   : %-24s |%n", vehicle.getLicensePlate()));
        sb.append(String.format("| Type      : %-24s |%n", vehicle.getType()));
        sb.append(String.format("| Spot      : %-24s |%n", spot.getSpotId()));
        sb.append(String.format("| Entry     : %-24s |%n", entryTime.format(FORMATTER)));
        if (exitTime != null) {
            sb.append(String.format("| Exit      : %-24s |%n", exitTime.format(FORMATTER)));
            sb.append(String.format("| Fee       : $%-23.2f |%n", fee));
        }
        sb.append("+======================================+");
        return sb.toString();
    }
}
