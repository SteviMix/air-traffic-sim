package gui;

import model.Airport;
import simulation.Plane;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;


public class MapCanvas extends Canvas {

    // Visual rendering constants
    private static final int SQUARE_SIZE = 12;
    private static final int MARGIN = 20;
    private static final int BLINK_MS = 500;
    private static final int PLANE_RADIUS = 5;

    private final AppController controller;

    // Local collections storing snapshots
    private ArrayList<Airport> airports = new ArrayList<>();
    private ArrayList<Plane> planes = new ArrayList<>();


    private Airport selected;
    private boolean blinkOn;

    public MapCanvas(AppController controller) {
        this.controller = controller;
        setBackground(Color.WHITE);

        addMouseListener(new ClickListener());
        startBlinking();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(600, 400);
    }

    // update of the airports dataset
    public void setAirports(java.util.List<Airport> airports) {
        synchronized (this) {
            this.airports = new ArrayList<>(airports);
            if (selected != null && !this.airports.contains(selected)) {
                selected = null;
                controller.onAirportSelectionChanged(null);
            }
        }
        repaint();
    }

    //update of the plane positions dataset
    public void setPlanes(java.util.List<Plane> planes) {
        synchronized (this) {
            this.planes = new ArrayList<>(planes);
        }
        repaint();
    }




    private int toScreenX(int x) {
        return toScreenX((double) x);
    }


    private int toScreenY(int y) {
        return toScreenY((double) y);
    }


    private int toScreenX(double x) {
        int usableWidth = getWidth() - 2 * MARGIN;
        double normalized = (x - Airport.X_MIN) / (Airport.X_MAX - Airport.X_MIN);
        return MARGIN + (int) (normalized * usableWidth);
    }

    private int toScreenY(double y) {
        int usableHeight = getHeight() - 2 * MARGIN;
        double normalized = (y - Airport.Y_MIN) / (Airport.Y_MAX - Airport.Y_MIN);
        return MARGIN + (int) ((1 - normalized) * usableHeight);
    }



    @Override
    public void paint(Graphics g) {

        ArrayList<Airport> snapshot;
        ArrayList<Plane> planeSnapshot;
        Airport sel;
        boolean blink;
        synchronized (this) {
            snapshot = new ArrayList<>(airports);
            planeSnapshot = new ArrayList<>(planes);
            sel = selected;
            blink = blinkOn;
        }

        // Draw each individual airport as a rectangle
        for (Airport a : snapshot) {
            int screenX = toScreenX(a.getX());
            int screenY = toScreenY(a.getY());


            boolean isSelected = a.equals(sel);
            if (isSelected && blink) {
                g.setColor(Color.RED);
            } else {
                g.setColor(Color.GRAY);
            }


            g.fillRect(screenX - SQUARE_SIZE / 2, screenY - SQUARE_SIZE / 2,
                    SQUARE_SIZE, SQUARE_SIZE);

            g.setColor(Color.BLACK);
            g.drawString(a.getCode(), screenX + SQUARE_SIZE, screenY + 4);
        }


        // Render blue circle tokens representing any active flight planes
        g.setColor(Color.BLUE);
        for (Plane p : planeSnapshot) {
            if (p.getState() != Plane.State.FLYING) {
                continue;  // ne crtamo one koji čekaju ili su sleteli
            }
            int px = toScreenX(p.getCurrentX());
            int py = toScreenY(p.getCurrentY());
            g.fillOval(px - PLANE_RADIUS, py - PLANE_RADIUS,
                    PLANE_RADIUS * 2, PLANE_RADIUS * 2);
        }
    }



    private void startBlinking() {
        Thread blinker = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(BLINK_MS);
                } catch (InterruptedException e) {
                    return;
                }
                boolean needsRepaint;
                synchronized (this) {
                    if (selected == null) {
                        blinkOn = false;
                        needsRepaint = false;
                    } else {
                        blinkOn = !blinkOn;
                        needsRepaint = true;
                    }
                }
                if (needsRepaint) {
                    repaint();
                }
            }
        });
        blinker.setDaemon(true);
        blinker.start();
    }




    private Airport findAirportAt(int clickX, int clickY) {
        int half = SQUARE_SIZE / 2;
        for (Airport a : airports) {
            int screenX = toScreenX(a.getX());
            int screenY = toScreenY(a.getY());
            if (clickX >= screenX - half && clickX <= screenX + half
                    && clickY >= screenY - half && clickY <= screenY + half) {
                return a;
            }
        }
        return null;
    }

    //processing raw window mouse interactions
    private class ClickListener extends MouseAdapter {
        @Override
        public void mousePressed(MouseEvent e) {
            if (e.getButton() != MouseEvent.BUTTON1) {
                return;
            }

            Airport clicked;
            Airport newSelection;
            synchronized (MapCanvas.this) {
                clicked = findAirportAt(e.getX(), e.getY());

                if (clicked == null) {
                    return;
                }

                if (clicked.equals(selected)) {
                    selected = null;
                    blinkOn = false;
                } else {
                    selected = clicked;
                    blinkOn = true;
                }
                newSelection = selected;
            }

            controller.onAirportSelectionChanged(newSelection);
            repaint();
        }
    }
}