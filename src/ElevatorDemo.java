
import models.Request;
import strategies.implementations.DistanceBasedElevatorSelector;
import strategies.implementations.ScanAlgorithm;
import system.ElevatorSystem;

/**
 * Demo class showing the elevator system in action.
 */
public class ElevatorDemo {
    public static void main(String[] args) throws InterruptedException {
        // Initialize system with 750kg capacity, distance-based selection, and SCAN scheduling
        ElevatorSystem system = new ElevatorSystem(
            750,
            new DistanceBasedElevatorSelector(),
            new ScanAlgorithm()
        );

        // Add elevators to the system
        system.addElevator();
        system.addElevator();
        system.addElevator();

        // Start the elevator system
        system.start();

        // Print initial status
        system.printSystemStatus();

        // Simulate external requests (users calling elevator from various floors)
        Request[] requests = {
            new Request(0, 5),      // Ground floor to 5th
            new Request(3, 8),      // 3rd floor to 8th
            new Request(7, 2),      // 7th floor to 2nd
            new Request(1, 10),     // 1st floor to 10th
            new Request(6, 4),      // 6th floor to 4th
        };

        // Submit requests
        for (Request request : requests) {
            system.requestElevator(request);
            Thread.sleep(200);
        }

        // Print status after requests
        system.printSystemStatus();

        // Demonstrate maintenance
        Thread.sleep(2000);
        system.sendToMaintenance(0);
        system.printSystemStatus();

        Thread.sleep(1000);
        system.restoreFromMaintenance(0);
        system.printSystemStatus();

        // Wait for elevators to complete their jobs
        Thread.sleep(30000);
        system.printSystemStatus();
    }
}
