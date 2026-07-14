package gui;

import model.Airport;
import model.Flight;
import model.InvalidFlightException;

import java.awt.Button;
import java.awt.Choice;
import java.awt.GridLayout;
import java.awt.Label;
import java.awt.Panel;
import java.awt.TextField;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// Panel where user can add flights from GUI
public class FlightFormPanel extends Panel {

    private final AppController controller;

    //Choice dropdown components for selecting origin and destination airports
    private final Choice fromChoice = new Choice();
    private final Choice toChoice = new Choice();

    // Text fields for departure time string (HH:MM) and duration
    private final TextField departureField = new TextField(6);
    private final TextField durationField = new TextField(6);

    public FlightFormPanel(AppController controller) {
        this.controller = controller;
        buildLayout();
    }

    // Configures the panel structure
    private void buildLayout() {
        setLayout(new GridLayout(5, 2, 5, 5));

        add(new Label("Polazni aerodrom:"));
        add(fromChoice);
        add(new Label("Dolazni aerodrom:"));
        add(toChoice);
        add(new Label("Vreme poletanja (HH:MM):"));
        add(departureField);
        add(new Label("Trajanje (min):"));
        add(durationField);

        Button addButton = new Button("Dodaj let");
        addButton.addActionListener(new AddListener());
        add(addButton);
        add(new Label(""));
    }

    // Dynamically populates airport codes into dropdown boxes when state updates
    public void setAirports(java.util.List<Airport> airports) {
        String prevFrom = fromChoice.getSelectedItem();
        String prevTo = toChoice.getSelectedItem();

        fromChoice.removeAll();
        toChoice.removeAll();
        for (Airport a : airports) {
            fromChoice.add(a.getCode());
            toChoice.add(a.getCode());
        }

        if (prevFrom != null) selectIfPresent(fromChoice, prevFrom);
        if (prevTo != null) selectIfPresent(toChoice, prevTo);
    }


    // Helper utility that searches dropdown items and re-selects the matching code index
    private void selectIfPresent(Choice choice, String code) {
        for (int i = 0; i < choice.getItemCount(); i++) {
            if (choice.getItem(i).equals(code)) {
                choice.select(i);
                return;
            }
        }
    }

    private void clearForm() {
        departureField.setText("");
        durationField.setText("");
    }

    // Inner class tracking button clicks to create and route a new Flight model object
    private class AddListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (controller.getAirportCount() < 2) {
                controller.showError("Morate uneti bar dva aerodroma pre nego što dodate let.");
                return;
            }

            String fromCode = fromChoice.getSelectedItem();
            String toCode = toChoice.getSelectedItem();

            Airport from = controller.findAirportByCode(fromCode);
            Airport to = controller.findAirportByCode(toCode);

            int duration;
            try {
                duration = Integer.parseInt(durationField.getText().trim());
            } catch (NumberFormatException ex) {
                controller.showError("Trajanje mora biti ceo broj minuta. Uneto: \""
                        + durationField.getText() + "\".");
                return;
            }

            Flight flight;
            try {
                flight = new Flight(from, to, departureField.getText().trim(), duration);
            } catch (InvalidFlightException ex) {
                controller.showError(ex.getMessage());
                return;
            }

            controller.onFlightAdded(flight);
            clearForm();
        }
    }
}