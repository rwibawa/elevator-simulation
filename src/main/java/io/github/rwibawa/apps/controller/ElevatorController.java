package io.github.rwibawa.apps.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import io.github.rwibawa.apps.elevator.Elevator;
import io.github.rwibawa.apps.model.ElevatorState;
import io.github.rwibawa.apps.model.Request;

/**
 * Central dispatcher that owns a fleet of {@link Elevator}s and routes hall
 * calls to them using a {@link DispatchStrategy}.
 *
 * <p>A request lives through three phases:
 * <ol>
 *   <li><b>pending</b> – received but not yet assigned to a car;</li>
 *   <li><b>awaiting pickup</b> – assigned; the car has the pickup floor as a
 *       target and is on its way;</li>
 *   <li><b>in transit</b> – the passenger has boarded (doors opened at the
 *       pickup floor) and the destination floor is now a car target.</li>
 * </ol>
 * A request is <b>served</b> once the car opens its doors at the destination.
 */
public class ElevatorController {

    private final List<Elevator> elevators;
    private final DispatchStrategy strategy;

    private final List<Request> pending = new ArrayList<>();
    private final List<Assignment> awaitingPickup = new ArrayList<>();
    private final List<Assignment> inTransit = new ArrayList<>();

    private int servedCount;

    /** Pairs a request with the elevator assigned to serve it. */
    private static final class Assignment {
        final Request request;
        final Elevator elevator;

        Assignment(Request request, Elevator elevator) {
            this.request = request;
            this.elevator = elevator;
        }
    }

    public ElevatorController(List<Elevator> elevators, DispatchStrategy strategy) {
        if (elevators == null || elevators.isEmpty()) {
            throw new IllegalArgumentException("at least one elevator required");
        }
        this.elevators = new ArrayList<>(elevators);
        this.strategy = strategy;
    }

    public List<Elevator> getElevators() {
        return Collections.unmodifiableList(elevators);
    }

    public int getServedCount() {
        return servedCount;
    }

    /**
     * Queues a new hall call for dispatch on the next tick.
     */
    public void submit(Request request) {
        pending.add(request);
    }

    /**
     * @return true when there is no outstanding work: nothing pending, no car
     *         awaiting a pickup, nothing in transit, and every car is idle.
     */
    public boolean isAllServed() {
        if (!pending.isEmpty() || !awaitingPickup.isEmpty() || !inTransit.isEmpty()) {
            return false;
        }
        for (Elevator e : elevators) {
            if (!e.isIdle()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Advances the whole system by one tick: dispatch pending calls, move every
     * car, then process boardings and completed drop-offs.
     */
    public void step() {
        dispatchPending();
        for (Elevator e : elevators) {
            e.step();
        }
        processStops();
    }

    private void dispatchPending() {
        Iterator<Request> it = pending.iterator();
        while (it.hasNext()) {
            Request r = it.next();
            Elevator car = strategy.selectElevator(elevators, r);
            car.addTarget(r.getFloor());
            awaitingPickup.add(new Assignment(r, car));
            it.remove();
        }
    }

    private void processStops() {
        // Board passengers whose car just opened doors at their pickup floor.
        Iterator<Assignment> pickups = awaitingPickup.iterator();
        while (pickups.hasNext()) {
            Assignment a = pickups.next();
            Elevator car = a.elevator;
            if (car.getState() == ElevatorState.DOORS_OPEN
                && car.getCurrentFloor() == a.request.getFloor()) {
                car.addTarget(a.request.getDestinationFloor());
                inTransit.add(a);
                pickups.remove();
            }
        }

        // Complete requests whose car just opened doors at the destination.
        Iterator<Assignment> drops = inTransit.iterator();
        while (drops.hasNext()) {
            Assignment a = drops.next();
            Elevator car = a.elevator;
            if (car.getState() == ElevatorState.DOORS_OPEN
                && car.getCurrentFloor() == a.request.getDestinationFloor()) {
                servedCount++;
                drops.remove();
            }
        }
    }
}
