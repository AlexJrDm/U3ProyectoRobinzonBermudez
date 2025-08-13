/**
 * Ventana de login con diseño moderno y conexión MongoDB
 */
package vista;
import db.MongoDBConnection;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private JTextField campoUsuario;
    private JPasswordField campoPassword;

    public LoginFrame() {
        setTitle("Iniciar Sesión - Inventario");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(410, 280);
        setLocationRelativeTo(null);
        setResizable(false);

        // Verificar conexión MongoDB al inicio
        if (MongoDBConnection.get().db() == null) {
            JOptionPane.showMessageDialog(this, "Error: No se pudo conectar a la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // Panel con gradiente de fondo
        JPanel panelFondo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(86, 204, 242);
                Color color2 = new Color(47, 128, 237);
                GradientPaint grad = new GradientPaint(0,0, color1, getWidth(), getHeight(), color2);
                g2d.setPaint(grad);
                g2d.fillRect(0,0, getWidth(), getHeight());
            }
        };
        panelFondo.setLayout(new BorderLayout());

        // Configuración de campos con estilo
        JPanel panelCampos = new JPanel();
        panelCampos.setOpaque(false);
        panelCampos.setLayout(new GridBagLayout());
        panelCampos.setBorder(BorderFactory.createEmptyBorder(30, 30, 10, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,8,10,8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Componentes UI
        JLabel lblTitulo = new JLabel("INICIAR SESIÓN");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(30,30,30));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panelCampos.add(lblTitulo, gbc);

        // Campos de entrada estilizados
        gbc.gridwidth = 1; gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lblUsuario = new JLabel("Usuario:");
        lblUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblUsuario.setForeground(new Color(30,30,30));
        panelCampos.add(lblUsuario, gbc);

        gbc.gridx = 1;
        campoUsuario = new JTextField(18);
        campoUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        campoUsuario.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(47,128,237), 2, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        panelCampos.add(campoUsuario, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblPass = new JLabel("Contraseña:");
        lblPass.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblPass.setForeground(new Color(30,30,30));
        panelCampos.add(lblPass, gbc);

        gbc.gridx = 1;
        campoPassword = new JPasswordField(18);
        campoPassword.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        campoPassword.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(47,128,237), 2, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        panelCampos.add(campoPassword, gbc);

        // Botones con estilo
        JPanel panelBotones = new JPanel();
        panelBotones.setOpaque(false);
        panelBotones.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 10));
        
        JButton btnLogin = new JButton("Iniciar Sesión");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnLogin.setBackground(new Color(47,128,237));
        btnLogin.setForeground(Color.black);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorder(BorderFactory.createLineBorder(new Color(47,128,237), 2, true));
        btnLogin.addActionListener(e -> login());

        JButton btnRegistrar = new JButton("Registrar Usuario");
        btnRegistrar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnRegistrar.setBackground(new Color(86,204,242));
        btnRegistrar.setForeground(new Color(30,30,30));
        btnRegistrar.setFocusPainted(false);
        btnRegistrar.setBorder(BorderFactory.createLineBorder(new Color(86,204,242), 2, true));
        btnRegistrar.addActionListener(e -> abrirRegistro());

        panelBotones.add(btnLogin);
        panelBotones.add(btnRegistrar);

        panelFondo.add(panelCampos, BorderLayout.CENTER);
        panelFondo.add(panelBotones, BorderLayout.SOUTH);
        setContentPane(panelFondo);
    }

    /**
     * Validación de credenciales contra MongoDB
     */
    private void login() {
        String user = campoUsuario.getText().trim();
        String pass = new String(campoPassword.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            mensaje("Ingrese usuario y contraseña.", false);
            return;
        }
        
        MongoCollection<Document> col = MongoDBConnection.get().db().getCollection("usuarios");
        Document doc = col.find(new Document("username", user)).first();
        if (doc != null && doc.getString("passwordHash").equals(pass)) {
            this.dispose();
            VentanaInventario vi = new VentanaInventario(user);
            vi.setVisible(true);
        } else {
            mensaje("Usuario o contraseña incorrectos.", false);
        }
    }

    private void abrirRegistro() {
        RegistroUsuarioFrame reg = new RegistroUsuarioFrame(this);
        reg.setVisible(true);
    }

    public void mensaje(String msg, boolean exito) {
        JOptionPane.showMessageDialog(this, msg, (exito ? "Éxito" : "Error"), 
            exito ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }
}