package io.github.rwibawa.apps.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import io.github.rwibawa.apps.elevator.Elevator;
import io.github.rwibawa.apps.model.Request;

public class ElevatorControllerTest {

    private static ElevatorController twoCarController(int floorA, int floorB) {
        List<Elevator> cars = new ArrayList<>();
        cars.add(new Elevator(1, 1, 10, floorA));
        cars.add(new Elevator(2, 1, 10, floorB));
        return new ElevatorController(cars, new NearestCarStrategy());
    }

    @Test
    public void dispatchesHallCallToNearestCar() {
        ElevatorController controller = twoCarController(1, 10);
        controller.submit(new Request(9, 2));

        controller.step();

        Elevator car1 = controller.getElevators().get(0);
        Elevator car2 = controller.getElevators().get(1);
        assertTrue("far car stays idle", car1.isIdle());
        assertFalse("near car is engaged", car2.isIdle());
    }

    @Test
    public void servesRequestEndToEnd() {
        ElevatorController controller = twoCarController(1, 10);
        controller.submit(new Request(3, 8));

        for (int i = 0; i < 100 && !controller.isAllServed(); i++) {
            controller.step();
        }

        assertEquals(1, controller.getServedCount());
        assertTrue(controller.isAllServed());
    }

    @Test
    public void servesMultipleConcurrentRequests() {
        ElevatorController controller = twoCarController(1, 10);
        controller.submit(new Request(2, 9));
        controller.submit(new Request(8, 1));
        controller.submit(new Request(5, 6));

        for (int i = 0; i < 200 && !controller.isAllServed(); i++) {
            controller.step();
        }

        assertEquals(3, controller.getServedCount());
        assertTrue(controller.isAllServed());
    }
}
