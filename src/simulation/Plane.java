package simulation;

import model.Airport;
import model.Flight;


public class Plane {

    // Possible operational phases of a plane
    public enum State {
        WAITING,
        FLYING,
        LANDED
    }

    private final Flight flight;
    private final int scheduledDeparture;

    private State state = State.WAITING;


    private Point origin;
    private Point destination;
    private int startMinute;
    private int travelMinutes;

    private double progress = 0.0;

    public Plane(Flight flight, int scheduledDeparture) {
        this.flight = flight;
        this.scheduledDeparture = scheduledDeparture;


        this.origin = pointOf(flight.getFrom());
        this.destination = pointOf(flight.getTo());
        this.startMinute = scheduledDeparture;
        this.travelMinutes = flight.getDurationMinutes();
    }

    private static Point pointOf(Airport a) {
        return new Point(a.getX(), a.getY());
    }



    public Flight getFlight() {
        return flight;
    }

    public State getState() {
        return state;
    }

    public double getProgress() {
        return progress;
    }

    public int getScheduledDeparture() {
        return scheduledDeparture;
    }

    public boolean isDelayed() {
        return scheduledDeparture != flight.getDepartureInMinutes();
    }


    public Point getPosition() {
        return origin.interpolate(destination, progress);
    }

    public double getCurrentX() {
        return getPosition().getX();
    }

    public double getCurrentY() {
        return getPosition().getY();
    }

    public Point getOrigin() {
        return origin;
    }

    public Point getDestination() {
        return destination;
    }


    // Estimates flight time remaining
    public int getRemainingMinutes() {
        if (state == State.WAITING) {
            return travelMinutes;
        }
        if (state == State.LANDED) {
            return 0;
        }
        return (int) Math.round(travelMinutes * (1 - progress));
    }



    // Updates state and coordinates
    public void update(int currentMinutes) {
        if (state == State.LANDED) {
            return;
        }

        if (currentMinutes < startMinute) {
            state = State.WAITING;
            progress = 0.0;
            return;
        }

        int elapsed = currentMinutes - startMinute;

        if (elapsed >= travelMinutes) {
            progress = 1.0;
            state = State.LANDED;
            return;
        }


        progress = (double) elapsed / travelMinutes;
        state = State.FLYING;
    }

    // Dynamically alters route paths mid-flight
    public void redirectTo(Point newDestination, int currentMinutes) {
        if (state == State.LANDED) {
            return;
        }

        Point here = getPosition();
        double speed = originalSpeed();

        this.origin = here;
        this.destination = newDestination;
        this.startMinute = currentMinutes;

        double distance = here.distanceTo(newDestination);
        this.travelMinutes = Math.max(1, (int) Math.round(distance / speed));
        this.progress = 0.0;
        this.state = State.FLYING;
    }


    public void returnToOrigin(int currentMinutes) {
        redirectTo(pointOf(flight.getFrom()), currentMinutes);
    }


    // Evaluates velocity
    private double originalSpeed() {
        Point from = pointOf(flight.getFrom());
        Point to = pointOf(flight.getTo());
        double routeLength = from.distanceTo(to);
        if (routeLength == 0 || flight.getDurationMinutes() == 0) {
            return 1.0;
        }
        return routeLength / flight.getDurationMinutes();
    }

    @Override
    public String toString() {
        return flight.getFrom().getCode() + "->" + flight.getTo().getCode()
                + " [" + state + ", " + (int) (progress * 100) + "%]";
    }
}