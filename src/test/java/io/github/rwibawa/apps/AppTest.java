package io.github.rwibawa.apps;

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
import io.github.rwibawa.apps.sim.ScheduledRequest;
import io.github.rwibawa.apps.sim.Simulation;

/**
 * End-to-end test for the sample scenario wired up in {@link App}.
 */
public class AppTest {

    @Test
    public void sampleScenarioServesEveryRequest() {
        List<Elevator> cars = new ArrayList<>();
        cars.add(new Elevator(1, 1, 10, 1));
        cars.add(new Elevator(2, 1, 10, 10));
        ElevatorController controller =
            new ElevatorController(cars, new NearestCarStrategy());

        List<ScheduledRequest> schedule = Arrays.asList(
            new ScheduledRequest(0, new Request(1, 6)),
            new ScheduledRequest(0, new Request(9, 2)),
            new ScheduledRequest(2, new Request(3, 8)),
            new ScheduledRequest(4, new Request(7, 1)),
            new ScheduledRequest(6, new Request(5, 10))
        );

        Simulation sim = new Simulation(controller, schedule, 200, false);
        int ticks = sim.run();

        assertEquals(5, controller.getServedCount());
        assertTrue("simulation should finish before maxTicks", ticks < 200);
        assertTrue(controller.isAllServed());
    }
}
