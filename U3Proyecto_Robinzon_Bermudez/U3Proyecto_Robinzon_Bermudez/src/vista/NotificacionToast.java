/**
 * Notificación toast no intrusiva que se auto-oculta
 */
package vista;
import javax.swing.*;
import java.awt.*;

public class NotificacionToast extends JWindow {
    public NotificacionToast(JFrame parent, String mensaje, Color color) {
        super(parent);
        JLabel label = new JLabel(mensaje, SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(color);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Segoe UI", Font.BOLD, 15));
        label.setBorder(BorderFactory.createEmptyBorder(12, 40, 12, 40));
        add(label);
        pack();
        setLocationRelativeTo(parent);
        setAlwaysOnTop(true);
        
        // Auto-ocultar después de 1.6 segundos
        new Timer(1600, e -> dispose()).start();
        setVisible(true);
    }
}