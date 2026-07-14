package simulation;

import model.Airport;
import model.Flight;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;


public class SimulationEngine {

    // Simulation configuration
    private static final int TICK_MS = 200;
    private static final int MINUTES_PER_TICK = 2;
    private static final int SLOT_MINUTES = 10;
    private static final int MINUTES_IN_DAY = 24 * 60;


    public interface SimulationListener {
        void onSimulationUpdated();
    }

    private final SimulationListener listener;

    // Active state of simulation
    private final ArrayList<Plane> planes = new ArrayList<>();
    private int currentMinutes = 0;
    private boolean running = false;
    private Thread thread;

    public SimulationEngine(SimulationListener listener) {
        this.listener = listener;
    }



    // Prepares and computes takeoff times
    public synchronized void schedule(java.util.List<Flight> flights) {
        planes.clear();


        HashMap<String, Integer> lastDeparture = new HashMap<>();


        ArrayList<Flight> sorted = new ArrayList<>(flights);
        sorted.sort(Comparator.comparingInt(Flight::getDepartureInMinutes));

        // Evaluate schedules, pushing departure times forward if an airport runway is busy
        for (Flight f : sorted) {
            String fromCode = f.getFrom().getCode();
            int planned = f.getDepartureInMinutes();

            Integer last = lastDeparture.get(fromCode);
            int actual = computeDeparture(planned, last);

            lastDeparture.put(fromCode, actual);
            planes.add(new Plane(f, actual));
        }
    }


    private int computeDeparture(int planned, Integer last) {
        if (last == null) {
            return planned;
        }
        int earliest = last + SLOT_MINUTES;
        return Math.max(planned, earliest);
    }




    // Activates or resumes the simulation
    public synchronized void start() {
        if (running) {
            return;
        }
        running = true;

        if (thread == null || !thread.isAlive()) {
            thread = new Thread(this::run);
            thread.setDaemon(true);
            thread.start();
        }
    }


    public synchronized void pause() {
        running = false;
    }


    public synchronized void reset() {
        running = false;
        currentMinutes = 0;
        for (Plane p : planes) {
            p.update(0);
        }
        notifyUpdated();
    }

    public synchronized boolean isRunning() {
        return running;
    }

    public synchronized int getCurrentMinutes() {
        return currentMinutes;
    }


    public synchronized String getCurrentTimeString() {
        return String.format("%02d:%02d", currentMinutes / 60, currentMinutes % 60);
    }


    public synchronized ArrayList<Plane> getPlanes() {
        return new ArrayList<>(planes);
    }



    private void run() {
        while (true) {
            try {
                Thread.sleep(TICK_MS);
            } catch (InterruptedException e) {
                return;
            }

            synchronized (this) {
                if (!running) {
                    continue;
                }

                currentMinutes += MINUTES_PER_TICK;

                if (currentMinutes >= MINUTES_IN_DAY) {
                    currentMinutes = MINUTES_IN_DAY;
                    running = false;
                }

                for (Plane p : planes) {
                    p.update(currentMinutes);
                }
            }

            notifyUpdated();
        }
    }

    private void notifyUpdated() {
        if (listener != null) {
            listener.onSimulationUpdated();
        }
    }
}