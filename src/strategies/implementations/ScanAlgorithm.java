package strategies.implementations;

import models.Elevator;
import strategies.JobSchedulingStrategy;
import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

/**
 * SCAN Algorithm (Elevator Algorithm): 
 * Moves in one direction until all requests in that direction are satisfied,
 * then reverses direction.
 */
public class ScanAlgorithm implements JobSchedulingStrategy {
    
    @Override
    public void scheduleJob(Elevator elevator, int destinationFloor) {
        // Add destination if not already present
        elevator.addDestinationFloor(destinationFloor);
    }
}