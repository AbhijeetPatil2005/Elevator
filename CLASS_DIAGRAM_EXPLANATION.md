# Elevator System - Class Diagram & Interview Explanation

## Visual Class Diagram Overview

The class diagram is organized into **5 layers**:

```
┌─────────────────────────────────────────────────────────────┐
│          LAYER 1: SYSTEM ORCHESTRATION                      │
│              (ElevatorSystem)                               │
└────────────────────────┬────────────────────────────────────┘
                         │
        ┌────────────────┼────────────────┐
        │                │                │
┌───────▼────────┐ ┌────▼──────────┐  ┌──▼──────────────┐
│ LAYER 2: STRATEGIES           │                     │
│ (Pluggable Algorithms)        │                     │
│ • ElevatorSelection           │                     │
│ • JobScheduling               │                     │
└────┬───────────────────────────┘                     │
     │                                                 │
     │  ┌──────────────────────────────┐               │  
┌────▼──▼───────┐      ┌────────────┐  │               │
│ LAYER 3: IMPLEMENTATION   │    │          │               │
│ • Distance-Based Selector │    │          │               │
│ • SCAN Algorithm          │    │          │               │
└────────────────────────────┘    │          │               │
                                  │          │               │
                           ┌──────▼──────────▼──────┐        │
                           │ LAYER 4: CONTROLLER   │        │
                           │ • ElevatorController  │        │
                           └──────────┬─────────────┘        │
                                      │                      │
                              ┌───────▼────────┐             │
                              │ LAYER 5: MODEL │             │
                              │ • Elevator     │◄────────────┘
                              │ • Request      │
                              └────────────────┘
```

---

## Key Components Explained for Interview

### **1. Enums (Types/Constants)**
```java
Direction: UP, DOWN, IDLE          // Movement direction
ElevatorState: IDLE, MOVING_UP, MOVING_DOWN, DOORS_OPEN, MAINTENANCE
```
**Why?** Prevents invalid states. Instead of using strings, enums make types safe.

---

### **2. Models (Core Data Objects)**

#### **Request Class**
- **Purpose**: Represents a user's elevator request
- **Data**: Source floor, destination floor, timestamp
- **Interview Point**: "When a user presses the call button at floor 2, wanting floor 5, this creates a Request(2, 5)"

#### **Elevator Class**
- **Purpose**: Represents a physical elevator
- **Key Responsibility**: Manages state, destinations, and weight
- **Thread-Safe Methods**: Uses synchronized to handle multiple threads accessing it simultaneously
- **Interview Point**: "This class is the heart of the system. It tracks where the elevator is, what state it's in, where it needs to go, and how much weight it's carrying"

**Key Methods Explained**:
```
canAddPassenger(weight)     → Check weight limit (requirement 1)
addDestinationFloor(floor)  → Add to internal queue (requirement 5)
hasDestinations()           → Check if work remains
setState/setDirection()     → Track elevator state (requirement 7)
```

---

### **3. Strategy Interfaces (Design Pattern: Strategy Pattern)**

#### **ElevatorSelectionStrategy**
- **Purpose**: Determines WHICH elevator to send for a request
- **Interview Point**: "This interface allows us to swap selection algorithms without breaking code (requirement 6). Today I'm using distance-based, but you could plug in AI-based selection"
- **Abstract Method**: `selectElevator(Request, List<Elevator>) → Elevator`

#### **JobSchedulingStrategy**
- **Purpose**: Determines the ORDER of floors an elevator visits
- **Interview Point**: "This solves requirement 5 - deciding the stop order. Currently using SCAN algorithm, but FIFO or LOOK algorithms could replace it"
- **Abstract Method**: `scheduleJob(Elevator, int destinationFloor) → void`

---

### **4. Strategy Implementations**

#### **DistanceBasedElevatorSelector**
```
Algorithm:
1. Loop through all elevators
2. Skip elevators in MAINTENANCE or overweight
3. Calculate distance from current floor to request source
4. Return elevator with minimum distance
```
**Interview Point**: "This ensures users get the closest elevator, minimizing wait time"

#### **ScanAlgorithm**
```
Algorithm: Classic elevator algorithm
- Moves in one direction (UP/DOWN) until all requests satisfied
- Reverses direction and repeats
- Similar to how real elevator doors scanner floors
```
**Interview Point**: "Efficient for many requests. Better than FIFO by reducing backtracking"

---

### **5. ElevatorController (Orchestration)**

**Purpose**: Manages movement and operations of ONE elevator
- **Responsibilities**:
  1. `moveNext()` - Start movement to next destination
  2. `move()` - Simulate floor-by-floor movement with delays
  3. `openDoors()` - Handle door operations and remove destination
  4. `sendToMaintenance()` - Block elevator from new jobs
  5. `restoreFromMaintenance()` - Resume service

**Interview Point**: "Each ElevatorController runs in its own thread, allowing parallel operation of multiple elevators"

---

### **6. ElevatorSystem (Main Coordinator)**

**Purpose**: Central system managing all elevators and requests

**Key Responsibilities**:
1. **Elevator Management**: `addElevator()` - dynamically add elevators
2. **Request Processing**: `requestElevator(Request)` - main entry point
3. **Strategy Coordination**: Uses both strategies to dispatch requests
4. **System Controls**: `sendToMaintenance()`, `start()`, `printSystemStatus()`

**The Flow** (Process a Request):
```
requestElevator(Request)
    ↓
1. Get all available elevators
2. Call selectionStrategy.selectElevator(request, elevators)
    ↓ (Returns: best elevator)
3. Call schedulingStrategy.scheduleJob(elevator, sourceFloor)
4. Call schedulingStrategy.scheduleJob(elevator, destFloor)
5. Elevator now has destinations and will move
```

---

## Relationships Explained

| Relationship | Meaning | Example |
|---|---|---|
| `Elevator --> Direction` | Elevator uses Direction enum | `elevator.setDirection(Direction.UP)` |
| `Elevator --> ElevatorState` | Elevator uses ElevatorState enum | `elevator.setState(ElevatorState.MOVING_UP)` |
| `ElevatorController --> Elevator` | Controller manages an Elevator | `controller.moveNext()` moves the elevator |
| `ElevatorSystem --> ElevatorController` | System contains multiple controllers | System has list of all elevator controllers |
| `ElevatorSystem --> Strategy` | System uses strategies to make decisions | `selectionStrategy.selectElevator()` call |
| `Implementation ..|> Interface` | Concrete class implements interface | DistanceBasedSelector implements ElevatorSelectionStrategy |

---

## Design Patterns Used (Interview Question!)

### **1. Strategy Pattern** ⭐ Most Important
```
Problem: Different elevator selection/scheduling algorithms exist
Solution: Create interface, allow multiple implementations
Benefit: Change algorithm at runtime without modifying core code

Real Example: 
    system.setSelectionStrategy(new DistanceBasedElevatorSelector());
    // Later...
    system.setSelectionStrategy(new NewAIBasedSelector());
```

### **2. Controller Pattern**
```
Problem: Elevator state + movement logic mixed together
Solution: ElevatorController handles movement separately
Benefit: Clean separation of concerns
```

### **3. Multithreading Pattern**
```
Problem: Multiple elevators move simultaneously
Solution: Each ElevatorController runs in its own thread
Benefit: Parallel operations, realistic simulation
```

---

## How Requirements Are Met

| Req # | Requirement | How Implemented |
|---|---|---|
| 1 | Weight limit 750kg (variable) | `Elevator.weightCapacity` + `canAddPassenger()` |
| 2 | Up/down buttons | `requestElevator(Request)` receives source floor |
| 3 | One elevator per request | `selectElevator()` returns single Elevator |
| 4 | Inner panel destination selection | `Request.destinationFloor` set by user |
| 5 | System decides stop order | `JobSchedulingStrategy` decides order |
| 6 | Update algorithms without code changes | **Strategy Pattern** - interfaces allow swapping |
| 7 | Maintenance mode | `ElevatorState.MAINTENANCE` + skip in selector |

---

## Interview Follow-Up Questions You Might Get

### Q1: "How do you handle concurrent access to Elevator object?"
**Answer**: Synchronized methods in Elevator class ensure only one thread modifies state at a time. For high throughput, we could upgrade to ReentrantLock for finer-grained control.

### Q2: "What if multiple elevators are equidistant?"
**Answer**: Current algorithm returns the first one found. Could improve by adding tie-breaker (e.g., lowest current load, idle status priority).

### Q3: "How would you add a new selection algorithm?"
**Answer**: 
```java
public class PredictiveElevatorSelector implements ElevatorSelectionStrategy {
    @Override
    public Elevator selectElevator(Request request, List<Elevator> elevators) {
        // ML-based prediction logic
        return bestElevator;
    }
}
// Use: system.setSelectionStrategy(new PredictiveElevatorSelector());
```

### Q4: "What about edge cases like overweight or all elevators busy?"
**Answer**: 
- Overweight: `canAddPassenger()` returns false, selector skips that elevator
- All busy: `selectElevator()` returns null, request fails
- Could add request queue/callback notification

### Q5: "How would you test this?"
**Answer**: 
```java
// Unit test
@Test
public void testWeightLimit() {
    Elevator e = new Elevator(0, 100);
    assertFalse(e.canAddPassenger(101));
}

// Integration test  
ElevatorSystem system = new ElevatorSystem(...);
system.addElevator();
boolean success = system.requestElevator(new Request(0, 5));
assertTrue(success);
```

---

## Architecture Strengths (Talk About These!)

✅ **Modular**: Each class has single responsibility
✅ **Extensible**: New strategies without code changes
✅ **Testable**: Dependencies injected via constructor
✅ **Thread-Safe**: Synchronized operations + multithreading
✅ **Scalable**: Can add many elevators dynamically
✅ **Maintainable**: Clear interfaces and design patterns

---

## Summary for Interviewer Pitch

*"My elevator system demonstrates several key engineering principles:*

1. *I used **Strategy Pattern** for algorithms - this solves requirement 6 where you need to update scheduling without modifying code. Just implement the interface.*

2. *I separated concerns: **Elevator** is pure data, **ElevatorController** handles movement, **ElevatorSystem** orchestrates everything.*

3. *I ensured **thread-safety** with synchronized methods and ran each elevator in its own thread for realistic parallel operation.*

4. *Every requirement is directly mapped to code - weight capacity is a configurable field, maintenance blocks new jobs, etc.*

5. *The system is designed for **extension** - adding machine learning selection, different scheduling algorithms, floor queues, all possible without touching core code."*