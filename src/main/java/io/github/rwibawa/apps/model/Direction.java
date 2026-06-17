package io.github.rwibawa.apps.model;

/**
 * The travel direction of an elevator or a hall call.
 */
public enum Direction {
    UP,
    DOWN,
    IDLE;

    /**
     * @return the opposite travel direction; IDLE stays IDLE.
     */
    public Direction opposite() {
        switch (this) {
            case UP:
                return DOWN;
            case DOWN:
                return UP;
            default:
                return IDLE;
        }
    }
}
