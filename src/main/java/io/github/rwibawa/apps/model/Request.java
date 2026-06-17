package io.github.rwibawa.apps.model;

/**
 * A hall call: a passenger waiting at {@code floor} who wants to travel in
 * {@code direction}. When the assigned elevator opens its doors at
 * {@code floor}, the passenger boards and selects {@code destinationFloor}
 * (a car call).
 */
public final class Request {

    private final int floor;
    private final Direction direction;
    private final int destinationFloor;

    public Request(int floor, int destinationFloor) {
        if (floor == destinationFloor) {
            throw new IllegalArgumentException(
                "floor and destinationFloor must differ: " + floor);
        }
        this.floor = floor;
        this.destinationFloor = destinationFloor;
        direction = destinationFloor > floor ? Direction.UP : Direction.DOWN;
    }

    public int getFloor() {
        return floor;
    }

    public Direction getDirection() {
        return direction;
    }

    public int getDestinationFloor() {
        return destinationFloor;
    }

    @Override
    public String toString() {
        return "Request{floor=" + floor
            + ", dir=" + direction
            + ", dest=" + destinationFloor + "}";
    }
}
