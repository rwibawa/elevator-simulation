package io.github.rwibawa.apps.controller;

import java.util.List;

import io.github.rwibawa.apps.elevator.Elevator;
import io.github.rwibawa.apps.model.Request;

/**
 * Strategy for choosing which elevator should serve a given hall call.
 */
public interface DispatchStrategy {

    /**
     * Selects the most suitable elevator for the request.
     *
     * @param elevators the available cars (never empty)
     * @param request   the hall call to assign
     * @return the chosen elevator
     */
    Elevator selectElevator(List<Elevator> elevators, Request request);
}
