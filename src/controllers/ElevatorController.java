package controllers;

import enums.Direction;
import enums.ElevatorState;
import models.Elevator;

/**
 * Manages the movement and operation of a single elevator.
 */
public class ElevatorController {
    private Elevator elevator;
    private static final int MOVE_DELAY_MS = 500; // Simulates elevator movement time per floor

    public ElevatorController(Elevator elevator) {
        this.elevator = elevator;
    }

    /**
     * Starts the elevator movement towards next destination.
     */
    public void moveNext() {
        if (!elevator.hasDestinations()) {
            elevator.setState(ElevatorState.IDLE);
            elevator.setDirection(Direction.IDLE);
            return;
        }

        Integer nextFloor = elevator.getNextDestination();
        if (nextFloor == null) {
            return;
        }

        if (nextFloor > elevator.getCurrentFloor()) {
            elevator.setDirection(Direction.UP);
            elevator.setState(ElevatorState.MOVING_UP);
            move(nextFloor, Direction.UP);
        } else if (nextFloor < elevator.getCurrentFloor()) {
            elevator.setDirection(Direction.DOWN);
            elevator.setState(ElevatorState.MOVING_DOWN);
            move(nextFloor, Direction.DOWN);
        } else {
            // Already at the destination
            openDoors();
        }
    }

    /**
     * Simulates elevator movement to a destination floor.
     */
    private void move(int destinationFloor, Direction direction) {
        int currentFloor = elevator.getCurrentFloor();

        while (currentFloor != destinationFloor) {
            try {
                Thread.sleep(MOVE_DELAY_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }

            if (direction == Direction.UP) {
                currentFloor++;
            } else {
                currentFloor--;
            }

            elevator.setCurrentFloor(currentFloor);
            System.out.println("Elevator " + elevator.getElevatorId() + " at floor: " + currentFloor);
        }

        openDoors();
    }

    /**
     * Opens doors at current floor and removes it from destinations.
     */
    private void openDoors() {
        elevator.setState(ElevatorState.DOORS_OPEN);
        elevator.removeDestination();

        System.out.println("Elevator " + elevator.getElevatorId() + " doors opened at floor: " + 
                          elevator.getCurrentFloor());

        try {
            Thread.sleep(1000); // Simulate door open time
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        elevator.setState(ElevatorState.IDLE);
        System.out.println("Elevator " + elevator.getElevatorId() + " doors closed");
    }

    /**
     * Sends elevator to maintenance mode.
     */
    public void sendToMaintenance() {
        elevator.setState(ElevatorState.MAINTENANCE);
        System.out.println("Elevator " + elevator.getElevatorId() + " sent to maintenance");
    }

    /**
     * Restores elevator from maintenance mode.
     */
    public void restoreFromMaintenance() {
        elevator.setState(ElevatorState.IDLE);
        System.out.println("Elevator " + elevator.getElevatorId() + " restored from maintenance");
    }

    public Elevator getElevator() {
        return elevator;
    }
}