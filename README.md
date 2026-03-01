# Smart Parking Lot System

A **Low-Level Design (LLD)** implementation of a multi-floor smart parking lot system built in **Java**. This project demonstrates the application of core object-oriented design principles, design patterns, and concurrency handling.

---

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Architecture](#architecture)
- [Design Patterns Used](#design-patterns-used)
- [SOLID Principles](#solid-principles)
- [Class Diagram](#class-diagram)
- [Project Structure](#project-structure)
- [How to Run](#how-to-run)
- [Demo Output](#demo-output)
- [Key Design Decisions](#key-design-decisions)
- [Extending the System](#extending-the-system)

---

## Overview

The system simulates a real-world multi-floor parking lot that supports:

- Multiple vehicle types (Car, Motorcycle, Bus)
- Multiple spot types (Compact, Regular, Large)
- Automated spot allocation across floors
- Fee calculation based on parking duration
- Real-time availability display
- Thread-safe concurrent parking/unparking

---

## Features

| Feature                     | Description                                                  |
| --------------------------- | ------------------------------------------------------------ |
| **Multi-Floor Support**     | Configure any number of floors with custom spot distributions |
| **Vehicle Types**           | Motorcycle, Car, Bus                                         |
| **Spot Types**              | Compact, Regular, Large                                      |
| **Auto Spot Allocation**    | Strategy-based assignment of vehicles to compatible spots     |
| **Fee Calculation**         | Duration-based fee computation per vehicle type               |
| **Live Display Board**      | Observer-notified board showing real-time availability        |
| **Concurrency Safe**        | Thread-safe operations using synchronized access              |
| **Ticket Management**       | Issue tickets on park, close tickets on unpark with fee info  |

---

## Architecture

```
+-----------------------------------------------------+
|                     Main (Driver)                    |
+------------------------+----------------------------+
                         |
            +------------v------------+
            |     ParkingService      |  <-- Facade / Service Layer
            |  (park / unpark logic)  |
            +----+-----------+--------+
                 |           |
    +------------v--+   +---v----------------------+
    |  ParkingLot   |   | FeeCalculationService    |
    |  (Singleton)  |   +--------------------------+
    +--+-----+------+
       |     |
       |     +---> Observer ---> DisplayBoard
       |
       v
    ParkingFloor[]
       |
       v
    ParkingSpot[]
```

---

## Design Patterns Used

### 1. Singleton Pattern
- **Class:** `ParkingLot`
- **Purpose:** Ensures only one instance of the parking lot exists throughout the application lifecycle.
- **Implementation:** `getInstance()` with double-checked locking, `volatile` instance field, and a `resetInstance()` for testing/demo purposes.

### 2. Factory Pattern
- **Classes:** `VehicleFactory`, `ParkingSpotFactory`
- **Purpose:**
  - `VehicleFactory` -- Creates `Vehicle` objects with input validation, without exposing instantiation logic.
  - `ParkingSpotFactory` -- Generates lists of `ParkingSpot` objects for a given floor with specified counts of compact, regular, and large spots. Spot IDs are auto-generated (e.g., `F1-C01`, `F1-R01`, `F1-L01`).

### 3. Observer Pattern
- **Subject:** `ParkingLot` (observable)
- **Observer Interface:** `ParkingObserver`
- **Concrete Observer:** `DisplayBoard`
- **Purpose:** The display board is automatically notified whenever a vehicle is parked or unparked, keeping the availability view up to date without tight coupling.

### 4. Strategy Pattern
- **Spot Allocation:**
  - **Interface:** `SpotAllocationStrategy`
  - **Concrete:** `DefaultSpotAllocationStrategy`
  - **Purpose:** Encapsulates the algorithm for selecting an appropriate parking spot. New strategies (e.g., nearest-to-elevator, floor-preference) can be swapped in without modifying existing code.
- **Fee Calculation:**
  - **Interface:** `FeeCalculationStrategy`
  - **Concrete:** `MotorcycleFeeStrategy`, `CarFeeStrategy`, `BusFeeStrategy`
  - **Purpose:** Each vehicle type has its own hourly rate. Adding a new rate tier requires only a new strategy class.

### 5. Service / Facade Pattern
- **Class:** `ParkingService`
- **Purpose:** Acts as a simplified interface that coordinates `ParkingLot` and `FeeCalculationService`, hiding the complexity of spot allocation, ticket creation, and fee computation from the caller.

---

## SOLID Principles

| Principle                       | Application                                                                                                    |
| ------------------------------- | -------------------------------------------------------------------------------------------------------------- |
| **S -- Single Responsibility**  | Each class has one job: `ParkingSpot` manages spot state, `FeeCalculationService` handles fees, etc.           |
| **O -- Open/Closed**           | New vehicle types or fee strategies can be added without modifying existing classes.                            |
| **L -- Liskov Substitution**   | Any `FeeCalculationStrategy` or `SpotAllocationStrategy` implementation can replace another seamlessly.        |
| **I -- Interface Segregation** | Small, focused interfaces: `FeeCalculationStrategy` (1 method), `SpotAllocationStrategy` (1 method), `ParkingObserver` (1 method). |
| **D -- Dependency Inversion**  | `ParkingLot` depends on the `SpotAllocationStrategy` abstraction, not a concrete implementation. `FeeCalculationService` depends on `FeeCalculationStrategy` interface. |

---

## Class Diagram

```
+----------------+       +------------------+       +----------------+
|  <<enum>>      |       |  <<enum>>        |       |  <<enum>>      |
|  VehicleType   |       |  SpotType        |       |  SpotStatus    |
|----------------|       |------------------|       |----------------|
|  MOTORCYCLE    |       |  COMPACT         |       |  AVAILABLE     |
|  CAR           |       |  REGULAR         |       |  OCCUPIED      |
|  BUS           |       |  LARGE           |       |  OUT_OF_SERVICE|
+----------------+       +------------------+       +----------------+

+--------------------+        +-------------------------+
|     Vehicle        |        |     ParkingSpot          |
|--------------------|        |-------------------------|
| - licensePlate     |        | - spotId                |
| - type             |        | - spotType (SpotType)   |
|--------------------|        | - status (SpotStatus)   |
| + getLicensePlate()|        | - currentVehicle        |
| + getType()        |        |-------------------------|
| + equals()         |        | + assignVehicle(Vehicle)|
| + hashCode()       |        | + freeSpot()            |
+--------------------+        | + isAvailable()         |
                               +-------------------------+

+-------------------------+       +----------------------------+
|    ParkingFloor         |       |       Ticket               |
|-------------------------|       |----------------------------|
| - floorNumber           |       | - ticketId                 |
| - spotsByType           |       | - vehicle                  |
|-------------------------|       | - spot                     |
| + findAvailableSpot()   |       | - entryTime                |
| + getAvailableCount()   |       | - exitTime                 |
+-------------------------+       | - fee                      |
                                  |----------------------------|
                                  | + closeTicket(exit, fee)   |
                                  | + getSpot()                |
                                  | + getFee()                 |
                                  +----------------------------+

+-----------------------------------+
|     ParkingLot <<Singleton>>      |
|-----------------------------------|
| - instance (volatile)             |
| - name                            |
| - floors: List<ParkingFloor>      |
| - allocationStrategy              |
| - observers: List<ParkingObserver>|
| - activeTickets: Map<String,Ticket|
| - lock: ReentrantLock             |
|-----------------------------------|
| + getInstance()                   |
| + resetInstance()                 |
| + checkIn(Vehicle): Ticket        |
| + checkOut(plate, fee): Ticket    |
| + registerObserver(Observer)      |
| + getAvailability()               |
| + getActiveTicketCount()          |
+-----------------------------------+

+---------------------------------------+
| <<interface>> SpotAllocationStrategy  |
|---------------------------------------|
| + allocate(floors, type): Optional    |
+------------------+--------------------+
                   |
   +---------------v---------------------+
   | DefaultSpotAllocationStrategy       |
   |-------------------------------------|
   | MOTORCYCLE -> COMPACT               |
   | CAR        -> REGULAR               |
   | BUS        -> LARGE                 |
   | + allocate(floors, type): Optional  |
   +-------------------------------------+

+---------------------------------------+
| <<interface>> FeeCalculationStrategy  |
|---------------------------------------|
| + calculateFee(Duration): double      |
+---------+-------------+----------+----+
          |             |          |
+---------v---+ +-------v----+ +--v-----------+
| Motorcycle  | | CarFee     | | BusFee       |
| FeeStrategy | | Strategy   | | Strategy     |
|-------------| |------------| |--------------|
| $1.00/hr    | | $2.00/hr   | | $5.00/hr     |
+-------------+ +------------+ +--------------+

+--------------------------+     +-------------------------+
|    ParkingService        |     | FeeCalculationService   |
|--------------------------|     |-------------------------|
| - parkingLot             |     | - strategyMap           |
| - feeService             |     |-------------------------|
|--------------------------|     | + calculateFee(type,dur)|
| + parkVehicle(Vehicle)   |     | + registerStrategy()    |
| + unparkVehicle(plate)   |     +-------------------------+
+--------------------------+

+--------------------------+     +--------------------------+
| <<interface>>            |     |  DisplayBoard            |
| ParkingObserver          |     |  <<Observer>>            |
|--------------------------|     |--------------------------|
| + update(availability)   |     | - boardName              |
+--------------------------+     |--------------------------|
                                 | + update(availability)   |
                                 +--------------------------+

+-----------------------+    +----------------------------+
|   VehicleFactory      |    |   ParkingSpotFactory       |
|-----------------------|    |----------------------------|
| + createVehicle(      |    | + createSpots(floor,       |
|     plate, type)      |    |     compact, regular,      |
+-----------------------+    |     large): List<Spot>      |
                             +----------------------------+
```

---

## Project Structure

```
ParkingLot/
|-- README.md
|-- ParkingLot.iml
|-- src/
    |-- main/
        |-- java/
            |-- com/
                |-- parkinglot/
                    |-- Main.java                              # Driver / Demo
                    |-- model/
                    |   |-- Vehicle.java                       # Vehicle entity (immutable)
                    |   |-- VehicleType.java                   # Enum: MOTORCYCLE, CAR, BUS
                    |   |-- ParkingSpot.java                   # Spot with assign/free logic
                    |   |-- SpotType.java                      # Enum: COMPACT, REGULAR, LARGE
                    |   |-- SpotStatus.java                    # Enum: AVAILABLE, OCCUPIED, OUT_OF_SERVICE
                    |   |-- ParkingFloor.java                  # Floor containing spots by type
                    |   |-- ParkingLot.java                    # Singleton aggregate (thread-safe)
                    |   |-- Ticket.java                        # Parking ticket with entry/exit/fee
                    |-- factory/
                    |   |-- VehicleFactory.java                # Factory for vehicles (with validation)
                    |   |-- ParkingSpotFactory.java            # Factory for bulk spot creation
                    |-- strategy/
                    |   |-- FeeCalculationStrategy.java        # Strategy interface for fees
                    |   |-- MotorcycleFeeStrategy.java         # $1.00/hr
                    |   |-- CarFeeStrategy.java                # $2.00/hr
                    |   |-- BusFeeStrategy.java                # $5.00/hr
                    |   |-- SpotAllocationStrategy.java        # Strategy interface for allocation
                    |   |-- DefaultSpotAllocationStrategy.java # Maps vehicle type -> spot type
                    |-- service/
                    |   |-- ParkingService.java                # Facade: park/unpark orchestration
                    |   |-- FeeCalculationService.java         # Resolves strategy & computes fee
                    |-- display/
                    |   |-- ParkingObserver.java               # Observer interface
                    |   |-- DisplayBoard.java                  # Concrete observer (console display)
                    |-- exception/
                        |-- ParkingLotFullException.java       # No spot available
                        |-- VehicleNotFoundException.java      # No active ticket for plate
                        |-- InvalidVehicleException.java       # Bad input to factory
```

---

## How to Run

### Prerequisites
- **Java 8+**

### Compile and Run (Command Line)

```bash
# From the project root directory
javac -d out -sourcepath src/main/java src/main/java/com/parkinglot/Main.java

java -cp out com.parkinglot.Main
```

### Using IntelliJ IDEA
1. Open the project in IntelliJ IDEA.
2. Navigate to `src/main/java/com/parkinglot/Main.java`.
3. Right-click -> **Run 'Main.main()'**.

---

## Demo Output

Running `Main.java` produces output similar to:

```
===============================================
       SMART PARKING LOT SYSTEM DEMO
===============================================

-- Sequential Parking ---------------------

+-------------------------------------+
|  [i] Main Entrance Display          |
+-------------------------------------+
|  COMPACT      : 12   spots available |
|  REGULAR      : 24   spots available |
|  LARGE        : 7    spots available |
+-------------------------------------+

Parked: ABC-1234 -> Spot F1-R01
Parked: XYZ-5678 -> Spot F1-R02
Parked: MOTO-001 -> Spot F1-C01
Parked: BUS-100  -> Spot F1-L01

-- Simulating 2-second wait (represents parking duration) --

+======================================+
|          PARKING TICKET              |
+======================================+
| Ticket ID : A1B2C3D4                 |
| Vehicle   : ABC-1234                 |
| Type      : CAR                      |
| Spot      : F1-R01                   |
| Entry     : 2026-03-01 10:00:00      |
| Exit      : 2026-03-01 10:00:02      |
| Fee       : $2.00                    |
+======================================+

-- Concurrent Parking (10 cars via thread pool) ----------

[Thread pool-1-thread-1] Parked CONC-001 -> F1-R03
[Thread pool-1-thread-2] Parked CONC-002 -> F1-R04
...

-- Final Availability ---------------------
  COMPACT : 12 spots available
  REGULAR : 15 spots available
  LARGE   :  6 spots available

Active tickets: 12

-- Unparking all concurrent vehicles ------

Unparked: CONC-001 | Fee: $2.00
Unparked: CONC-002 | Fee: $2.00
...

-- Final State ----------------------------
Active tickets: 0
  COMPACT : 13 spots available
  REGULAR : 25 spots available
  LARGE   :  7 spots available

===============================================
              DEMO COMPLETE
===============================================
```

*(Exact values vary based on timing and thread scheduling.)*

---

## Concurrency Handling

The system uses a **`ReentrantLock`** (fair lock) inside `ParkingLot` to ensure thread safety:

- `checkIn()` and `checkOut()` acquire the lock before modifying shared state (spot assignments, active tickets map).
- The lock is always released in a `finally` block to prevent deadlocks.
- Observer notifications happen inside the lock to guarantee consistent availability snapshots.
- The `Main` demo uses an `ExecutorService` with 5 threads to park 10 cars concurrently, proving no two vehicles receive the same spot.

---

## Fee Calculation

| Vehicle Type | Rate Per Hour | Example (2 hours) |
| ------------ | ------------- | ------------------ |
| Motorcycle   | $1.00         | $2.00              |
| Car          | $2.00         | $4.00              |
| Bus          | $5.00         | $10.00             |

- Fees are rounded **up** to the next full hour (e.g., 61 minutes = 2 hours).
- The strategy pattern makes it trivial to add new pricing tiers or surge pricing.

---

## Key Design Decisions

| Decision                         | Rationale                                                                 |
| -------------------------------- | ------------------------------------------------------------------------- |
| Singleton for `ParkingLot`       | Only one physical parking lot exists; prevents duplicate state.           |
| Strategy for spot allocation     | Allows swapping algorithms (e.g., nearest, balanced) without code change. |
| Strategy for fee calculation     | Each vehicle type has independent pricing; easy to add surge/discount.    |
| Observer for display             | Decouples UI/display from core logic; supports multiple displays.         |
| Factory for vehicles and spots   | Centralizes creation logic with validation; easy to extend for new types. |
| Service layer (`ParkingService`) | Separates orchestration from domain models; cleaner API for clients.      |
| `ReentrantLock` over `synchronized` | Fair lock prevents thread starvation; more flexible than intrinsic locks.|
| Custom exceptions                | Clear, descriptive error handling for parking-lot-specific failures.      |

---

## Extending the System

| Extension                  | How To                                                                       |
| -------------------------- | ---------------------------------------------------------------------------- |
| **New Vehicle Type**       | Add to `VehicleType` enum, create a fee strategy, update allocation mapping. |
| **New Spot Type**          | Add to `SpotType` enum, update `ParkingSpotFactory`.                         |
| **New Allocation Strategy**| Implement `SpotAllocationStrategy` and inject into `ParkingLot`.             |
| **New Fee Strategy**       | Implement `FeeCalculationStrategy`, register in `FeeCalculationService`.     |
| **New Observer/Display**   | Implement `ParkingObserver`, register with `ParkingLot`.                     |
| **Payment Integration**    | Add a `PaymentService` alongside `FeeCalculationService`.                    |
| **Persistence/Database**   | Add a `repository` package with DAO interfaces for spots and tickets.        |
| **REST API**               | Add a `controller` package with endpoints wrapping `ParkingService`.         |

---

## License

This project is for educational and demonstration purposes.

