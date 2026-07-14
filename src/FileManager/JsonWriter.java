package FileManager;

import model.Airport;
import model.Flight;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;


public class JsonWriter {

    public void write(String path, List<Airport> airports, List<Flight> flights)
            throws FileFormatException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            writer.write("{");
            writer.newLine();

            // airports
            writer.write("  \"airports\":[");
            writer.newLine();
            for (int i = 0; i < airports.size(); i++) {
                Airport a = airports.get(i);
                String comma = (i < airports.size() - 1) ? "," : "";
                writer.write("    {\"code\":\"" + a.getCode() + "\",\"name\":\"" + a.getName()
                        + "\",\"x\":" + a.getX() + ",\"y\":" + a.getY() + "}" + comma);
                writer.newLine();
            }
            writer.write("  ],");
            writer.newLine();

            // flights
            writer.write("  \"flights\":[");
            writer.newLine();
            for (int i = 0; i < flights.size(); i++) {
                Flight f = flights.get(i);
                String comma = (i < flights.size() - 1) ? "," : "";
                writer.write("    {\"from\":\"" + f.getFrom().getCode() + "\",\"to\":\""
                        + f.getTo().getCode() + "\",\"departure\":\"" + f.getDeparture()
                        + "\",\"duration\":" + f.getDurationMinutes() + "}" + comma);
                writer.newLine();
            }
            writer.write("  ]");
            writer.newLine();

            writer.write("}");
            writer.newLine();

        } catch (IOException e) {
            throw new FileFormatException(
                    "Ne mogu da upišem u fajl: \"" + path + "\". "
                            + "Proverite da li imate dozvolu za pisanje u tu lokaciju.");
        }
    }
}