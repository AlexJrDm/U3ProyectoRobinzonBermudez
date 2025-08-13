/**
 * Clase principal que inicia la aplicación
 */
package main;
import vista.LoginFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Ejecutar en Event Dispatch Thread para seguridad de Swing
        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame();
            login.setVisible(true);
        });
    }
}