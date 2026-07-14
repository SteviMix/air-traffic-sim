package FileManager;

import model.Airport;
import model.Flight;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;


public class CSVWriter {

    public void write(String path, List<Airport> airports, List<Flight> flights)
            throws FileFormatException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {

            writer.write("# AIRPORTS");
            writer.newLine();
            writer.write("CODE,NAME,X,Y");
            writer.newLine();

            // Iterate through the airport list and write each airport as a CSV line
            for (Airport a : airports) {
                writer.write(a.getCode() + "," + a.getName() + "," + a.getX() + "," + a.getY());
                writer.newLine();
            }

            writer.write("# FLIGHTS");
            writer.newLine();
            writer.write("FROM,TO,DEPARTURE,DURATION");
            writer.newLine();

            // Iterate through the flight list and write each flight as a CSV line
            for (Flight f : flights) {
                writer.write(f.getFrom().getCode() + "," + f.getTo().getCode() + ","
                        + f.getDeparture() + "," + f.getDurationMinutes());
                writer.newLine();
            }

        } catch (IOException e) {
            throw new FileFormatException(
                    "Ne mogu da upišem u fajl: \"" + path + "\". "
                            + "Proverite da li imate dozvolu za pisanje u tu lokaciju.");
        }
    }
}