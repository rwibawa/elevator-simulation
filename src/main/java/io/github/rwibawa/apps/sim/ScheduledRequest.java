package io.github.rwibawa.apps.sim;

import io.github.rwibawa.apps.model.Request;

/**
 * A {@link Request} paired with the tick at which it should be submitted to the
 * controller, allowing reproducible simulation scenarios.
 */
public final class ScheduledRequest {

    private final int tick;
    private final Request request;

    public ScheduledRequest(int tick, Request request) {
        if (tick < 0) {
            throw new IllegalArgumentException("tick must be >= 0");
        }
        this.tick = tick;
        this.request = request;
    }

    public int getTick() {
        return tick;
    }

    public Request getRequest() {
        return request;
    }
}
