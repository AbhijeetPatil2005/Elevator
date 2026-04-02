package enums;

public enum ElevatorState {
    IDLE,           // Elevator is stationary with doors closed
    MOVING_UP,      // Moving upwards
    MOVING_DOWN,    // Moving downwards
    DOORS_OPEN,     // Doors are open at a floor
    MAINTENANCE     // Elevator is under maintenance
}