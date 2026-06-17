package io.github.rwibawa.apps.controller;

import java.util.List;

import io.github.rwibawa.apps.elevator.Elevator;
import io.github.rwibawa.apps.model.Direction;
import io.github.rwibawa.apps.model.Request;

/**
 * Assigns a hall call to the car that can serve it soonest. The cost estimate
 * favours, in order: idle cars, cars already moving toward the call in the same
 * direction, and otherwise the car whose distance is smallest.
 */
public class NearestCarStrategy implements DispatchStrategy {

    @Override
    public Elevator selectElevator(List<Elevator> elevators, Request request) {
        Elevator best = null;
        int bestCost = Integer.MAX_VALUE;
        for (Elevator e : elevators) {
            int cost = cost(e, request);
            if (cost < bestCost) {
                bestCost = cost;
                best = e;
            }
        }
        return best;
    }

    private int cost(Elevator e, Request request) {
        int callFloor = request.getFloor();
        int distance = Math.abs(e.getCurrentFloor() - callFloor);

        if (e.isIdle()) {
            // Idle cars are cheapest; only travel distance matters.
            return distance;
        }

        Direction carDir = e.getDirection();
        boolean movingTowardCall =
            carDir == Direction.UP && callFloor >= e.getCurrentFloor()
            || carDir == Direction.DOWN && callFloor <= e.getCurrentFloor();

        if (movingTowardCall && carDir == request.getDirection()) {
            // On the way and same direction: small penalty on top of distance.
            return distance;
        }
        // Car must finish its current sweep first; penalise so idle/aligned cars win.
        return distance + 1000;
    }
}
