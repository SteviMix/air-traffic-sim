package gui;

import model.Airport;
import model.Flight;

// Interface that panels can interact with
public interface AppController {

    // Methods for gui
    void onAirportAdded(Airport airport);


    void onFlightAdded(Flight flight);


    void showError(String message);


    int getAirportCount();


    Airport findAirportByCode(String code);


    void onAirportSelectionChanged(Airport selected);


    void onVisibilityChanged();

    //Simulation methods
    void onSimulationStart();

    void onSimulationPause();

    void onSimulationReset();
}