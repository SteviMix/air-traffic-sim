package gui;

import model.Airport;
import model.Flight;

import FileManager.CSVReader;
import FileManager.CSVWriter;
import FileManager.JsonReader;
import FileManager.JsonWriter;
import FileManager.LoadedData;
import FileManager.FileFormatException;

import java.awt.FileDialog;
import java.awt.Frame;
import java.util.List;


public class FileController {

    private final Frame owner;

    public FileController(Frame owner) {
        this.owner = owner;
    }

    // Opens file picker dialog to read and parse data from a file
    public LoadedData load(String type) throws FileFormatException {
        FileDialog dialog = new FileDialog(owner, "Učitaj " + type.toUpperCase(), FileDialog.LOAD);
        dialog.setVisible(true);

        String fileName = dialog.getFile();
        String dir = dialog.getDirectory();
        if (fileName == null) {
            return null;
        }
        String path = dir + fileName;

        if (type.equals("csv")) {
            return new CSVReader().read(path);
        } else {
            return new JsonReader().read(path);
        }
    }

    // Opens file picker dialog to write and export data into a file
    public boolean save(String type, List<Airport> airports, List<Flight> flights)
            throws FileFormatException {
        FileDialog dialog = new FileDialog(owner, "Sačuvaj " + type.toUpperCase(), FileDialog.SAVE);
        dialog.setFile("podaci." + type);
        dialog.setVisible(true);

        String fileName = dialog.getFile();
        String dir = dialog.getDirectory();
        if (fileName == null) {
            return false;
        }
        String path = dir + fileName;

        if (type.equals("csv")) {
            new CSVWriter().write(path, airports, flights);
        } else {
            new JsonWriter().write(path, airports, flights);
        }
        return true;
    }
}