
package com.iStore;

import com.iStore.ui.LoginFrame;

/**
 * Classe principale de l'application iStore.
 * Point d'entrée de l'application qui lance l'interface de connexion.
 */
public class Main {
    /**
     * Méthode principale qui démarre l'application.
     * Lance la fenêtre de connexion (LoginFrame) sur le thread de l'interface graphique Swing.
     *
     *
     */
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> new LoginFrame());
    }
}
