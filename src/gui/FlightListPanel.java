package gui;

import model.Flight;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Label;
import java.awt.List;
import java.awt.Panel;


public class FlightListPanel extends Panel {

    private final List flightList = new List();

    public FlightListPanel() {
        setLayout(new BorderLayout(5, 5));
        add(new Label("Letovi:"), BorderLayout.NORTH);
        add(flightList, BorderLayout.CENTER);
    }


    @Override
    public Dimension getPreferredSize() {
        return new Dimension(300, 200);
    }

    // Synchronizes the UI list component with the current collection of flights
    public void refresh(java.util.List<Flight> flights) {
        flightList.removeAll();
        for (Flight f : flights) {
            flightList.add(f.toString());
        }
    }
}