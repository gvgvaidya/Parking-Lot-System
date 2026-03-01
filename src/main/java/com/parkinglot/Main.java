package com.parkinglot;

import com.parkinglot.display.DisplayBoard;
import com.parkinglot.factory.ParkingSpotFactory;
import com.parkinglot.factory.VehicleFactory;
import com.parkinglot.model.*;
import com.parkinglot.service.FeeCalculationService;
import com.parkinglot.service.ParkingService;
import com.parkinglot.strategy.DefaultSpotAllocationStrategy;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Main driver class -- demonstrates the Smart Parking Lot system.
 *
 * Creates a 3-floor parking lot, parks and unparks vehicles (including
 * concurrent operations), and shows fee calculation and display-board updates.
 */
public class Main {

    public static void main(String[] args) throws InterruptedException {

        System.out.println("===============================================");
        System.out.println("       SMART PARKING LOT SYSTEM DEMO          ");
        System.out.println("===============================================\n");

        // -- 1. Build floors with spots --
        // Floor 1: 5 compact, 10 regular, 2 large
        // Floor 2: 5 compact, 10 regular, 2 large
        // Floor 3: 3 compact,  5 regular, 3 large
        List<ParkingSpot> floor1Spots = ParkingSpotFactory.createSpots(1, 5, 10, 2);
        List<ParkingSpot> floor2Spots = ParkingSpotFactory.createSpots(2, 5, 10, 2);
        List<ParkingSpot> floor3Spots = ParkingSpotFactory.createSpots(3, 3, 5, 3);

        ParkingFloor floor1 = new ParkingFloor(1, floor1Spots);
        ParkingFloor floor2 = new ParkingFloor(2, floor2Spots);
        ParkingFloor floor3 = new ParkingFloor(3, floor3Spots);

        List<ParkingFloor> floors = Arrays.asList(floor1, floor2, floor3);

        // -- 2. Initialize singleton ParkingLot --
        ParkingLot.resetInstance(); // ensure clean state for demo
        ParkingLot parkingLot = ParkingLot.getInstance(
                "Downtown Smart Parking",
                floors,
                new DefaultSpotAllocationStrategy()
        );

        // -- 3. Register display board (Observer) --
        DisplayBoard mainBoard = new DisplayBoard("Main Entrance Display");
        parkingLot.registerObserver(mainBoard);

        // -- 4. Create services --
        FeeCalculationService feeService = new FeeCalculationService();
        ParkingService parkingService = new ParkingService(parkingLot, feeService);

        // -- 5. Sequential parking demo --
        System.out.println("-- Sequential Parking ---------------------\n");

        Vehicle car1 = VehicleFactory.createVehicle("ABC-1234", VehicleType.CAR);
        Vehicle car2 = VehicleFactory.createVehicle("XYZ-5678", VehicleType.CAR);
        Vehicle moto1 = VehicleFactory.createVehicle("MOTO-001", VehicleType.MOTORCYCLE);
        Vehicle bus1 = VehicleFactory.createVehicle("BUS-100", VehicleType.BUS);

        Ticket t1 = parkingService.parkVehicle(car1);
        System.out.println("Parked: " + car1.getLicensePlate() + " -> Spot " + t1.getSpot().getSpotId());

        Ticket t2 = parkingService.parkVehicle(car2);
        System.out.println("Parked: " + car2.getLicensePlate() + " -> Spot " + t2.getSpot().getSpotId());

        Ticket t3 = parkingService.parkVehicle(moto1);
        System.out.println("Parked: " + moto1.getLicensePlate() + " -> Spot " + t3.getSpot().getSpotId());

        Ticket t4 = parkingService.parkVehicle(bus1);
        System.out.println("Parked: " + bus1.getLicensePlate() + " -> Spot " + t4.getSpot().getSpotId());

        // -- 6. Simulate time passage and unpark --
        System.out.println("\n-- Simulating 2-second wait (represents parking duration) --\n");
        Thread.sleep(2000);

        Ticket closed1 = parkingService.unparkVehicle("ABC-1234");
        System.out.println(closed1);

        Ticket closed2 = parkingService.unparkVehicle("BUS-100");
        System.out.println(closed2);

        // -- 7. Concurrent parking demo --
        System.out.println("\n-- Concurrent Parking (10 cars via thread pool) ----------\n");

        ExecutorService executor = Executors.newFixedThreadPool(5);

        for (int i = 1; i <= 10; i++) {
            final int idx = i;
            executor.submit(() -> {
                try {
                    Vehicle v = VehicleFactory.createVehicle("CONC-" + String.format("%03d", idx), VehicleType.CAR);
                    Ticket ticket = parkingService.parkVehicle(v);
                    System.out.println("[Thread " + Thread.currentThread().getName() + "] Parked "
                            + v.getLicensePlate() + " -> " + ticket.getSpot().getSpotId());
                } catch (Exception e) {
                    System.out.println("[Thread " + Thread.currentThread().getName() + "] FAILED: " + e.getMessage());
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);

        // -- 8. Show final availability --
        System.out.println("\n-- Final Availability ---------------------");
        parkingLot.getAvailability().forEach((type, count) ->
                System.out.println("  " + type + " : " + count + " spots available")
        );

        System.out.println("\nActive tickets: " + parkingLot.getActiveTicketCount());

        // -- 9. Unpark all concurrent vehicles --
        System.out.println("\n-- Unparking all concurrent vehicles ------\n");
        for (int i = 1; i <= 10; i++) {
            String plate = "CONC-" + String.format("%03d", i);
            try {
                Ticket ct = parkingService.unparkVehicle(plate);
                System.out.println("Unparked: " + plate + " | Fee: $" + String.format("%.2f", ct.getFee()));
            } catch (Exception e) {
                System.out.println("Could not unpark " + plate + ": " + e.getMessage());
            }
        }

        // Also unpark remaining sequential vehicles
        try { parkingService.unparkVehicle("XYZ-5678"); } catch (Exception ignored) {}
        try { parkingService.unparkVehicle("MOTO-001"); } catch (Exception ignored) {}

        System.out.println("\n-- Final State ----------------------------");
        System.out.println("Active tickets: " + parkingLot.getActiveTicketCount());
        parkingLot.getAvailability().forEach((type, count) ->
                System.out.println("  " + type + " : " + count + " spots available")
        );
        System.out.println("\n===============================================");
        System.out.println("              DEMO COMPLETE                    ");
        System.out.println("===============================================");
    }
}
