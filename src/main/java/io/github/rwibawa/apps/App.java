package io.github.rwibawa.apps;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import io.github.rwibawa.apps.controller.ElevatorController;
import io.github.rwibawa.apps.controller.NearestCarStrategy;
import io.github.rwibawa.apps.elevator.Elevator;
import io.github.rwibawa.apps.model.Request;
import io.github.rwibawa.apps.sim.ScheduledRequest;
import io.github.rwibawa.apps.sim.Simulation;

/**
 * Console demo of the elevator simulation: a 10-floor building with two cars
 * serving a fixed set of hall calls under the SCAN/LOOK strategy.
 */
public class App {

    private static final int MIN_FLOOR = 1;
    private static final int MAX_FLOOR = 10;

    public static void main(String[] args) {
        List<Elevator> cars = new ArrayList<>();
        cars.add(new Elevator(1, MIN_FLOOR, MAX_FLOOR, 1));
        cars.add(new Elevator(2, MIN_FLOOR, MAX_FLOOR, 10));

        ElevatorController controller =
            new ElevatorController(cars, new NearestCarStrategy());

        List<ScheduledRequest> schedule = Arrays.asList(
            new ScheduledRequest(0, new Request(1, 6)),
            new ScheduledRequest(0, new Request(9, 2)),
            new ScheduledRequest(2, new Request(3, 8)),
            new ScheduledRequest(4, new Request(7, 1)),
            new ScheduledRequest(6, new Request(5, 10))
        );

        System.out.println("Elevator simulation: floors " + MIN_FLOOR + "-" + MAX_FLOOR
            + ", " + cars.size() + " cars, SCAN/LOOK dispatch.\n");

        Simulation sim = new Simulation(controller, schedule, 200, true);
        sim.run();
    }
}
