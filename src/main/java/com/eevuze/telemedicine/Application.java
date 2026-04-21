package com.eevuze.telemedicine;

import com.eevuze.telemedicine.dao.DatabaseManager;
import com.eevuze.telemedicine.view.LoginFrame;

import javax.swing.SwingUtilities;

public class Application {
    public static void main(String[] args) {
        DatabaseManager.initializeSchema();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
