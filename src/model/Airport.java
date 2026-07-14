package model;


public class Airport {

    // Coordinate boundaries for airport location
    public static final int X_MIN = -180;
    public static final int X_MAX = 180;
    public static final int Y_MIN = -90;
    public static final int Y_MAX = 90;

    // Airport properties
    private final String name;
    private final String code;
    private final int x;
    private final int y;


    public Airport(String name, String code, int x, int y) throws InvalidAirportException {

        // Validate airport name
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidAirportException("Naziv aerodroma ne sme biti prazan.");
        }

        // Validate airport code
        if (code == null || code.isEmpty()) {
            throw new InvalidAirportException("Kod aerodroma ne sme biti prazan.");
        }
        if (!code.matches("[A-Z]{3}")) {
            throw new InvalidAirportException(
                    "Kod aerodroma mora imati tačno 3 velika slova (A-Z). Uneto: \"" + code + "\".");
        }

        // Validate geographical coordinates range
        if (x < X_MIN || x > X_MAX) {
            throw new InvalidAirportException(
                    "Koordinata X mora biti u opsegu [" + X_MIN + ", " + X_MAX + "]. Uneto: " + x + ".");
        }
        if (y < Y_MIN || y > Y_MAX) {
            throw new InvalidAirportException(
                    "Koordinata Y mora biti u opsegu [" + Y_MIN + ", " + Y_MAX + "]. Uneto: " + y + ".");
        }

        this.name = name.trim();
        this.code = code;
        this.x = x;
        this.y = y;
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Airport)) return false;
        Airport other = (Airport) o;
        return code.equals(other.code);
    }

    @Override
    public String toString() {
        return code + " - " + name + " (" + x + ", " + y + ")";
    }
}