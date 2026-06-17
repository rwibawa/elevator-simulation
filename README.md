# Elevator Simulation (Java, OOP)

A deterministic, tick-based elevator system simulation implemented with object-oriented design in Java.  
The system models multiple elevators, hall calls, passenger drop-offs, and dispatching through a central controller.

## Features

- Multiple elevators managed by a dispatcher/controller
- Deterministic discrete-time simulation (`step()` per tick)
- SCAN/LOOK behavior inside each elevator car
- Request lifecycle tracking (pending → pickup → in transit → served)
- Console demo scenario and JUnit test suite

## Architecture Overview

At each simulation tick:
1. Scheduled requests due at the current tick are submitted.
2. The controller dispatches new hall calls to elevators.
3. Each elevator advances exactly one step (move/open doors/idle).
4. The controller processes pickups and drop-offs.
5. The simulation ends when all requests are served and all cars are idle (or `maxTicks` is reached).

## Class-by-Class Design

### `io.github.rwibawa.apps.App`
- Entry point for the console demo.
- Creates a 10-floor scenario with 2 elevators.
- Schedules sample requests and runs `Simulation`.

### `io.github.rwibawa.apps.model.Direction`
- Enum: `UP`, `DOWN`, `IDLE`.
- Includes `opposite()` helper for direction reversal.

### `io.github.rwibawa.apps.model.ElevatorState`
- Enum: `IDLE`, `MOVING`, `DOORS_OPEN`.

### `io.github.rwibawa.apps.model.Request`
- Represents one hall call + destination intent.
- Fields: pickup `floor`, derived `direction`, `destinationFloor`.
- Validates pickup and destination are not equal.

### `io.github.rwibawa.apps.elevator.Elevator`
- Models one elevator car.
- Holds car identity, floor bounds, current floor, direction, state, and target stops.
- Core API:
  - `addTarget(int floor)`: add stop request.
  - `step()`: perform one simulation tick.
- Behavior:
  - Uses LOOK-style service ordering.
  - Reverses direction only when no targets remain ahead.
  - Opens doors when serving a target floor.

### `io.github.rwibawa.apps.controller.DispatchStrategy`
- Strategy interface for selecting an elevator for a hall call.

### `io.github.rwibawa.apps.controller.NearestCarStrategy`
- Dispatch implementation that scores cars by estimated service cost.
- Prefers:
  1. Idle and close cars
  2. Cars already moving toward the call in matching direction
  3. Other cars with a large penalty

### `io.github.rwibawa.apps.controller.ElevatorController`
- Coordinates the fleet and request lifecycle.
- Queues pending hall calls, dispatches them, advances all cars.
- Tracks three request phases:
  - Pending
  - Awaiting pickup
  - In transit
- Marks requests as served after destination door-open event.

### `io.github.rwibawa.apps.sim.ScheduledRequest`
- Immutable pair: `(tick, Request)`.
- Used for deterministic scenario injection.

### `io.github.rwibawa.apps.sim.Simulation`
- Tick driver for the full system.
- Submits due scheduled requests, steps controller, optionally logs state.
- Ends when all work is complete or tick budget is exhausted.

## Project Structure

```text
src/main/java/io/github/rwibawa/apps/
├── App.java
├── controller/
│   ├── DispatchStrategy.java
│   ├── ElevatorController.java
│   └── NearestCarStrategy.java
├── elevator/
│   └── Elevator.java
├── model/
│   ├── Direction.java
│   ├── ElevatorState.java
│   └── Request.java
└── sim/
    ├── ScheduledRequest.java
    └── Simulation.java

src/test/java/io/github/rwibawa/apps/
├── AppTest.java
├── controller/ElevatorControllerTest.java
├── elevator/ElevatorTest.java
└── sim/SimulationTest.java
```

## Requirements

- Java 8+ (recommended: Java 11+)
- Maven 3.6+

## Build & Test

```bash
mvn clean test
```

## Run the Demo

Option 1 (Maven exec):

```bash
mvn -q compile exec:java -Dexec.mainClass=io.github.rwibawa.apps.App
```

Option 2 (plain Java):

```bash
mvn -q compile
java -cp target/classes io.github.rwibawa.apps.App
```

## Example Output (Excerpt)

```text
Elevator simulation: floors 1-10, 2 cars, SCAN/LOOK dispatch.

  [tick 0] submit Request{floor=1, dir=UP, dest=6}
  [tick 0] submit Request{floor=9, dir=DOWN, dest=2}
tick 0: Car#1[floor=1, dir=UP, state=MOVING, targets=[6]]  Car#2[floor=9, dir=DOWN, state=MOVING, targets=[2]]
tick 1: Car#1[floor=2, dir=UP, state=MOVING, targets=[6]]  Car#2[floor=8, dir=DOWN, state=MOVING, targets=[2]]
  [tick 2] submit Request{floor=3, dir=UP, dest=8}
tick 2: Car#1[floor=3, dir=UP, state=DOORS_OPEN, targets=[6, 8]]  Car#2[floor=7, dir=DOWN, state=MOVING, targets=[2]]
```

## Extending the System

- Add a new dispatch policy by implementing `DispatchStrategy`.
- Change scenario complexity by editing the `ScheduledRequest` list in `App`.
- Tune simulation behavior with `Simulation(maxTicks, verbose)`.
