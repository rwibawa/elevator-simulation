# Elevator System Simulation — Implementation Plan

## Problem
Build an object-oriented simulation of an elevator system in Java (Maven project
`io.github.rwibawa.apps`). Currently the project is a Hello World skeleton with
JUnit 3.8.1.

## Approach
Model the domain with clean OOP classes and a deterministic, tick-based
(discrete time-step) simulation engine. A central `ElevatorController`
(dispatcher) assigns hall calls to multiple `Elevator` cars. Each elevator uses
a **SCAN/LOOK** strategy: it keeps moving in its current direction serving all
stops along the way, then reverses when there are no further requests ahead.
The `App` runs a console demo that logs every tick; JUnit tests verify the core
logic.

## Design (packages under `io.github.rwibawa.apps`)

- `model/`
  - `Direction` (enum: UP, DOWN, IDLE)
  - `ElevatorState` (enum: MOVING, STOPPED/DOORS_OPEN, IDLE)
  - `Request` — a hall call: floor + desired direction; and car calls (target floor)
- `elevator/`
  - `Elevator` — id, currentFloor, direction, state, set of target floors
    (up-set / down-set). Implements one `step()` per tick: move one floor,
    open doors at a target, pick next target via LOOK logic.
  - `Building` — number of floors, list of elevators (optional helper)
- `controller/`
  - `DispatchStrategy` (interface) — `Elevator selectElevator(List<Elevator>, Request)`
  - `NearestCarStrategy` (default impl used to assign hall calls to the best car)
  - `ElevatorController` — holds elevators + pending hall calls, dispatches calls,
    advances all elevators each tick.
- `sim/`
  - `Simulation` — drives ticks, injects scheduled requests, prints per-tick log,
    detects completion (all requests served, all cars idle).
  - `ScheduledRequest` — request paired with the tick it should be issued.
- `App` — builds a sample building + scenario and runs the simulation to console.

## Key behaviors
- Hall call (external): floor + intended travel direction.
- Car call (internal): rider selects a destination once boarded (modeled by
  attaching destination floors to the elevator when doors open at the pickup).
- LOOK: serve all targets in the current direction; reverse only when none remain
  ahead; go IDLE when no targets at all.
- Dispatch: assign each new hall call to the elevator that can serve it soonest
  (idle/closest, or already moving toward it in the same direction).

## Testing (JUnit)
- Upgrade JUnit `3.8.1` -> `4.13.2` in `pom.xml` (needed for modern annotations
  and assertions; existing `AppTest` will be rewritten to JUnit 4).
- Tests:
  - Single elevator moves toward a target and stops correctly.
  - LOOK reversal: serves up-targets then down-targets without thrashing.
  - Controller dispatches a hall call to the nearest suitable car.
  - Full simulation: a fixed scenario completes within an expected tick budget
    and every request is served.

## Notes / Considerations
- Deterministic engine => tests are reproducible (no threads, no real time).
- Keep classes small and single-responsibility; favor composition.
- Console output: one concise line per tick showing each car's floor/dir/state
  and pending calls.
