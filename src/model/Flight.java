package model;

public class Flight {

    // Flight attributes
    private final Airport from;
    private final Airport to;
    private final int departureHour;
    private final int departureMinute;
    private final int durationMinutes;

    public Flight(Airport from, Airport to, int departureHour, int departureMinute,
                  int durationMinutes) throws InvalidFlightException {

        // Validate
        if (from == null || to == null) {
            throw new InvalidFlightException("Polazni i dolazni aerodrom moraju biti postavljeni.");
        }
        if (from.equals(to)) {
            throw new InvalidFlightException(
                    "Polazni i dolazni aerodrom ne smeju biti isti (" + from.getCode() + ").");
        }

        if (departureHour < 0 || departureHour > 23) {
            throw new InvalidFlightException(
                    "Sat poletanja mora biti u opsegu [0, 23]. Uneto: " + departureHour + ".");
        }
        if (departureMinute < 0 || departureMinute > 59) {
            throw new InvalidFlightException(
                    "Minut poletanja mora biti u opsegu [0, 59]. Uneto: " + departureMinute + ".");
        }

        if (durationMinutes <= 0) {
            throw new InvalidFlightException(
                    "Trajanje leta mora biti pozitivan broj minuta. Uneto: " + durationMinutes + ".");
        }

        this.from = from;
        this.to = to;
        this.departureHour = departureHour;
        this.departureMinute = departureMinute;
        this.durationMinutes = durationMinutes;
    }

    public Flight(Airport from, Airport to, String departure, int durationMinutes)
            throws InvalidFlightException {
        this(from, to, parseHour(departure), parseMinute(departure), durationMinutes);
    }

    // Helper method to validate the time format
    private static void checkFormat(String departure) throws InvalidFlightException {
        if (departure == null || !departure.matches("\\d{2}:\\d{2}")) {
            throw new InvalidFlightException(
                    "Vreme poletanja mora biti u formatu HH:MM. Uneto: \"" + departure + "\".");
        }
    }

    // Parses the hour component from the HH:MM string
    private static int parseHour(String departure) throws InvalidFlightException {
        checkFormat(departure);
        return Integer.parseInt(departure.substring(0, 2));
    }

    // Parses the minute component from the HH:MM string
    private static int parseMinute(String departure) throws InvalidFlightException {
        checkFormat(departure);
        return Integer.parseInt(departure.substring(3, 5));
    }

    public Airport getFrom() {
        return from;
    }

    public Airport getTo() {
        return to;
    }

    public int getDepartureHour() {
        return departureHour;
    }

    public int getDepartureMinute() {
        return departureMinute;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public String getDeparture() {
        return String.format("%02d:%02d", departureHour, departureMinute);
    }

    public int getDepartureInMinutes() {
        return departureHour * 60 + departureMinute;
    }

    @Override
    public String toString() {
        return from.getCode() + " -> " + to.getCode()
                + " u " + getDeparture() + ", trajanje " + durationMinutes + " min";
    }

}