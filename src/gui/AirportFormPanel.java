package gui;

import model.Airport;
import model.InvalidAirportException;

import java.awt.Button;
import java.awt.GridLayout;
import java.awt.Label;
import java.awt.Panel;
import java.awt.TextField;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;


public class AirportFormPanel extends Panel {

    private final AppController controller;

    // Text fields for user input
    private final TextField nameField = new TextField(12);
    private final TextField codeField = new TextField(4);
    private final TextField xField = new TextField(5);
    private final TextField yField = new TextField(5);


    public AirportFormPanel(AppController controller) {
        this.controller = controller;
        buildLayout();
    }

    // Configures the panel layout and adds UI components
    private void buildLayout() {
        setLayout(new GridLayout(5, 2, 5, 5));

        add(new Label("Naziv:"));
        add(nameField);
        add(new Label("Kod (3 velika slova):"));
        add(codeField);
        add(new Label("X (-180 do 180):"));
        add(xField);
        add(new Label("Y (-90 do 90):"));
        add(yField);

        Button addButton = new Button("Dodaj aerodrom");
        addButton.addActionListener(new AddListener());
        add(addButton);
    }

    private void clearForm() {
        nameField.setText("");
        codeField.setText("");
        xField.setText("");
        yField.setText("");
    }

    // Inner class handling the "Add Airport" button click event
    private class AddListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String name = nameField.getText();
            String code = codeField.getText();

            int x, y;
            try {
                x = Integer.parseInt(xField.getText().trim());
            } catch (NumberFormatException ex) {
                controller.showError("X mora biti ceo broj. Uneto: \"" + xField.getText() + "\".");
                return;
            }
            try {
                y = Integer.parseInt(yField.getText().trim());
            } catch (NumberFormatException ex) {
                controller.showError("Y mora biti ceo broj. Uneto: \"" + yField.getText() + "\".");
                return;
            }

            Airport airport;
            try {
                airport = new Airport(name, code, x, y);
            } catch (InvalidAirportException ex) {
                controller.showError(ex.getMessage());
                return;
            }

            // Notify controller
            controller.onAirportAdded(airport);
            clearForm();
        }
    }
}