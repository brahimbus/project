package com.binairo;

import com.binairo.ui.FenetrePrincipale;
import javax.swing.SwingUtilities;

/**
 * Point d'entrée de l'application.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new FenetrePrincipale().setVisible(true);
        });
    }
}
