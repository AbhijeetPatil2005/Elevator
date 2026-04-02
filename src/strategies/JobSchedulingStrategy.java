package strategies;

import models.Elevator;
import java.util.List;

/**
 * Strategy interface for deciding the order in which an elevator stops at requested floors.
 * This allows different scheduling algorithms to be plugged in without modifying existing code.
 */
public interface JobSchedulingStrategy {
    /**
     * Schedules the destination floors for the given elevator.
     * Determines the order in which the elevator should visit the requested destinations.
     *
     * @param elevator The elevator to schedule
     * @param destinationFloor The new destination floor to add to the schedule
     */
    void scheduleJob(Elevator elevator, int destinationFloor);
}