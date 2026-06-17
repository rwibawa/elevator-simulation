package io.github.rwibawa.apps.elevator;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

import io.github.rwibawa.apps.model.ElevatorState;

public class ElevatorTest {

    /** Steps the car until it goes idle, recording floors where doors opened. */
    private static List<Integer> runUntilIdle(Elevator car, int maxSteps) {
        List<Integer> served = new ArrayList<>();
        for (int i = 0; i < maxSteps; i++) {
            car.step();
            if (car.getState() == ElevatorState.DOORS_OPEN) {
                served.add(car.getCurrentFloor());
            }
            if (car.isIdle()) {
                break;
            }
        }
        return served;
    }

    @Test
    public void movesTowardTargetAndStops() {
        Elevator car = new Elevator(1, 1, 10, 1);
        car.addTarget(5);

        List<Integer> served = runUntilIdle(car, 50);

        assertEquals(Arrays.asList(5), served);
        assertEquals(5, car.getCurrentFloor());
        assertTrue(car.isIdle());
    }

    @Test
    public void lookServesUpwardTargetsThenReverses() {
        Elevator car = new Elevator(1, 1, 10, 5);
        // Idle car picks UP first (nearest tie), sweeps up serving 7 then 8,
        // then reverses to serve 3.
        car.addTarget(7);
        car.addTarget(8);
        car.addTarget(3);

        List<Integer> served = runUntilIdle(car, 50);

        assertEquals(Arrays.asList(7, 8, 3), served);
        assertTrue(car.isIdle());
    }

    @Test
    public void idleCarHasNoDirection() {
        Elevator car = new Elevator(2, 1, 10, 4);
        assertTrue(car.isIdle());
    }
}
