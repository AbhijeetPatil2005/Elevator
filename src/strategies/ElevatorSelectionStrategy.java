package strategies;

import models.Elevator;
import models.Request;
import java.util.List;

/**
 * Strategy interface for selecting which elevator should service a request.
 * This allows different algorithms to be plugged in without modifying existing code.
 */
public interface ElevatorSelectionStrategy {
    /**
     * Selects the best elevator to service the given request.
     *
     * @param request The external request
     * @param elevators List of available elevators
     * @return The selected elevator, or null if no elevator can service the request
     */
    Elevator selectElevator(Request request, List<Elevator> elevators);
}