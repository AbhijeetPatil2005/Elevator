
package system;

import controllers.ElevatorController;
import enums.ElevatorState;
import models.Elevator;
import models.Request;
import strategies.ElevatorSelectionStrategy;
import strategies.JobSchedulingStrategy;
import java.util.ArrayList;
import java.util.List;

/**
 * Central system that manages all elevators and dispatches requests.
 * Coordinates elevator selection and job scheduling.
 */
public class ElevatorSystem {
    private List<ElevatorController> elevators;
    private ElevatorSelectionStrategy selectionStrategy;
    private JobSchedulingStrategy schedulingStrategy;
    private double defaultWeightCapacity;

    public ElevatorSystem(double defaultWeightCapacity, 
                         ElevatorSelectionStrategy selectionStrategy,
                         JobSchedulingStrategy schedulingStrategy) {
        this.elevators = new ArrayList<>();
        this.selectionStrategy = selectionStrategy;
        this.schedulingStrategy = schedulingStrategy;
        this.defaultWeightCapacity = defaultWeightCapacity;
    }

    /**
     * Adds a new elevator to the system.
     */
    public void addElevator() {
        int elevatorId = elevators.size();
        Elevator elevator = new Elevator(elevatorId, defaultWeightCapacity);
        elevators.add(new ElevatorController(elevator));
        System.out.println("Elevator " + elevatorId + " added to system");
    }

    /**
     * Processes an external request by assigning it to the best elevator.
     */
    public boolean requestElevator(Request request) {
        if (elevators.isEmpty()) {
            System.out.println("No elevators available");
            return false;
        }

        // Get list of all elevator objects
        List<Elevator> elevatorList = new ArrayList<>();
        for (ElevatorController controller : elevators) {
            elevatorList.add(controller.getElevator());
        }

        // Select the best elevator using the strategy
        Elevator selectedElevator = selectionStrategy.selectElevator(request, elevatorList);

        if (selectedElevator == null) {
            System.out.println("No suitable elevator found for request: " + request);
            return false;
        }

        // Schedule the job using the scheduling strategy
        schedulingStrategy.scheduleJob(selectedElevator, request.getSourceFloor());
        if (request.getSourceFloor() != request.getDestinationFloor()) {
            schedulingStrategy.scheduleJob(selectedElevator, request.getDestinationFloor());
        }

        System.out.println("Request " + request + " assigned to Elevator " + selectedElevator.getElevatorId());
        return true;
    }

    /**
     * Sends an elevator to maintenance mode.
     */
    public void sendToMaintenance(int elevatorId) {
        if (isValidElevatorId(elevatorId)) {
            elevators.get(elevatorId).sendToMaintenance();
        }
    }

    /**
     * Restores an elevator from maintenance mode.
     */
    public void restoreFromMaintenance(int elevatorId) {
        if (isValidElevatorId(elevatorId)) {
            elevators.get(elevatorId).restoreFromMaintenance();
        }
    }

    /**
     * Starts the elevator system (begins movement in separate threads).
     */
    public void start() {
        for (ElevatorController controller : elevators) {
            Thread elevatorThread = new Thread(() -> {
                while (true) {
                    Elevator elevator = controller.getElevator();
                    if (elevator.getState() != ElevatorState.MAINTENANCE && elevator.hasDestinations()) {
                        controller.moveNext();
                    } else {
                        try {
                            Thread.sleep(500);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                }
            });
            elevatorThread.setDaemon(true);
            elevatorThread.start();
        }
    }

    /**
     * Gets the status of all elevators.
     */
    public void printSystemStatus() {
        System.out.println("\n=== Elevator System Status ===");
        for (ElevatorController controller : elevators) {
            System.out.println(controller.getElevator());
        }
        System.out.println("==============================\n");
    }

    /**
     * Gets a specific elevator controller by ID.
     */
    public ElevatorController getElevatorController(int elevatorId) {
        return isValidElevatorId(elevatorId) ? elevators.get(elevatorId) : null;
    }

    private boolean isValidElevatorId(int elevatorId) {
        return elevatorId >= 0 && elevatorId < elevators.size();
    }

    public void setSelectionStrategy(ElevatorSelectionStrategy strategy) {
        this.selectionStrategy = strategy;
    }

    public void setSchedulingStrategy(JobSchedulingStrategy strategy) {
        this.schedulingStrategy = strategy;
    }

    public int getElevatorCount() {
        return elevators.size();
    }
}
