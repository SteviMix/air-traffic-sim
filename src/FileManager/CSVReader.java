package FileManager;

import model.Airport;
import model.Flight;
import model.InvalidAirportException;
import model.InvalidFlightException;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

public class CSVReader {

    // States to track which section of the file is currently being parsed
    private enum Section { NONE, AIRPORTS, FLIGHTS }

    public LoadedData read(String path) throws FileFormatException {
        ArrayList<Airport> airports = new ArrayList<>();
        ArrayList<Flight> flights = new ArrayList<>();

        // Link flight codes to Airport objects
        HashMap<String, Airport> byCode = new HashMap<>();

        Section section = Section.NONE;
        int lineNumber = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();

                if (line.isEmpty()) {
                    continue;
                }

                if (line.equals("# AIRPORTS")) {
                    section = Section.AIRPORTS;
                    continue;
                }
                if (line.equals("# FLIGHTS")) {
                    section = Section.FLIGHTS;
                    continue;
                }

                if (line.startsWith("CODE,") || line.startsWith("FROM,")) {
                    continue;
                }

                if (section == Section.NONE) {
                    throw new FileFormatException(
                            "Fajl ne počinje očekivanom sekcijom \"# AIRPORTS\". "
                                    + "Proverite format ili unesite novi fajl.");
                }

                // Parse line based on the current active section
                if (section == Section.AIRPORTS) {
                    Airport a = parseAirport(line, lineNumber);
                    if (byCode.containsKey(a.getCode())) {
                        throw new FileFormatException(
                                "Dupli kod aerodroma \"" + a.getCode() + "\" (linija "
                                        + lineNumber + ").");
                    }
                    airports.add(a);
                    byCode.put(a.getCode(), a);
                } else {
                    Flight f = parseFlight(line, lineNumber, byCode);
                    flights.add(f);
                }
            }
        } catch (IOException e) {
            throw new FileFormatException(
                    "Ne mogu da otvorim ili pročitam fajl: \"" + path + "\". "
                            + "Proverite da li fajl postoji i da li imate dozvolu za čitanje.");
        }

        if (airports.isEmpty()) {
            throw new FileFormatException(
                    "Fajl ne sadrži nijedan aerodrom. Proverite format ili unesite novi fajl.");
        }

        return new LoadedData(airports, flights);
    }

    // Helper to parse a single line of airport data
    private Airport parseAirport(String line, int lineNumber) throws FileFormatException {
        String[] parts = line.split(",");
        if (parts.length != 4) {
            throw new FileFormatException(
                    "Neispravan red aerodroma (linija " + lineNumber + "): očekivane su 4 kolone "
                            + "(CODE,NAME,X,Y), a pronađeno " + parts.length + ". Proverite format.");
        }

        String code = parts[0].trim();
        String name = parts[1].trim();
        int x = parseInt(parts[2], "X", lineNumber);
        int y = parseInt(parts[3], "Y", lineNumber);

        try {
            return new Airport(name, code, x, y);
        } catch (InvalidAirportException e) {

            throw new FileFormatException("Linija " + lineNumber + ": " + e.getMessage());
        }
    }

    // Helper to parse a single line of flight data
    private Flight parseFlight(String line, int lineNumber, HashMap<String, Airport> byCode)
            throws FileFormatException {
        String[] parts = line.split(",");
        if (parts.length != 4) {
            throw new FileFormatException(
                    "Neispravan red leta (linija " + lineNumber + "): očekivane su 4 kolone "
                            + "(FROM,TO,DEPARTURE,DURATION), a pronađeno " + parts.length + ". Proverite format.");
        }

        String fromCode = parts[0].trim();
        String toCode = parts[1].trim();
        String departure = parts[2].trim();
        int duration = parseInt(parts[3], "DURATION", lineNumber);

        Airport from = byCode.get(fromCode);
        Airport to = byCode.get(toCode);

        if (from == null) {
            throw new FileFormatException(
                    "Let na liniji " + lineNumber + " koristi nepoznat aerodrom \"" + fromCode
                            + "\". Aerodrom mora biti definisan u sekciji # AIRPORTS.");
        }
        if (to == null) {
            throw new FileFormatException(
                    "Let na liniji " + lineNumber + " koristi nepoznat aerodrom \"" + toCode
                            + "\". Aerodrom mora biti definisan u sekciji # AIRPORTS.");
        }

        try {
            return new Flight(from, to, departure, duration);
        } catch (InvalidFlightException e) {
            throw new FileFormatException("Linija " + lineNumber + ": " + e.getMessage());
        }
    }


    private int parseInt(String text, String columnName, int lineNumber) throws FileFormatException {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new FileFormatException(
                    "Kolona " + columnName + " (linija " + lineNumber + ") mora biti ceo broj. "
                            + "Pronađeno: \"" + text.trim() + "\".");
        }
    }
}