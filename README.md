# Air Traffic Simulation

A desktop application that simulates air traffic between airports, built with Java and AWT. Airports and flights can be entered manually or loaded from CSV/JSON files, displayed on an interactive map, and animated in a time-based simulation of departures and flights.

This project was developed for an Object-Oriented Programming course (OOP2). The user interface is in Serbian; the code and documentation are in English.

## Features

**Data entry and display**
- Add airports (name, 3-letter code, coordinates) and flights (origin, destination, departure time, duration) through forms with validation
- Load and save data in both CSV and JSON formats
- Airports are kept sorted by code, flights by departure time

**Interactive map**
- Airports drawn as squares at their geographic coordinates, with the north–south axis correctly oriented
- Click an airport to select it (blinks red); toggle visibility per airport via checkboxes
- An inactivity timer that pauses while an airport is selected or the simulation is running

**Flight simulation**
- Time-based simulation starting at 00:00, where one real second equals ten simulated minutes
- Departure scheduling that enforces a minimum gap between successive departures from the same airport
- Planes drawn as moving circles, with start, pause, and reset controls

## Project structure

```
src/
├── model/         Airport, Flight, and their validation exceptions (pure data)
├── simulation/    SimulationEngine, Plane, Point (time and movement)
├── gui/           MainWindow (coordinator), panels, MapCanvas, AppController
└── util/          InactivityTimer

test-data/         Sample CSV and JSON files
```

The design keeps a one-way dependency: `gui` and `simulation` depend on `model`, but `model` depends on nothing. The GUI follows a coordinator pattern — panels never talk to each other directly, only through `MainWindow` via the `AppController` interface.

## Requirements

- Java 26 (or a recent JDK)
- No external libraries (AWT and standard library only; JSON is parsed manually)

## Running

The project uses only Java and AWT — no build tool or external libraries — so it can be opened in any Java IDE 
(IntelliJ IDEA, Eclipse, etc.). Run the `main` method in `gui.MainWindow`.

## Test data

Sample airports and flights are provided in `test-data/`. Once the application is running, load them via **File → CSV → Load** (or **File → JSON → Load**) and select the file.

On macOS the menu bar appears in the system bar at the top of the screen, not inside the window.