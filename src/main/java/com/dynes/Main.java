
package com.dynes;

import com.dynes.gui.DynesApp;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            DynesApp app = new DynesApp();

            app.setVisible(true);

        });
    }
}
