package io.github.rwibawa.apps.sim;

import java.util.ArrayList;
import java.util.List;

import io.github.rwibawa.apps.controller.ElevatorController;
import io.github.rwibawa.apps.elevator.Elevator;

/**
 * Deterministic, tick-based driver for an elevator system. On each tick it
 * submits any scheduled hall calls, advances the {@link ElevatorController},
 * and (optionally) logs the fleet state. The run ends when all requests are
 * served and every car is idle, or when {@code maxTicks} is reached.
 */
public class Simulation {

    private final ElevatorController controller;
    private final List<ScheduledRequest> schedule;
    private final int maxTicks;
    private final boolean verbose;

    private int tick;

    public Simulation(ElevatorController controller,
                      List<ScheduledRequest> schedule,
                      int maxTicks,
                      boolean verbose) {
        this.controller = controller;
        this.schedule = new ArrayList<>(schedule);
        this.maxTicks = maxTicks;
        this.verbose = verbose;
    }

    public int getTick() {
        return tick;
    }

    public int getTotalRequests() {
        return schedule.size();
    }

    /**
     * Runs the simulation to completion.
     *
     * @return the number of ticks elapsed when the run finished
     */
    public int run() {
        for (tick = 0; tick < maxTicks; tick++) {
            submitDue();
            controller.step();
            if (verbose) {
                log();
            }
            if (controller.isAllServed() && !hasFutureRequests()) {
                tick++;
                break;
            }
        }
        if (verbose) {
            System.out.println("Done at tick " + tick
                + " — served " + controller.getServedCount()
                + "/" + schedule.size() + " requests.");
        }
        return tick;
    }

    private void submitDue() {
        for (ScheduledRequest sr : schedule) {
            if (sr.getTick() == tick) {
                controller.submit(sr.getRequest());
                if (verbose) {
                    System.out.println("  [tick " + tick + "] submit " + sr.getRequest());
                }
            }
        }
    }

    private boolean hasFutureRequests() {
        for (ScheduledRequest sr : schedule) {
            if (sr.getTick() > tick) {
                return true;
            }
        }
        return false;
    }

    private void log() {
        StringBuilder sb = new StringBuilder();
        sb.append("tick ").append(tick).append(": ");
        for (Elevator e : controller.getElevators()) {
            sb.append(e).append("  ");
        }
        System.out.println(sb.toString().trim());
    }
}
