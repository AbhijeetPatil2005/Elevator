package models;

import enums.Direction;
import enums.ElevatorState;
import java.util.PriorityQueue;
import java.util.Queue;

public class Elevator {
    private int elevatorId;
    private int currentFloor;
    private ElevatorState state;
    private Direction direction;
    private double currentWeight;
    private double weightCapacity;
    private Queue<Integer> destinationFloors;

    public Elevator(int elevatorId, double weightCapacity) {
        this.elevatorId = elevatorId;
        this.currentFloor = 0;
        this.state = ElevatorState.IDLE;
        this.direction = Direction.IDLE;
        this.currentWeight = 0;
        this.weightCapacity = weightCapacity;
        this.destinationFloors = new PriorityQueue<>();
    }

    public synchronized void addDestinationFloor(int floor) {
        if (!destinationFloors.contains(floor)) {
            destinationFloors.add(floor);
        }
    }

    public synchronized Integer getNextDestination() {
        return destinationFloors.peek();
    }

    public synchronized Integer removeDestination() {
        return destinationFloors.poll();
    }

    public synchronized boolean canAddPassenger(double weight) {
        return (currentWeight + weight) <= weightCapacity;
    }

    public synchronized void addWeight(double weight) {
        currentWeight += weight;
    }

    public synchronized void removeWeight(double weight) {
        currentWeight = Math.max(0, currentWeight - weight);
    }

    public synchronized boolean hasDestinations() {
        return !destinationFloors.isEmpty();
    }

    // Getters and Setters
    public int getElevatorId() {
        return elevatorId;
    }

    public int getCurrentFloor() {
        return currentFloor;
    }

    public void setCurrentFloor(int currentFloor) {
        this.currentFloor = currentFloor;
    }

    public ElevatorState getState() {
        return state;
    }

    public void setState(ElevatorState state) {
        this.state = state;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    public double getCurrentWeight() {
        return currentWeight;
    }

    public double getWeightCapacity() {
        return weightCapacity;
    }

    public void setWeightCapacity(double weightCapacity) {
        this.weightCapacity = weightCapacity;
    }

    @Override
    public String toString() {
        return "Elevator{" +
                "id=" + elevatorId +
                ", floor=" + currentFloor +
                ", state=" + state +
                ", direction=" + direction +
                ", weight=" + currentWeight + "/" + weightCapacity +
                ", destinations=" + destinationFloors +
                '}';
    }
}