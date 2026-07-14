package gui;

import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Dialog;
import java.awt.Frame;
import java.awt.Label;
import java.awt.Panel;

// Static class for Errors Dialog
public final class Dialogs {

    private Dialogs() { }


    public static void showError(Frame owner, String message) {
        final Dialog dialog = new Dialog(owner, "Greška", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.add(new Label(message), BorderLayout.CENTER);

        Button ok = new Button("U redu");
        ok.addActionListener(e -> dialog.dispose());
        Panel bottom = new Panel();
        bottom.add(ok);
        dialog.add(bottom, BorderLayout.SOUTH);

        dialog.setSize(420, 140);
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }
}