package util;

import java.awt.Button;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.EventQueue;
import java.awt.Frame;
import java.awt.Label;
import java.awt.Panel;


public class InactivityTimer {

    // Time limits configuration
    private static final int TIMEOUT = 60;
    private static final int WARNING = 5;

    private final Frame owner;
    private int secondsLeft;
    private boolean running;
    private boolean paused;
    private boolean warningShown;
    private Dialog warningDialog;
    private Label countdownLabel;

    public InactivityTimer(Frame owner) {
        this.owner = owner;
        this.secondsLeft = TIMEOUT;
    }

    public void start() {
        running = true;
        Thread thread = new Thread(this::run);
        thread.setDaemon(true);
        thread.start();
    }

    public synchronized void reset() {
        secondsLeft = TIMEOUT;
        warningShown = false;
        EventQueue.invokeLater(this::closeWarningDialog);
    }

    public synchronized boolean isWarningActive() {
        return warningShown;
    }

    public synchronized void pause() {
        paused = true;
    }

    public synchronized void resume() {
        paused = false;
        secondsLeft = TIMEOUT;
    }

    public synchronized boolean isPaused() {
        return paused;
    }

    private void run() {
        while (running) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                return;
            }

            synchronized (this) {
                if (paused) {
                    continue;
                }

                secondsLeft--;

                if (secondsLeft <= 0) {
                    System.exit(0);
                } else if (secondsLeft <= WARNING && !warningShown) {
                    warningShown = true;
                    EventQueue.invokeLater(this::showWarningDialog);
                }
            }
        }
    }


    // Builds and renders a modal pop-up alert
    private void showWarningDialog() {
        warningDialog = new Dialog(owner, "Upozorenje o neaktivnosti", true);
        warningDialog.setLayout(new BorderLayout(10, 10));

        countdownLabel = new Label("", Label.CENTER);
        warningDialog.add(countdownLabel, BorderLayout.CENTER);

        Button continueButton = new Button("Nastavi rad");
        continueButton.addActionListener(e -> reset());

        Panel bottom = new Panel();
        bottom.add(continueButton);
        warningDialog.add(bottom, BorderLayout.SOUTH);

        warningDialog.setSize(380, 130);
        warningDialog.setLocationRelativeTo(owner);


        startCountdownUpdater();

        warningDialog.setVisible(true);
    }


    private void startCountdownUpdater() {
        Thread updater = new Thread(() -> {
            while (true) {
                int secs;
                boolean active;
                synchronized (this) {
                    secs = secondsLeft;
                    active = warningShown;
                }
                if (!active) {
                    return;
                }
                final int show = secs;
                EventQueue.invokeLater(() -> {
                    if (countdownLabel != null) {
                        countdownLabel.setText("Aplikacija se zatvara za " + show + " s zbog neaktivnosti.");
                    }
                });
                try {
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                    return;
                }
            }
        });
        updater.setDaemon(true);
        updater.start();
    }


    private void closeWarningDialog() {
        if (warningDialog != null) {
            warningDialog.dispose();
            warningDialog = null;
            countdownLabel = null;
        }
    }
}