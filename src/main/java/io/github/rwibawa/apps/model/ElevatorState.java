package io.github.rwibawa.apps.model;

/**
 * The operational state of an elevator car.
 */
public enum ElevatorState {
    /** Standing still with no pending targets. */
    IDLE,
    /** Travelling between floors. */
    MOVING,
    /** Stopped at a floor with the doors open to board/alight riders. */
    DOORS_OPEN
}
