package com.poli.estudiantes;

import javax.swing.*;
import java.io.IOException;

public class Main {
    private static final String RUTA_CREDENCIALES = "credenciales.json";

    public static void main(String[] args) {
        FirestoreManager fm = new FirestoreManager();
        try {
            fm.inicializar(RUTA_CREDENCIALES);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                "No se pudo conectar con Firestore.\nVerifique credenciales.json",
                "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        SwingUtilities.invokeLater(() -> new AppGUI(fm).setVisible(true));
    }
}
