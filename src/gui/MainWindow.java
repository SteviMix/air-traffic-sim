package gui;

import model.Airport;
import model.Flight;

import FileManager.LoadedData;
import FileManager.FileFormatException;

import util.InactivityTimer;

import simulation.Plane;
import simulation.SimulationEngine;

import java.awt.AWTEvent;
import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Menu;
import java.awt.MenuBar;
import java.awt.MenuItem;
import java.awt.Panel;
import java.awt.Toolkit;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.Comparator;

// Main frame acting as the centralized controller and coordinator for data, UI, and simulation
public class MainWindow extends Frame implements AppController, SimulationEngine.SimulationListener {

    // Original data
    private final ArrayList<Airport> airports = new ArrayList<>();
    private final ArrayList<Flight> flights = new ArrayList<>();

    //Panels and helper classes
    private final AirportListPanel airportListPanel = new AirportListPanel(this);
    private final FlightListPanel flightListPanel = new FlightListPanel();
    private final AirportFormPanel airportFormPanel = new AirportFormPanel(this);
    private final FlightFormPanel flightFormPanel = new FlightFormPanel(this);
    private final MapCanvas mapCanvas = new MapCanvas(this);
    private final SimulationPanel simulationPanel = new SimulationPanel(this);
    private final SimulationEngine engine = new SimulationEngine(this);
    private final FileController fileController = new FileController(this);


    private InactivityTimer timer;

    public MainWindow() {
        super("Simulacija avionskog saobraćaja");

        buildLayout();
        enableClosing();

        setSize(1150, 800);
        setLocationRelativeTo(null);

        setupInactivityTimer();
    }


    // Assembles components
    private void buildLayout() {
        setLayout(new BorderLayout(10, 10));
        buildMenuBar();


        Panel lists = new Panel(new GridLayout(2, 1, 5, 5));
        lists.add(airportListPanel);
        lists.add(flightListPanel);
        add(lists, BorderLayout.WEST);


        add(simulationPanel, BorderLayout.NORTH);


        add(mapCanvas, BorderLayout.CENTER);


        Panel forms = new Panel(new GridLayout(1, 2, 10, 10));
        forms.add(airportFormPanel);
        forms.add(flightFormPanel);
        add(forms, BorderLayout.SOUTH);
    }

    // Assembles menubar
    private void buildMenuBar() {
        MenuBar menuBar = new MenuBar();
        Menu fileMenu = new Menu("File");

        Menu csvMenu = new Menu("CSV");
        MenuItem csvLoad = new MenuItem("Load");
        MenuItem csvSave = new MenuItem("Save");
        csvLoad.addActionListener(e -> loadFromFile("csv"));
        csvSave.addActionListener(e -> saveToFile("csv"));
        csvMenu.add(csvLoad);
        csvMenu.add(csvSave);

        Menu jsonMenu = new Menu("JSON");
        MenuItem jsonLoad = new MenuItem("Load");
        MenuItem jsonSave = new MenuItem("Save");
        jsonLoad.addActionListener(e -> loadFromFile("json"));
        jsonSave.addActionListener(e -> saveToFile("json"));
        jsonMenu.add(jsonLoad);
        jsonMenu.add(jsonSave);

        fileMenu.add(csvMenu);
        fileMenu.add(jsonMenu);
        menuBar.add(fileMenu);
        setMenuBar(menuBar);
    }

    private void enableClosing() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                dispose();
                System.exit(0);
            }
        });
    }

    private void setupInactivityTimer() {
        timer = new InactivityTimer(this);
        timer.start();


        Toolkit.getDefaultToolkit().addAWTEventListener(
                event -> {
                    if (timer.isWarningActive() || timer.isPaused()) {
                        return;
                    }
                    if (event instanceof java.awt.event.MouseEvent) {
                        if (event.getID() == java.awt.event.MouseEvent.MOUSE_PRESSED) {
                            timer.reset();
                        }
                    } else {
                        timer.reset();
                    }
                },
                AWTEvent.MOUSE_EVENT_MASK
                        | AWTEvent.KEY_EVENT_MASK
                        | AWTEvent.ACTION_EVENT_MASK
        );
    }


    private boolean blockedBySimulation() {
        if (engine.isRunning() || engine.getCurrentMinutes() > 0) {
            showError("Simulacija je u toku. Resetujte je pre izmene podataka.");
            return true;
        }
        return false;
    }

    // Callback responding to new Airport creations
    @Override
    public void onAirportAdded(Airport airport) {
        if (blockedBySimulation()) {
            return;
        }

        if (airports.contains(airport)) {
            showError("Aerodrom sa kodom " + airport.getCode() + " već postoji.");
            return;
        }
        airports.add(airport);
        airports.sort(Comparator.comparing(Airport::getCode));
        refreshAll();
    }

    // Callback responding to new Flight creations
    @Override
    public void onFlightAdded(Flight flight) {
        if (blockedBySimulation()) {
            return;
        }
        flights.add(flight);
        flights.sort(Comparator.comparingInt(Flight::getDepartureInMinutes));
        flightListPanel.refresh(flights);
    }

    // Displays error alerts
    @Override
    public void showError(String message) {
        Dialogs.showError(this, message);
    }

    @Override
    public int getAirportCount() {
        return airports.size();
    }

    @Override
    public Airport findAirportByCode(String code) {
        for (Airport a : airports) {
            if (a.getCode().equals(code)) {
                return a;
            }
        }
        return null;
    }


    // Toggles timeout tracking to prevent lockouts while user is interacting with map nodes
    @Override
    public void onAirportSelectionChanged(Airport selected) {
        if (timer == null) {
            return;
        }
        if (selected != null) {
            timer.pause();
        } else {
            timer.resume();
        }
    }



    // Simulation Engine Listener implementation handling execution initialization
    @Override
    public void onSimulationStart() {
        if (flights.isEmpty()) {
            showError("Nema letova za simulaciju. Unesite ili učitajte letove.");
            return;
        }
        if (!engine.isRunning() && engine.getCurrentMinutes() == 0) {
            engine.schedule(flights);
        }
        engine.start();
        if (timer != null) {
            timer.pause();
        }
    }

    // Simulation Engine Listener implementation hook pausing the simulation clock
    @Override
    public void onSimulationPause() {
        engine.pause();
        if (timer != null) {
            timer.resume();
        }
    }

    // Simulation Engine Listener implementation hook resetting clocks back to 0
    @Override
    public void onSimulationReset() {
        engine.reset();
        if (timer != null) {
            timer.resume();
        }
    }


    //update ticks
    @Override
    public void onSimulationUpdated() {
        EventQueue.invokeLater(() -> {
            simulationPanel.setTime(engine.getCurrentTimeString());
            refreshPlanes();
        });
    }


    // Filters moving planes
    private void refreshPlanes() {
        ArrayList<Plane> visible = new ArrayList<>();
        for (Plane p : engine.getPlanes()) {
            boolean fromVisible = airportListPanel.isVisible(p.getFlight().getFrom());
            boolean toVisible = airportListPanel.isVisible(p.getFlight().getTo());
            if (fromVisible && toVisible) {
                visible.add(p);
            }
        }
        mapCanvas.setPlanes(visible);
    }



    private void refreshAll() {
        airportListPanel.refresh(airports);
        flightListPanel.refresh(flights);
        flightFormPanel.setAirports(airports);
        refreshMap();
    }


    private void refreshMap() {
        mapCanvas.setAirports(airportListPanel.filterVisible(airports));
    }


    @Override
    public void onVisibilityChanged() {
        refreshMap();
        refreshPlanes();
    }



    private void loadFromFile(String type) {
        if (blockedBySimulation()) {
            return;
        }

        LoadedData data;
        try {
            data = fileController.load(type);
        } catch (FileFormatException ex) {
            showError(ex.getMessage());
            return;
        }
        if (data == null) {
            return;
        }


        airports.clear();
        flights.clear();
        airports.addAll(data.getAirports());
        flights.addAll(data.getFlights());

        airports.sort(Comparator.comparing(Airport::getCode));
        flights.sort(Comparator.comparingInt(Flight::getDepartureInMinutes));

        refreshAll();
    }

    private void saveToFile(String type) {
        try {
            fileController.save(type, airports, flights);
        } catch (FileFormatException ex) {
            showError(ex.getMessage());
        }
    }

    public static void main(String[] args) {
        MainWindow window = new MainWindow();
        window.setVisible(true);
    }
}