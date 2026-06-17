package io.github.rwibawa.apps.elevator;

import java.util.TreeSet;

import io.github.rwibawa.apps.model.Direction;
import io.github.rwibawa.apps.model.ElevatorState;

/**
 * A single elevator car that serves stop requests using the SCAN/LOOK
 * algorithm: it keeps moving in its current direction, serving every target
 * stop along the way, and only reverses when there are no further targets
 * ahead. When no targets remain it becomes {@link ElevatorState#IDLE}.
 *
 * <p>The car advances exactly one floor (or opens its doors) per call to
 * {@link #step()}, which makes the overall simulation deterministic.
 */
public class Elevator {

    private final int id;
    private final int minFloor;
    private final int maxFloor;

    private int currentFloor;
    private Direction direction = Direction.IDLE;
    private ElevatorState state = ElevatorState.IDLE;

    /** Target floors at or above the current position to serve while going UP. */
    private final TreeSet<Integer> targets = new TreeSet<>();

    public Elevator(int id, int minFloor, int maxFloor, int startFloor) {
        if (minFloor > maxFloor) {
            throw new IllegalArgumentException("minFloor > maxFloor");
        }
        if (startFloor < minFloor || startFloor > maxFloor) {
            throw new IllegalArgumentException("startFloor out of range");
        }
        this.id = id;
        this.minFloor = minFloor;
        this.maxFloor = maxFloor;
        currentFloor = startFloor;
    }

    public int getId() {
        return id;
    }

    public int getCurrentFloor() {
        return currentFloor;
    }

    public Direction getDirection() {
        return direction;
    }

    public ElevatorState getState() {
        return state;
    }

    public boolean isIdle() {
        return state == ElevatorState.IDLE && targets.isEmpty();
    }

    public boolean hasTargets() {
        return !targets.isEmpty();
    }

    /**
     * Adds a floor the elevator must stop at. Requests for the current floor
     * are ignored. If the car was idle, it picks an initial direction toward
     * the new target.
     *
     * @param floor a floor within this car's range
     */
    public void addTarget(int floor) {
        if (floor < minFloor || floor > maxFloor) {
            throw new IllegalArgumentException("target out of range: " + floor);
        }
        if (floor == currentFloor && state != ElevatorState.MOVING) {
            // Already here and not mid-travel: serve via a door cycle next step.
            targets.add(floor);
        } else if (floor != currentFloor) {
            targets.add(floor);
        }
        if (direction == Direction.IDLE && !targets.isEmpty()) {
            direction = floor > currentFloor ? Direction.UP : Direction.DOWN;
            state = ElevatorState.MOVING;
        }
    }

    /**
     * Advances the elevator by one tick.
     *
     * <p>Order of operations:
     * <ol>
     *   <li>If the current floor is a target, open the doors (serve it) and stop.</li>
     *   <li>Otherwise pick/keep a direction using LOOK and move one floor.</li>
     *   <li>If nothing left to do, go idle.</li>
     * </ol>
     */
    public void step() {
        if (targets.isEmpty()) {
            direction = Direction.IDLE;
            state = ElevatorState.IDLE;
            return;
        }

        if (targets.contains(currentFloor)) {
            targets.remove(currentFloor);
            state = ElevatorState.DOORS_OPEN;
            // After serving, settle direction for subsequent ticks.
            if (targets.isEmpty()) {
                direction = Direction.IDLE;
            } else if (!hasTargetsAhead()) {
                direction = direction.opposite();
            }
            return;
        }

        if (direction == Direction.IDLE || !hasTargetsAhead()) {
            direction = chooseDirection();
        }

        state = ElevatorState.MOVING;
        currentFloor += direction == Direction.UP ? 1 : -1;

        // Arrived at a target this tick: open doors immediately.
        if (targets.contains(currentFloor)) {
            targets.remove(currentFloor);
            state = ElevatorState.DOORS_OPEN;
            if (targets.isEmpty()) {
                direction = Direction.IDLE;
            } else if (!hasTargetsAhead()) {
                direction = direction.opposite();
            }
        }
    }

    private boolean hasTargetsAhead() {
        if (direction == Direction.UP) {
            Integer higher = targets.ceiling(currentFloor + 1);
            return higher != null;
        }
        if (direction == Direction.DOWN) {
            Integer lower = targets.floor(currentFloor - 1);
            return lower != null;
        }
        return false;
    }

    private Direction chooseDirection() {
        Integer higher = targets.ceiling(currentFloor + 1);
        Integer lower = targets.floor(currentFloor - 1);
        if (higher != null && lower == null) {
            return Direction.UP;
        }
        if (lower != null && higher == null) {
            return Direction.DOWN;
        }
        if (higher == null && lower == null) {
            return Direction.IDLE;
        }
        // Both sides have targets: go to the nearer one.
        int upDist = higher - currentFloor;
        int downDist = currentFloor - lower;
        return upDist <= downDist ? Direction.UP : Direction.DOWN;
    }

    @Override
    public String toString() {
        return "Car#" + id + "[floor=" + currentFloor
            + ", dir=" + direction
            + ", state=" + state
            + ", targets=" + targets + "]";
    }
}
