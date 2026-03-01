package com.parkinglot.model;

import com.parkinglot.display.ParkingObserver;
import com.parkinglot.exception.ParkingLotFullException;
import com.parkinglot.exception.VehicleNotFoundException;
import com.parkinglot.strategy.SpotAllocationStrategy;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Singleton ParkingLot — the top-level aggregate that owns all floors,
 * manages active tickets, handles concurrency, and notifies observers.
 */
public class ParkingLot {

    private static volatile ParkingLot instance;

    private final String name;
    private final List<ParkingFloor> floors;
    private final Map<String, Ticket> activeTickets;   // key = licensePlate
    private final ReentrantLock lock;
    private final List<ParkingObserver> observers;
    private SpotAllocationStrategy allocationStrategy;

    // ── Private constructor ──────────────────────────────────────────────

    private ParkingLot(String name, List<ParkingFloor> floors, SpotAllocationStrategy allocationStrategy) {
        this.name = name;
        this.floors = new ArrayList<>(floors);
        this.activeTickets = new HashMap<>();
        this.lock = new ReentrantLock(true); // fair lock
        this.observers = new ArrayList<>();
        this.allocationStrategy = allocationStrategy;
    }

    // ── Singleton access ─────────────────────────────────────────────────

    public static ParkingLot getInstance(String name, List<ParkingFloor> floors, SpotAllocationStrategy strategy) {
        if (instance == null) {
            synchronized (ParkingLot.class) {
                if (instance == null) {
                    instance = new ParkingLot(name, floors, strategy);
                }
            }
        }
        return instance;
    }

    public static ParkingLot getInstance() {
        if (instance == null) {
            throw new IllegalStateException("ParkingLot has not been initialized. Call getInstance(name, floors, strategy) first.");
        }
        return instance;
    }

    /**
     * Reset the singleton (useful for testing).
     */
    public static void resetInstance() {
        synchronized (ParkingLot.class) {
            instance = null;
        }
    }

    // ── Core operations ──────────────────────────────────────────────────

    /**
     * Check-in a vehicle: allocate a spot and issue a ticket.
     *
     * @param vehicle the vehicle entering the lot
     * @return the issued Ticket
     * @throws ParkingLotFullException if no spot is available for the vehicle type
     */
    public Ticket checkIn(Vehicle vehicle) {
        lock.lock();
        try {
            if (activeTickets.containsKey(vehicle.getLicensePlate())) {
                throw new IllegalStateException("Vehicle " + vehicle.getLicensePlate() + " is already parked.");
            }

            ParkingSpot spot = allocationStrategy.allocate(floors, vehicle.getType())
                    .orElseThrow(() -> new ParkingLotFullException(
                            "No available spot for vehicle type: " + vehicle.getType()));

            spot.assignVehicle(vehicle);
            Ticket ticket = new Ticket(vehicle, spot, LocalDateTime.now());
            activeTickets.put(vehicle.getLicensePlate(), ticket);

            notifyObservers();
            return ticket;

        } finally {
            lock.unlock();
        }
    }

    /**
     * Check-out a vehicle: free the spot, close the ticket with fee.
     *
     * @param licensePlate the license plate of the vehicle exiting
     * @param fee the calculated fee
     * @return the closed Ticket
     * @throws VehicleNotFoundException if no active ticket for the plate
     */
    public Ticket checkOut(String licensePlate, double fee) {
        lock.lock();
        try {
            Ticket ticket = activeTickets.remove(licensePlate);
            if (ticket == null) {
                throw new VehicleNotFoundException("No active ticket found for: " + licensePlate);
            }

            ticket.closeTicket(LocalDateTime.now(), fee);
            ticket.getSpot().freeSpot();

            notifyObservers();
            return ticket;

        } finally {
            lock.unlock();
        }
    }

    // ── Availability ─────────────────────────────────────────────────────

    public Map<SpotType, Integer> getAvailability() {
        lock.lock();
        try {
            Map<SpotType, Integer> availability = new EnumMap<>(SpotType.class);
            for (SpotType type : SpotType.values()) {
                availability.put(type, 0);
            }
            for (ParkingFloor floor : floors) {
                for (SpotType type : SpotType.values()) {
                    availability.merge(type, floor.getAvailableCount(type), Integer::sum);
                }
            }
            return availability;
        } finally {
            lock.unlock();
        }
    }

    // ── Observer pattern ─────────────────────────────────────────────────

    public void registerObserver(ParkingObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(ParkingObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers() {
        Map<SpotType, Integer> availability = getAvailabilityInternal();
        for (ParkingObserver observer : observers) {
            observer.update(availability);
        }
    }

    /**
     * Internal method called while lock is already held — avoids re-acquiring.
     */
    private Map<SpotType, Integer> getAvailabilityInternal() {
        Map<SpotType, Integer> availability = new EnumMap<>(SpotType.class);
        for (SpotType type : SpotType.values()) {
            availability.put(type, 0);
        }
        for (ParkingFloor floor : floors) {
            for (SpotType type : SpotType.values()) {
                availability.merge(type, floor.getAvailableCount(type), Integer::sum);
            }
        }
        return availability;
    }

    // ── Getters ──────────────────────────────────────────────────────────

    public String getName() {
        return name;
    }

    public List<ParkingFloor> getFloors() {
        return Collections.unmodifiableList(floors);
    }

    public Ticket getActiveTicket(String licensePlate) {
        lock.lock();
        try {
            return activeTickets.get(licensePlate);
        } finally {
            lock.unlock();
        }
    }

    public int getActiveTicketCount() {
        lock.lock();
        try {
            return activeTickets.size();
        } finally {
            lock.unlock();
        }
    }

    public void setAllocationStrategy(SpotAllocationStrategy strategy) {
        lock.lock();
        try {
            this.allocationStrategy = strategy;
        } finally {
            lock.unlock();
        }
    }
}

