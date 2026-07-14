package FileManager;

import model.Airport;
import model.Flight;

import java.util.ArrayList;

public class LoadedData {

    private final ArrayList<Airport> airports;
    private final ArrayList<Flight> flights;

    public LoadedData(ArrayList<Airport> airports, ArrayList<Flight> flights) {
        this.airports = airports;
        this.flights = flights;
    }

    public ArrayList<Airport> getAirports() {
        return airports;
    }

    public ArrayList<Flight> getFlights() {
        return flights;
    }
}