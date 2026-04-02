# Elevator System - Low-Level Design (LLD)

## Overview
This is a comprehensive design of an elevator system that manages multiple elevators in a building with intelligent scheduling and dispatch mechanisms.

## Architecture

### Core Components

#### 1. **Enums**

**Direction.java**
- UP: Elevator moving upward
- DOWN: Elevator moving downward
- IDLE: Elevator stationary

**ElevatorState.java**
- IDLE: Stationary with doors closed
- MOVING_UP: Moving upward
- MOVING_DOWN: Moving downward
- DOORS_OPEN: Doors open at a floor
- MAINTENANCE: Under maintenance (no jobs assigned)

#### 2. **Models**

**Elevator.java**
- Represents a single elevator in the building
- Key attributes:
  - `elevatorId`: Unique identifier
  - `currentFloor`: Current position
  - `state`: Current state
  - `direction`: Direction of movement
  - `currentWeight`: Current passenger weight
  - `weightCapacity`: Maximum weight (default: 750kg)
  - `destinationFloors`: Queue of floors to visit
- Key methods:
  - `addDestinationFloor()`: Add floor to visit
  - `canAddPassenger()`: Check weight capacity
  - Thread-safe operations for concurrent access

**Request.java**
- Represents a user request
- Attributes:
  - `sourceFloor`: Floor where request originated
  - `destinationFloor`: Target floor
  - `timestamp`: When request was made

#### 3. **Strategies (Pluggable Algorithms)**

**ElevatorSelectionStrategy.java** (Interface)
- Determines which elevator should service a request
- Allows different selection algorithms without code changes
- Method: `selectElevator(Request, List<Elevator>)`

**JobSchedulingStrategy.java** (Interface)
- Determines the order of floor visits
- Allows different scheduling algorithms
- Method: `scheduleJob(Elevator, int destinationFloor)`

#### 4. **Implementations**

**DistanceBasedElevatorSelector.java**
- Selects the closest idle or moving elevator
- Skips elevators under maintenance
- Considers weight capacity
- Algorithm: Minimizes distance from source floor

**ScanAlgorithm.java**
- Classic elevator algorithm
- Moves in one direction until all requests are satisfied
- Then reverses direction
- Efficient for high-traffic scenarios

#### 5. **Controllers**

**ElevatorController.java**
- Manages movement of a single elevator
- Methods:
  - `moveNext()`: Move to next destination
  - `move()`: Simulate movement (thread-based)
  - `openDoors()`: Handle door operations
  - `sendToMaintenance()`: Stop serving requests
  - `restoreFromMaintenance()`: Resume service

#### 6. **System**

**ElevatorSystem.java**
- Central management system
- Coordinates all elevators
- Responsibilities:
  - Add elevators dynamically
  - Process external requests
  - Dispatch requests to appropriate elevator
  - Manage maintenance mode
  - Monitor system status

## Design Patterns Used

### 1. **Strategy Pattern**
- **Purpose**: Allow different algorithms for elevator selection and scheduling
- **Implementation**: `ElevatorSelectionStrategy` and `JobSchedulingStrategy` interfaces
- **Benefit**: Algorithms can be changed at runtime without modifying core code

### 2. **Controller Pattern**
- **Purpose**: Encapsulate elevator movement logic
- **Implementation**: `ElevatorController` manages individual elevator operations
- **Benefit**: Separates business logic from model

### 3. **Observer Pattern** (Thread-based)
- **Purpose**: Multiple elevators operate concurrently
- **Implementation**: Each elevator runs in its own thread
- **Benefit**: Real-time simulation of elevator movement

### 4. **Singleton Pattern** (Optional)
- **Purpose**: Could be applied to `ElevatorSystem` for global access
- **Note**: Not implemented directly but can be added

## How Requirements Are Met

### ✅ Requirement 1: Weight Limit (750kg, variable)
- **Implementation**: 
  - Elevator class has `weightCapacity` attribute
  - `canAddPassenger(weight)` method validates
  - Default: 750kg, easily changeable via constructor
```
Elevator elevator = new Elevator(0, 1000); // Custom capacity
```

### ✅ Requirement 2: Up/Down Buttons to Call Elevator
- **Implementation**: 
  - `requestElevator(Request)` in ElevatorSystem
  - Request captures source floor (where button was pressed)
  - ElevatorSelectionStrategy handles which elevator responds

### ✅ Requirement 3: Exactly One Elevator Per Request
- **Implementation**: 
  - `selectElevator()` returns single Elevator or null
  - ElevatorSystem ensures one selection per request
  - No conflict handling between elevators

### ✅ Requirement 4: Inner Panel to Select Destination
- **Implementation**: 
  - Request has `destinationFloor` attribute
  - Set by user pressing button inside elevator
  - Passed to scheduling algorithm

### ✅ Requirement 5: System Decides Stop Order
- **Implementation**: 
  - `JobSchedulingStrategy.scheduleJob()` decides order
  - Different strategies can be plugged in
  - ScanAlgorithm example: efficient ordering
```
system.setSchedulingStrategy(new ScanAlgorithm());
```

### ✅ Requirement 6: Update Algorithm Without Modifying Code
- **Implementation**: 
  - Strategy Pattern allows runtime algorithm changes
  - Create new strategy class implementing interface
  - Set via `setSelectionStrategy()` or `setSchedulingStrategy()`
  - Example:
```
system.setSelectionStrategy(new CustomSelector());
system.setSchedulingStrategy(new CustomScheduler());
```

### ✅ Requirement 7: Maintenance Mode
- **Implementation**: 
  - ElevatorState.MAINTENANCE status
  - `sendToMaintenance(elevatorId)` stops job assignments
  - Selection strategy skips maintenance elevators
  - `restoreFromMaintenance()` restores service

## Class Diagram
```
┌─────────────────────┐
│   ElevatorSystem    │
│  - elevators        │
│  - strategies       │
└────────────┬────────┘
             │
    ┌────────┴──────────┐
    │                   │
┌───▼──────┐      ┌────▼──────────┐
│Elevator  │      │ElevatorController
│- id      │      │- moveNext()
│- floor   │      │- maintenance()
│- state   │      └────────────────┘
│- weight  │
└──────────┘

┌──────────────────────────────┐
│    ElevatorSelectionStrategy │
│    - selectElevator()        │
└──────────┬───────────────────┘
           │
    ┌──────▼─────────────────────┐
    │DistanceBasedSelector       │
    │ (Implementation)           │
    └────────────────────────────┘

┌──────────────────────────────┐
│    JobSchedulingStrategy     │
│    - scheduleJob()           │
└──────────┬───────────────────┘
           │
    ┌──────▼──────────────────┐
    │ ScanAlgorithm           │
    │ (Implementation)        │
    └─────────────────────────┘
```

## Usage Example

```java
// Create system with strategies
ElevatorSystem system = new ElevatorSystem(
    750,                                    // Weight capacity
    new DistanceBasedElevatorSelector(),   // Selection strategy
    new ScanAlgorithm()                    // Scheduling strategy
);

// Add elevators
system.addElevator();
system.addElevator();

// Start system
system.start();

// Process requests
Request req = new Request(2, 5);  // User at floor 2 wants to go to floor 5
system.requestElevator(req);

// Change strategy at runtime
system.setSelectionStrategy(new CustomSelector());

// Maintenance
system.sendToMaintenance(0);
system.restoreFromMaintenance(0);
```

## Extensibility

### Adding New Selection Strategy
```java
public class CustomElevatorSelector implements ElevatorSelectionStrategy {
    @Override
    public Elevator selectElevator(Request request, List<Elevator> elevators) {
        // Custom logic
        return selectedElevator;
    }
}
```

### Adding New Scheduling Strategy
```java
public class CustomScheduler implements JobSchedulingStrategy {
    @Override
    public void scheduleJob(Elevator elevator, int destinationFloor) {
        // Custom scheduling logic
        elevator.addDestinationFloor(destinationFloor);
    }
}
```

## Thread Safety
- Elevator class uses synchronized methods for concurrent access
- Each elevator runs in its own thread for parallel operation
- ElevatorController handles movement in dedicated threads

## Future Enhancements
1. **Floor Request Queues**: Maintain request queues at each floor
2. **Direction Prediction**: Predict whether passenger wants up/down
3. **Load Balancing**: Distribute requests across elevators for optimal performance
4. **Emergency Features**: Emergency stop/alarm functionality
5. **Analytics**: Track performance metrics (wait time, trips, etc.)
6. **Real-Time UI**: Visual representation of elevator positions and states
7. **Energy Efficiency**: Optimize power consumption based on demand

## Complexity Analysis

- **Request Processing**: O(n) where n = number of elevators
- **Elevator Selection**: O(n) for distance-based algorithm
- **Job Scheduling**: O(1) using queue for SCAN
- **Space**: O(n + m) where n = elevators, m = queued jobs