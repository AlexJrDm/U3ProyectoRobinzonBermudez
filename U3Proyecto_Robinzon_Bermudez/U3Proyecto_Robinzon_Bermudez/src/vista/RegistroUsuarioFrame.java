/**
 * Ventana de registro de nuevos usuarios
 */
package vista;
import db.MongoDBConnection;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import javax.swing.*;
import java.awt.*;

public class RegistroUsuarioFrame extends JDialog {
    private JTextField campoUsuario;
    private JPasswordField campoPass, campoPass2;

    public RegistroUsuarioFrame(JFrame parent) {
        super(parent, "Registrar Nuevo Usuario", true);
        setSize(400, 300);
        setLocationRelativeTo(parent);
        setResizable(false);

        // Verificar conexión MongoDB
        if (MongoDBConnection.get().db() == null) {
            JOptionPane.showMessageDialog(this, "Error: No se pudo conectar a la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // Panel con gradiente diferente
        JPanel fondo = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint grad = new GradientPaint(0,0, new Color(238,174,202), 
                    getWidth(), getHeight(), new Color(148,187,233));
                g2d.setPaint(grad);
                g2d.fillRect(0,0, getWidth(), getHeight());
            }
        };

        // Configuración de campos
        JPanel campos = new JPanel(new GridBagLayout());
        campos.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12,10,12,10);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel lblTitulo = new JLabel("REGISTRO DE USUARIO");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(new Color(47, 72, 88));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        campos.add(lblTitulo, gbc);

        gbc.gridwidth = 1;

        // Campos de entrada
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lblUsuario = new JLabel("Usuario:");
        lblUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        campos.add(lblUsuario, gbc);

        gbc.gridx = 1;
        campoUsuario = new JTextField(16);
        campoUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        campoUsuario.setBorder(BorderFactory.createLineBorder(new Color(148,187,233), 2, true));
        campos.add(campoUsuario, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblPass = new JLabel("Contraseña:");
        lblPass.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        campos.add(lblPass, gbc);

        gbc.gridx = 1;
        campoPass = new JPasswordField(16);
        campoPass.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        campoPass.setBorder(BorderFactory.createLineBorder(new Color(148,187,233), 2, true));
        campos.add(campoPass, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        JLabel lblPass2 = new JLabel("Repetir contraseña:");
        lblPass2.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        campos.add(lblPass2, gbc);

        gbc.gridx = 1;
        campoPass2 = new JPasswordField(16);
        campoPass2.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        campoPass2.setBorder(BorderFactory.createLineBorder(new Color(148,187,233), 2, true));
        campos.add(campoPass2, gbc);

        // Botón de registro
        JPanel botones = new JPanel();
        botones.setOpaque(false);
        JButton btnReg = new JButton("Registrar");
        btnReg.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnReg.setBackground(new Color(238,174,202));
        btnReg.setForeground(new Color(47, 72, 88));
        btnReg.setFocusPainted(false);
        btnReg.setBorder(BorderFactory.createLineBorder(new Color(148,187,233), 2, true));
        btnReg.addActionListener(e -> registrarUsuario());
        botones.add(btnReg);

        fondo.add(campos, BorderLayout.CENTER);
        fondo.add(botones, BorderLayout.SOUTH);
        setContentPane(fondo);
    }

    /**
     * Registra nuevo usuario validando campos y duplicados
     */
    private void registrarUsuario() {
        String user = campoUsuario.getText().trim();
        String pass = new String(campoPass.getPassword());
        String pass2 = new String(campoPass2.getPassword());

        // Validaciones básicas
        if (user.isEmpty() || pass.isEmpty() || pass2.isEmpty()) {
            mensaje("Complete todos los campos.", false);
            return;
        }
        if (!pass.equals(pass2)) {
            mensaje("Las contraseñas no coinciden.", false);
            return;
        }
        
        // Verificar si usuario ya existe
        MongoCollection<Document> col = MongoDBConnection.get().db().getCollection("usuarios");
        Document existente = col.find(new Document("username", user)).first();
        if (existente != null) {
            mensaje("El usuario ya existe.", false);
            return;
        }
        
        // Insertar nuevo usuario
        col.insertOne(new Document("username", user).append("passwordHash", pass));
        mensaje("Usuario registrado exitosamente.", true);
        dispose();
    }

    private void mensaje(String msg, boolean exito) {
        JOptionPane.showMessageDialog(this, msg, (exito ? "Éxito" : "Error"), 
            exito ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }
}