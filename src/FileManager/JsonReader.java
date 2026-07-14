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


public class JsonReader {

    public LoadedData read(String path) throws FileFormatException {
        // Load file into string
        String content = readWholeFile(path);

        ArrayList<Airport> airports = new ArrayList<>();
        ArrayList<Flight> flights = new ArrayList<>();
        HashMap<String, Airport> byCode = new HashMap<>();

        String airportsBlock = extractArray(content, "airports");
        String flightsBlock = extractArray(content, "flights");

        // parse airports
        for (String obj : extractObjects(airportsBlock)) {
            String code = extractString(obj, "code");
            String name = extractString(obj, "name");
            int x = extractInt(obj, "x");
            int y = extractInt(obj, "y");

            Airport a;
            try {
                a = new Airport(name, code, x, y);
            } catch (InvalidAirportException e) {
                throw new FileFormatException("Neispravan aerodrom u JSON-u: " + e.getMessage());
            }
            if (byCode.containsKey(code)) {
                throw new FileFormatException(
                        "Dupli kod aerodroma \"" + code + "\" u JSON fajlu. "
                                + "Svaki aerodrom mora imati jedinstven kod.");
            }
            airports.add(a);
            byCode.put(code, a);
        }

        // parse flights
        for (String obj : extractObjects(flightsBlock)) {
            String fromCode = extractString(obj, "from");
            String toCode = extractString(obj, "to");
            String departure = extractString(obj, "departure");
            int duration = extractInt(obj, "duration");

            Airport from = byCode.get(fromCode);
            Airport to = byCode.get(toCode);
            if (from == null || to == null) {
                String missing = (from == null) ? fromCode : toCode;
                throw new FileFormatException(
                        "Let koristi nepoznat aerodrom \"" + missing + "\". "
                                + "Aerodrom mora biti definisan u \"airports\" delu.");
            }

            try {
                flights.add(new Flight(from, to, departure, duration));
            } catch (InvalidFlightException e) {
                throw new FileFormatException("Neispravan let u JSON-u: " + e.getMessage());
            }
        }

        if (airports.isEmpty()) {
            throw new FileFormatException(
                    "JSON fajl ne sadrži nijedan aerodrom. Proverite format ili unesite novi fajl.");
        }

        return new LoadedData(airports, flights);
    }

    // Reads the entire file line by line and merges it into a single String
    private String readWholeFile(String path) throws FileFormatException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        } catch (IOException e) {
            throw new FileFormatException(
                    "Ne mogu da otvorim ili pročitam fajl: \"" + path + "\". "
                            + "Proverite da li fajl postoji i da li imate dozvolu za čitanje.");
        }
        return sb.toString();
    }


    // Extracts the inner contents between '[' and ']'
    private String extractArray(String content, String key) throws FileFormatException {
        String marker = "\"" + key + "\"";
        int keyPos = content.indexOf(marker);
        if (keyPos < 0) {
            throw new FileFormatException(
                    "JSON ne sadrži očekivani deo \"" + key + "\". "
                            + "Proverite format ili unesite novi fajl.");
        }
        int open = content.indexOf('[', keyPos);
        int close = content.indexOf(']', open);
        if (open < 0 || close < 0) {
            throw new FileFormatException(
                    "Deo \"" + key + "\" u JSON-u nije ispravno zatvoren uglastim zagradama. "
                            + "Proverite format.");
        }
        return content.substring(open + 1, close);
    }

    // Splits a JSON array block into individual object tokens based on '{' and '}'
    private ArrayList<String> extractObjects(String block) {
        ArrayList<String> objects = new ArrayList<>();
        int i = 0;
        while (true) {
            int open = block.indexOf('{', i);
            if (open < 0) break;
            int close = block.indexOf('}', open);
            if (close < 0) break;
            objects.add(block.substring(open + 1, close));
            i = close + 1;
        }
        return objects;
    }

    // Finds a string value in a JSON object by matching quotes around the value
    private String extractString(String obj, String key) throws FileFormatException {
        String marker = "\"" + key + "\"";
        int keyPos = obj.indexOf(marker);
        if (keyPos < 0) {
            throw new FileFormatException(
                    "JSON objekat ne sadrži polje \"" + key + "\". Proverite format.");
        }
        int colon = obj.indexOf(':', keyPos);
        int firstQuote = obj.indexOf('"', colon);
        int secondQuote = obj.indexOf('"', firstQuote + 1);
        if (firstQuote < 0 || secondQuote < 0) {
            throw new FileFormatException(
                    "Vrednost polja \"" + key + "\" nije ispravan tekst u JSON-u. Proverite format.");
        }
        return obj.substring(firstQuote + 1, secondQuote);
    }


    private int extractInt(String obj, String key) throws FileFormatException {
        String marker = "\"" + key + "\"";
        int keyPos = obj.indexOf(marker);
        if (keyPos < 0) {
            throw new FileFormatException(
                    "JSON objekat ne sadrži polje \"" + key + "\". Proverite format.");
        }
        int colon = obj.indexOf(':', keyPos);


        int end = obj.indexOf(',', colon);
        if (end < 0) end = obj.length();

        String value = obj.substring(colon + 1, end).trim();
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new FileFormatException(
                    "Polje \"" + key + "\" mora biti ceo broj u JSON-u. Pronađeno: \"" + value + "\".");
        }
    }
}