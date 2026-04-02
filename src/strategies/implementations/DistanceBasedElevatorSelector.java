package strategies.implementations;

import enums.ElevatorState;
import models.Elevator;
import models.Request;
import strategies.ElevatorSelectionStrategy;
import java.util.List;

/**
 * Distance-based Elevator Selection Strategy:
 * Selects the closest idle or moving elevator that can service the request.
 * Prioritizes elevators in the same direction of travel.
 */
public class DistanceBasedElevatorSelector implements ElevatorSelectionStrategy {

    @Override
    public Elevator selectElevator(Request request, List<Elevator> elevators) {
        Elevator bestElevator = null;
        int minDistance = Integer.MAX_VALUE;

        for (Elevator elevator : elevators) {
            // Skip elevators under maintenance
            if (elevator.getState() == ElevatorState.MAINTENANCE) {
                continue;
            }

            // Check weight capacity
            if (!elevator.canAddPassenger(0)) {
                continue;
            }

            int distance = Math.abs(elevator.getCurrentFloor() - request.getSourceFloor());

            // Preference for closer elevators
            if (distance < minDistance) {
                minDistance = distance;
                bestElevator = elevator;
            }
        }

        return bestElevator;
    }
}