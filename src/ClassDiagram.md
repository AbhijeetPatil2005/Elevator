classDiagram
    %% Enums
    class Direction {
        <<enumeration>>
        UP
        DOWN
        IDLE
    }

    class ElevatorState {
        <<enumeration>>
        IDLE
        MOVING_UP
        MOVING_DOWN
        DOORS_OPEN
        MAINTENANCE
    }

    %% Models
    class Elevator {
        -int elevatorId
        -int currentFloor
        -ElevatorState state
        -Direction direction
        -double currentWeight
        -double weightCapacity
        -Queue~Integer~ destinationFloors
        +addDestinationFloor(floor: int) void
        +getNextDestination() Integer
        +removeDestination() Integer
        +canAddPassenger(weight: double) boolean
        +addWeight(weight: double) void
        +removeWeight(weight: double) void
        +hasDestinations() boolean
        +getElevatorId() int
        +getCurrentFloor() int
        +setCurrentFloor(floor: int) void
        +getState() ElevatorState
        +setState(state: ElevatorState) void
        +getDirection() Direction
        +setDirection(direction: Direction) void
        +getCurrentWeight() double
        +getWeightCapacity() double
    }

    class Request {
        -int sourceFloor
        -int destinationFloor
        -long timestamp
        +Request(sourceFloor: int, destinationFloor: int)
        +getSourceFloor() int
        +getDestinationFloor() int
        +getTimestamp() long
    }

    %% Strategy Interfaces
    class ElevatorSelectionStrategy {
        <<interface>>
        +selectElevator(request: Request, elevators: List~Elevator~) Elevator
    }

    class JobSchedulingStrategy {
        <<interface>>
        +scheduleJob(elevator: Elevator, destinationFloor: int) void
    }

    %% Strategy Implementations
    class DistanceBasedElevatorSelector {
        +selectElevator(request: Request, elevators: List~Elevator~) Elevator
    }

    class ScanAlgorithm {
        +scheduleJob(elevator: Elevator, destinationFloor: int) void
    }

    %% Controller
    class ElevatorController {
        -Elevator elevator
        -static int MOVE_DELAY_MS = 500
        +ElevatorController(elevator: Elevator)
        +moveNext() void
        -move(destinationFloor: int, direction: Direction) void
        -openDoors() void
        +sendToMaintenance() void
        +restoreFromMaintenance() void
        +getElevator() Elevator
    }

    %% System
    class ElevatorSystem {
        -List~ElevatorController~ elevators
        -ElevatorSelectionStrategy selectionStrategy
        -JobSchedulingStrategy schedulingStrategy
        -double defaultWeightCapacity
        +ElevatorSystem(capacity: double, selection: ElevatorSelectionStrategy, scheduling: JobSchedulingStrategy)
        +addElevator() void
        +requestElevator(request: Request) boolean
        +sendToMaintenance(elevatorId: int) void
        +restoreFromMaintenance(elevatorId: int) void
        +start() void
        +printSystemStatus() void
        +getElevatorController(elevatorId: int) ElevatorController
        +setSelectionStrategy(strategy: ElevatorSelectionStrategy) void
        +setSchedulingStrategy(strategy: JobSchedulingStrategy) void
        +getElevatorCount() int
    }

    %% Relationships
    Elevator --> Direction : uses
    Elevator --> ElevatorState : uses
    ElevatorController --> Elevator : manages
    ElevatorSystem --> ElevatorController : contains
    ElevatorSystem --> ElevatorSelectionStrategy : uses
    ElevatorSystem --> JobSchedulingStrategy : uses
    ElevatorSelectionStrategy --> Request : processes
    ElevatorSelectionStrategy --> Elevator : selects
    DistanceBasedElevatorSelector ..|> ElevatorSelectionStrategy : implements
    ScanAlgorithm ..|> JobSchedulingStrategy : implements
    ElevatorSystem --> Request : receives