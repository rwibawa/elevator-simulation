package io.github.rwibawa.apps.sim;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

import io.github.rwibawa.apps.controller.ElevatorController;
import io.github.rwibawa.apps.controller.NearestCarStrategy;
import io.github.rwibawa.apps.elevator.Elevator;
import io.github.rwibawa.apps.model.Request;

public class SimulationTest {

    @Test
    public void scenarioCompletesWithinTickBudget() {
        List<Elevator> cars = new ArrayList<>();
        cars.add(new Elevator(1, 1, 10, 1));
        cars.add(new Elevator(2, 1, 10, 5));
        ElevatorController controller =
            new ElevatorController(cars, new NearestCarStrategy());

        List<ScheduledRequest> schedule = Arrays.asList(
            new ScheduledRequest(0, new Request(1, 9)),
            new ScheduledRequest(1, new Request(6, 2)),
            new ScheduledRequest(3, new Request(4, 10))
        );

        Simulation sim = new Simulation(controller, schedule, 100, false);
        int ticks = sim.run();

        assertEquals(3, controller.getServedCount());
        assertTrue("should finish before the budget", ticks < 100);
        assertTrue(controller.isAllServed());
    }

    @Test
    public void stopsAtMaxTicksWhenUnsatisfiable() {
        // A single car that can serve everything, but a tiny tick budget forces
        // the run to stop early without finishing.
        List<Elevator> cars = new ArrayList<>();
        cars.add(new Elevator(1, 1, 50, 1));
        ElevatorController controller =
            new ElevatorController(cars, new NearestCarStrategy());

        List<ScheduledRequest> schedule = Arrays.asList(
            new ScheduledRequest(0, new Request(1, 50))
        );

        Simulation sim = new Simulation(controller, schedule, 3, false);
        int ticks = sim.run();

        assertEquals(3, ticks);
        assertTrue(controller.getServedCount() < 1);
    }
}
