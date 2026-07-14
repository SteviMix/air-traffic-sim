package gui;

import model.Airport;

import java.awt.BorderLayout;
import java.awt.Checkbox;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Label;
import java.awt.Panel;
import java.awt.ScrollPane;
import java.util.ArrayList;
import java.util.HashSet;

//Airport list with checkbox for each row
public class AirportListPanel extends Panel {

    private final AppController controller;

    private final ScrollPane scrollPane = new ScrollPane();
    private final Panel rowsPanel = new Panel();

    // Set of airport codes that are currently checked
    private final HashSet<String> visibleCodes = new HashSet<>();

    // Tracks all unique airport codes
    private final HashSet<String> knownCodes = new HashSet<>();

    public AirportListPanel(AppController controller) {
        this.controller = controller;

        setLayout(new BorderLayout(5, 5));
        add(new Label("Aerodromi:"), BorderLayout.NORTH);

        scrollPane.setBackground(Color.WHITE);
        rowsPanel.setBackground(Color.WHITE);

        scrollPane.add(rowsPanel);
        add(scrollPane, BorderLayout.CENTER);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(320, 260);
    }


    // Rebuilds the UI list of airports dynamically
    public void refresh(java.util.List<Airport> airports) {

        for (Airport a : airports) {
            if (!knownCodes.contains(a.getCode())) {
                knownCodes.add(a.getCode());
                visibleCodes.add(a.getCode());
            }
        }

        rowsPanel.removeAll();
        rowsPanel.setLayout(new GridLayout(Math.max(airports.size(), 1), 1, 0, 2));

        for (Airport a : airports) {
            rowsPanel.add(buildRow(a));
        }

        rowsPanel.validate();
        scrollPane.validate();
    }


    // Helper to assemble a single list row: [Checkbox] [Airport Text Info]
    private Panel buildRow(Airport airport) {
        Panel row = new Panel(new BorderLayout(5, 0));
        row.setBackground(Color.WHITE);

        Checkbox box = new Checkbox("", isVisible(airport));
        box.setBackground(Color.WHITE);
        box.addItemListener(e -> {
            if (box.getState()) {
                visibleCodes.add(airport.getCode());
            } else {
                visibleCodes.remove(airport.getCode());
            }
            controller.onVisibilityChanged();  // koordinator osvežava mapu
        });


        Label info = new Label(airport.getCode() + " - " + airport.getName()
                + " (" + airport.getX() + ", " + airport.getY() + ")");
        info.setBackground(Color.WHITE);

        row.add(box, BorderLayout.WEST);
        row.add(info, BorderLayout.CENTER);
        return row;
    }


    public boolean isVisible(Airport airport) {
        return visibleCodes.contains(airport.getCode());
    }


    public ArrayList<Airport> filterVisible(java.util.List<Airport> airports) {
        ArrayList<Airport> visible = new ArrayList<>();
        for (Airport a : airports) {
            if (isVisible(a)) {
                visible.add(a);
            }
        }
        return visible;
    }
}