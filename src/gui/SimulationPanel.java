package gui;

import java.awt.Button;
import java.awt.Label;
import java.awt.Panel;


public class SimulationPanel extends Panel {

    private final Label clockLabel = new Label("Vreme: 00:00");

    public SimulationPanel(AppController controller) {


        Button startButton = new Button("Start");
        startButton.addActionListener(e -> controller.onSimulationStart());

        Button pauseButton = new Button("Pauza");
        pauseButton.addActionListener(e -> controller.onSimulationPause());

        Button resetButton = new Button("Reset");
        resetButton.addActionListener(e -> controller.onSimulationReset());

        add(startButton);
        add(pauseButton);
        add(resetButton);
        add(clockLabel);
    }


    public void setTime(String timeText) {
        clockLabel.setText("Vreme: " + timeText);
    }
}