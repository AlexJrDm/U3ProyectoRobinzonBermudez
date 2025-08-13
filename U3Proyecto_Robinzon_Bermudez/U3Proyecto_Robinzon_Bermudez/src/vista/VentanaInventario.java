// ===== VENTANA INVENTARIO CON DISEÑO MODERNO =====

package vista;

import modelo.*;
import db.MongoDBConnection;
import dao.ProductoDAO;
import dao.HistorialDAO;
import algoritmo.*;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;

// JFreeChart imports para gráficas
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

/**
 * VentanaInventario con DISEÑO MODERNO Y ATRACTIVO
 * Paleta de colores profesional, efectos visuales y mejor UX
 */
public class VentanaInventario extends JFrame {
    // PALETA DE COLORES MODERNA - TEMA CLARO
    private static final Color PRIMARY_LIGHT = new Color(248, 250, 252);
    private static final Color PRIMARY_WHITE = new Color(255, 255, 255);
    private static final Color ACCENT_BLUE = new Color(59, 130, 246);
    private static final Color ACCENT_GREEN = new Color(34, 197, 94);
    private static final Color ACCENT_ORANGE = new Color(251, 146, 60);
    private static final Color ACCENT_RED = new Color(239, 68, 68);
    private static final Color ACCENT_PURPLE = new Color(147, 51, 234);
    private static final Color TEXT_PRIMARY = new Color(31, 41, 55);
    private static final Color TEXT_SECONDARY = new Color(107, 114, 128);
    private static final Color SURFACE = new Color(255, 255, 255);
    private static final Color SURFACE_LIGHT = new Color(249, 250, 251);
    private static final Color CARD_BG = new Color(255, 255, 255);
    private static final Color BORDER_COLOR = new Color(229, 231, 235);
    private static final Color BORDER_FOCUS = new Color(59, 130, 246);
    
    // DAOs y modelo
    private final ProductoDAO prodDao;
    private final HistorialDAO hisDao;
    private final String usuario;
    
    private final Inventario inventario = new Inventario();
    
    // Componentes de UI
    private JTextField campoNombre, campoPrecio, campoCantidad, campoCategoria, campoBuscar;
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JLabel lblResumen;
    private JLabel lblTitulo;

    // Para deshacer operaciones
    private Producto productoEliminadoBackup;
    private int productoEliminadoIndexBackup;
    private Producto productoEditadoBackup;
    private int productoEditadoIndexBackup;

    public VentanaInventario(String usuario) {
        this.usuario = usuario;
        this.prodDao = new ProductoDAO(MongoDBConnection.get().db());
        this.hisDao = new HistorialDAO(MongoDBConnection.get().db());

        configurarVentanaPrincipal();
        inicializarComponentes();
        configurarEventos();
        
        // Cargar productos al iniciar
        cargarProductos();
        mostrarProductos();
    }

    private void configurarVentanaPrincipal() {
        setTitle("Sistema de Inventario");
        setSize(1400, 900); // Ventana más grande
        setMinimumSize(new Dimension(1300, 800)); // Mínimo más grande
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        
        // Fondo principal claro
        getContentPane().setBackground(PRIMARY_LIGHT);
        
        // Configurar Look & Feel para elementos nativos
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException | 
                 IllegalAccessException | UnsupportedLookAndFeelException e) {
            // Usar look & feel por defecto si falla
            System.err.println("No se pudo establecer el Look & Feel del sistema: " + e.getMessage());
        }
    }

    private void inicializarComponentes() {
        // Panel principal con degradado claro
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                GradientPaint gradient = new GradientPaint(
                    0, 0, PRIMARY_LIGHT,
                    0, getHeight(), PRIMARY_WHITE
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout(20, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        setContentPane(mainPanel);

        // Título principal con estilo
        lblTitulo = new JLabel("📦 Inventario de " + usuario);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitulo.setForeground(TEXT_PRIMARY);
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Panel superior con tarjetas
        JPanel panelSuperior = crearPanelSuperior();
        
        // Panel central con tabla
        JPanel panelCentral = crearPanelTabla();
        
        // Panel inferior con resumen
        JPanel panelInferior = crearPanelResumen();
        
        mainPanel.add(lblTitulo, BorderLayout.NORTH);
        mainPanel.add(panelSuperior, BorderLayout.NORTH);
        mainPanel.add(panelCentral, BorderLayout.CENTER);
        mainPanel.add(panelInferior, BorderLayout.SOUTH);
    }

    private JPanel crearPanelSuperior() {
        JPanel container = new JPanel();
        container.setOpaque(false);
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        
        // Tarjeta de ingreso de datos
        JPanel tarjetaIngreso = crearTarjeta("➕ Agregar / Editar Producto");
        JPanel panelIngreso = new JPanel(new GridBagLayout());
        panelIngreso.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Campos de entrada con estilo moderno
        gbc.gridx=0; gbc.gridy=0; 
        panelIngreso.add(crearLabel("Nombre:"), gbc);
        gbc.gridx=1; 
        campoNombre = crearCampoTexto(15); 
        panelIngreso.add(campoNombre, gbc);
        
        gbc.gridx=2; 
        panelIngreso.add(crearLabel("Precio:"), gbc);
        gbc.gridx=3; 
        campoPrecio = crearCampoTexto(10); 
        panelIngreso.add(campoPrecio, gbc);
        
        gbc.gridx=4; 
        panelIngreso.add(crearLabel("Cantidad:"), gbc);
        gbc.gridx=5; 
        campoCantidad = crearCampoTexto(8); 
        panelIngreso.add(campoCantidad, gbc);
        
        gbc.gridx=6; 
        panelIngreso.add(crearLabel("Categoría:"), gbc);
        gbc.gridx=7; 
        campoCategoria = crearCampoTexto(12); 
        panelIngreso.add(campoCategoria, gbc);
        
        // Validaciones en tiempo real
        configurarValidaciones();
        
        tarjetaIngreso.add(panelIngreso, BorderLayout.CENTER);
        
        // Tarjeta de búsqueda
        JPanel tarjetaBusqueda = crearTarjeta("🔍 Búsqueda Rápida");
        JPanel panelBusqueda = new JPanel(new BorderLayout(15, 0));
        panelBusqueda.setOpaque(false);
        panelBusqueda.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        
        JLabel lblBuscar = crearLabel("Buscar por nombre o categoría:");
        campoBuscar = new JTextField(); // Campo de texto simple sin personalización
        campoBuscar.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        campoBuscar.setBackground(SURFACE);
        campoBuscar.setForeground(TEXT_PRIMARY);
        campoBuscar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        
        panelBusqueda.add(lblBuscar, BorderLayout.WEST);
        panelBusqueda.add(campoBuscar, BorderLayout.CENTER);
        tarjetaBusqueda.add(panelBusqueda, BorderLayout.CENTER);
        
        // Panel de botones con diseño moderno
        JPanel panelBotones = crearPanelBotones();
        
        container.add(tarjetaIngreso);
        container.add(Box.createRigidArea(new Dimension(0, 15)));
        container.add(tarjetaBusqueda);
        container.add(Box.createRigidArea(new Dimension(0, 15)));
        container.add(panelBotones);
        
        return container;
    }

    private JPanel crearTarjeta(String titulo) {
        JPanel tarjeta = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Sombra sutil
                g2d.setColor(new Color(0, 0, 0, 15));
                g2d.fillRoundRect(3, 3, getWidth()-3, getHeight()-3, 15, 15);
                
                // Fondo de la tarjeta
                g2d.setColor(CARD_BG);
                g2d.fillRoundRect(0, 0, getWidth()-3, getHeight()-3, 15, 15);
                
                // Borde sutil
                g2d.setColor(BORDER_COLOR);
                g2d.drawRoundRect(0, 0, getWidth()-4, getHeight()-4, 15, 15);
            }
        };
        tarjeta.setOpaque(false);
        tarjeta.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Título de la tarjeta
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitulo.setForeground(ACCENT_BLUE);
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        tarjeta.add(lblTitulo, BorderLayout.NORTH);
        
        return tarjeta;
    }

    private JLabel crearLabel(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    private JTextField crearCampoTexto(int columnas) {
        JTextField campo = new JTextField(columnas);
        
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campo.setForeground(TEXT_PRIMARY);
        campo.setBackground(SURFACE);
        campo.setCaretColor(ACCENT_BLUE);
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        
        // Efectos de focus simples sin override de paintComponent
        campo.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                campo.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_FOCUS, 2),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)
                ));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                campo.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_COLOR, 1),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)
                ));
            }
        });
        
        return campo;
    }

    private JPanel crearPanelBotones() {
        JPanel container = new JPanel();
        container.setOpaque(false);
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        
        // Botones principales
        JPanel filaPrincipal = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        filaPrincipal.setOpaque(false);
        
        filaPrincipal.add(crearBotonModerno("➕ Agregar", ACCENT_GREEN, "agregar"));
        filaPrincipal.add(crearBotonModerno("✏️ Editar", ACCENT_BLUE, "editar"));
        filaPrincipal.add(crearBotonModerno("🗑️ Eliminar", ACCENT_RED, "eliminar"));
        filaPrincipal.add(crearBotonModerno("🔍 Buscar Avz", ACCENT_PURPLE, "buscar"));
        filaPrincipal.add(crearBotonModerno("↶ Deshacer", ACCENT_ORANGE, "deshacer"));
        
        // Botones secundarios
        JPanel filaSecundaria = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        filaSecundaria.setOpaque(false);
        
        filaSecundaria.add(crearBotonModerno("📊 Historial", new Color(156, 163, 175), "historial"));
        filaSecundaria.add(crearBotonModerno("🔄 Ordenar", new Color(34, 197, 94), "ordenar"));
        filaSecundaria.add(crearBotonModerno("🎯 Promoción", new Color(251, 191, 36), "promocion"));
        filaSecundaria.add(crearBotonModerno("📈 Gráfico Stock", new Color(59, 130, 246), "grafico1"));
        filaSecundaria.add(crearBotonModerno("🥧 Categorías", new Color(168, 85, 247), "grafico2"));
        
        // Botones adicionales
        JPanel filaTerciaria = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        filaTerciaria.setOpaque(false);
        
        filaTerciaria.add(crearBotonModerno("🧮 Stock Total", new Color(245, 101, 101), "stock"));
        filaTerciaria.add(crearBotonModerno("📂 Stock Categoría", new Color(52, 211, 153), "stockcat"));
        filaTerciaria.add(crearBotonModerno("🔄 Refrescar", new Color(107, 114, 128), "refrescar"));
        
        container.add(filaPrincipal);
        container.add(filaSecundaria);
        container.add(filaTerciaria);
        
        return container;
    }

    private JButton crearBotonModerno(String texto, Color color, String accion) {
        JButton btn = new JButton(texto) {
            private boolean hover = false;
            private boolean pressed = false;
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                Color bgColor = color;
                if (pressed) {
                    bgColor = color.darker();
                } else if (hover) {
                    bgColor = new Color(
                        Math.min(255, color.getRed() + 20),
                        Math.min(255, color.getGreen() + 20),
                        Math.min(255, color.getBlue() + 20)
                    );
                }
                
                // Sombra
                g2d.setColor(new Color(0, 0, 0, pressed ? 20 : 40));
                g2d.fillRoundRect(2, 2, getWidth()-2, getHeight()-2, 12, 12);
                
                // Fondo del botón
                g2d.setColor(bgColor);
                g2d.fillRoundRect(0, 0, getWidth()-2, getHeight()-2, 12, 12);
                
                // Texto
                g2d.setColor(Color.WHITE);
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), textX, textY);
            }
            
            @Override
            protected void paintBorder(Graphics g) {
                // No pintar borde
            }
        };
        
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setPreferredSize(new Dimension(140, 40));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Efectos de hover
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.putClientProperty("hover", true);
                btn.repaint();
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                btn.putClientProperty("hover", false);
                btn.repaint();
            }
            
            @Override
            public void mousePressed(MouseEvent e) {
                btn.putClientProperty("pressed", true);
                btn.repaint();
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                btn.putClientProperty("pressed", false);
                btn.repaint();
            }
        });
        
        // Configurar acción según el tipo
        configurarAccionBoton(btn, accion);
        
        return btn;
    }

    private JPanel crearPanelTabla() {
        JPanel container = crearTarjeta("📋 Lista de Productos");
        
        // Configurar tabla con estilo moderno
        String[] columnas = {"Nombre", "Precio", "Cantidad", "Categoría"};
        modeloTabla = new DefaultTableModel(columnas, 0) { 
            public boolean isCellEditable(int r, int c) { return false; }
        };
        
        tabla = new JTable(modeloTabla);
        configurarTablaEstilo();
        
        JScrollPane scrollPane = new JScrollPane(tabla);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.setBackground(SURFACE);
        
        container.add(scrollPane, BorderLayout.CENTER);
        return container;
    }

    private void configurarTablaEstilo() {
        // Configuración de la tabla con más altura
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 15)); // Fuente un poco más grande
        tabla.setRowHeight(40); // Filas más altas
        tabla.setGridColor(BORDER_COLOR);
        tabla.setSelectionBackground(ACCENT_BLUE.brighter());
        tabla.setSelectionForeground(Color.WHITE);
        tabla.setBackground(SURFACE);
        tabla.setForeground(TEXT_PRIMARY);
        tabla.setShowVerticalLines(true); // Mostrar líneas verticales para mejor separación
        tabla.setShowHorizontalLines(true);
        tabla.setIntercellSpacing(new Dimension(1, 1));
        
        // Header personalizado más grande
        JTableHeader header = tabla.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 16)); // Header más grande
        header.setBackground(SURFACE_LIGHT);
        header.setForeground(TEXT_PRIMARY);
        header.setPreferredSize(new Dimension(0, 45)); // Header más alto
        
        // Ajustar ancho de columnas para mejor visualización
        tabla.getColumnModel().getColumn(0).setPreferredWidth(200); // Nombre
        tabla.getColumnModel().getColumn(1).setPreferredWidth(120); // Precio
        tabla.getColumnModel().getColumn(2).setPreferredWidth(120); // Cantidad
        tabla.getColumnModel().getColumn(3).setPreferredWidth(180); // Categoría
        
        // Renderer personalizado para celdas
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (isSelected) {
                    setBackground(ACCENT_BLUE);
                    setForeground(Color.WHITE);
                } else {
                    setBackground(row % 2 == 0 ? SURFACE : SURFACE_LIGHT);
                    setForeground(TEXT_PRIMARY);
                }
                
                setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15)); // Más padding
                return this;
            }
        });
    }

    private JPanel crearPanelResumen() {
        JPanel container = new JPanel();
        container.setOpaque(false);
        container.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        
        lblResumen = new JLabel("", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Fondo con degradado suave
                GradientPaint gradient = new GradientPaint(
                    0, 0, ACCENT_BLUE,
                    getWidth(), 0, ACCENT_PURPLE
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
                
                super.paintComponent(g);
            }
        };
        
        lblResumen.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblResumen.setForeground(Color.WHITE);
        lblResumen.setPreferredSize(new Dimension(0, 50));
        lblResumen.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        
        container.add(lblResumen);
        return container;
    }

    private void configurarValidaciones() {
        DocumentListener validator = new DocumentListener() {
            void validar(JTextField campo, boolean esNumerico) {
                try {
                    if (esNumerico && !campo.getText().isEmpty()) {
                        Double.parseDouble(campo.getText());
                    }
                    // Sin cambio visual en campos válidos
                } catch (Exception ex) {
                    // Campo inválido - podríamos agregar efecto visual si queremos
                }
            }
            
            public void insertUpdate(DocumentEvent e) {
                JTextField campo = (JTextField) SwingUtilities.getAncestorOfClass(JTextField.class, 
                    (Component) e.getDocument().getProperty("owner"));
                if (campo != null) {
                    validar(campo, e.getDocument().getProperty("num") != null);
                }
            }
            public void removeUpdate(DocumentEvent e) { insertUpdate(e); }
            public void changedUpdate(DocumentEvent e) {}
        };
        
        campoPrecio.getDocument().putProperty("owner", campoPrecio);
        campoPrecio.getDocument().putProperty("num", true);
        campoPrecio.getDocument().addDocumentListener(validator);
        
        campoCantidad.getDocument().putProperty("owner", campoCantidad);
        campoCantidad.getDocument().putProperty("num", true);
        campoCantidad.getDocument().addDocumentListener(validator);
    }

    private void configurarEventos() {
        // Búsqueda en tiempo real optimizada
        campoBuscar.getDocument().addDocumentListener(new DocumentListener() {
            private Timer timer = new Timer(300, e -> filtrarTabla()); // Retardo para optimizar
            
            public void insertUpdate(DocumentEvent e) { 
                timer.restart(); 
            }
            public void removeUpdate(DocumentEvent e) { 
                timer.restart(); 
            }
            public void changedUpdate(DocumentEvent e) { 
                timer.restart(); 
            }
        });

        // Doble click en tabla
        tabla.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabla.getSelectedRow() >= 0) {
                    int row = tabla.getSelectedRow();
                    campoNombre.setText(tabla.getValueAt(row, 0).toString());
                    campoPrecio.setText(tabla.getValueAt(row, 1).toString());
                    campoCantidad.setText(tabla.getValueAt(row, 2).toString());
                    campoCategoria.setText(tabla.getValueAt(row, 3).toString());
                }
            }
        });
    }

    private void configurarAccionBoton(JButton btn, String accion) {
        switch (accion) {
            case "agregar":
                btn.addActionListener(e -> { agregarProducto(); campoBuscar.setText(""); });
                break;
            case "editar":
                btn.addActionListener(e -> { editarProducto(); campoBuscar.setText(""); });
                break;
            case "eliminar":
                btn.addActionListener(e -> { eliminarProducto(); campoBuscar.setText(""); });
                break;
            case "buscar":
                btn.addActionListener(e -> busquedaAvanzada());
                break;
            case "deshacer":
                btn.addActionListener(e -> deshacerOperacion());
                break;
            case "historial":
                btn.addActionListener(e -> mostrarHistorial());
                break;
            case "ordenar":
                btn.addActionListener(e -> ordenarPorPrecio());
                break;
            case "promocion":
                btn.addActionListener(e -> seleccionarPromocionVoraz());
                break;
            case "grafico1":
                btn.addActionListener(e -> mostrarGraficoStock());
                break;
            case "grafico2":
                btn.addActionListener(e -> mostrarGraficoCategorias());
                break;
            case "stock":
                btn.addActionListener(e -> calcularStockTotal());
                break;
            case "stockcat":
                btn.addActionListener(e -> calcularStockPorCategoria());
                break;
            case "refrescar":
                btn.addActionListener(e -> { cargarProductos(); mostrarProductos(); campoBuscar.setText(""); });
                break;
        }
    }

    // ===== MÉTODOS DE FUNCIONALIDAD (mantienen la lógica original) =====
    
    private void cargarProductos() {
        ListaProductos productosDB = new ListaProductos();
        prodDao.productosUsuario(usuario, productosDB);
        
        inventario.limpiarTodo();
        for (int i = 0; i < productosDB.size(); i++) {
            inventario.agregarProducto(productosDB.get(i));
        }
    }

    private void mostrarProductos() {
        modeloTabla.setRowCount(0);
        for (int i = 0; i < inventario.getCantidad(); i++) {
            Producto p = inventario.getProducto(i);
            modeloTabla.addRow(new Object[]{p.getNombre(), p.getPrecio(), p.getCantidad(), p.getCategoria()});
        }
        if (!campoBuscar.getText().trim().isEmpty()) {
            filtrarTabla();
        }
        actualizarResumen();
    }

    private void agregarProducto() {
        String nombre = campoNombre.getText().trim();
        String cat = campoCategoria.getText().trim();
        if (nombre.isEmpty() || campoPrecio.getText().trim().isEmpty() || 
            campoCantidad.getText().trim().isEmpty() || cat.isEmpty()) {
            mostrarNotificacion("❌ Completa todos los campos", ACCENT_RED);
            return;
        }
        try {
            double precio = Double.parseDouble(campoPrecio.getText().trim());
            int cantidad = Integer.parseInt(campoCantidad.getText().trim());
            Producto p = new Producto(nombre, precio, cantidad, cat, usuario);
            
            prodDao.agregar(p);
            inventario.agregarProducto(p);
            hisDao.registrar(usuario, "ALTA", p);
            
            mostrarNotificacion("✅ Producto agregado exitosamente", ACCENT_GREEN);
            cargarProductos();
            mostrarProductos();
            limpiarCampos();
            productoEliminadoBackup = null;
            productoEditadoBackup = null;
        } catch (Exception ex) {
            mostrarNotificacion("❌ Datos inválidos", ACCENT_RED);
        }
    }

    private void editarProducto() {
        int row = tabla.getSelectedRow();
        if (row == -1) {
            mostrarNotificacion("❌ Selecciona un producto para editar", ACCENT_RED);
            return;
        }
        try {
            Producto p = inventario.getProducto(row);
            
            productoEditadoBackup = new Producto(
                p.getId(), p.getNombre(), p.getPrecio(), p.getCantidad(), p.getCategoria(), p.getUsuario()
            );
            productoEditadoIndexBackup = row;

            double nuevoPrecio = Double.parseDouble(campoPrecio.getText().trim());
            int nuevaCantidad = Integer.parseInt(campoCantidad.getText().trim());
            String nuevaCat = campoCategoria.getText().trim();

            int op = JOptionPane.showConfirmDialog(this,
                    "¿Seguro que deseas editar el producto seleccionado?",
                    "Confirmar Edición", JOptionPane.YES_NO_OPTION);
            if (op != JOptionPane.YES_OPTION) return;

            inventario.editarProducto(row, campoNombre.getText().trim(), nuevoPrecio, nuevaCantidad);
            p.setCategoria(nuevaCat);
            prodDao.editar(p);
            hisDao.registrar(usuario, "MODIFICACION", p);
            
            mostrarNotificacion("✅ Producto editado. Puedes deshacer.", ACCENT_BLUE);
            mostrarProductos();
            limpiarCampos();
        } catch (Exception ex) {
            mostrarNotificacion("❌ Error al editar", ACCENT_RED);
        }
    }

    private void eliminarProducto() {
        int row = tabla.getSelectedRow();
        if (row == -1) {
            mostrarNotificacion("❌ Selecciona un producto para eliminar", ACCENT_RED);
            return;
        }
        
        Producto p = inventario.getProducto(row);

        int op = JOptionPane.showConfirmDialog(this,
                "¿Seguro que deseas eliminar el producto '" + p.getNombre() + "'?",
                "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (op != JOptionPane.YES_OPTION) return;

        productoEliminadoBackup = new Producto(
            p.getId(), p.getNombre(), p.getPrecio(), p.getCantidad(), p.getCategoria(), p.getUsuario());
        productoEliminadoIndexBackup = row;

        inventario.eliminarProducto(row);
        prodDao.eliminar(p.getId());
        hisDao.registrar(usuario, "BAJA", p);
        
        mostrarNotificacion("🗑️ Producto eliminado. Puedes deshacer.", ACCENT_RED);
        mostrarProductos();
        limpiarCampos();
    }

    private void deshacerOperacion() {
        if (productoEliminadoBackup != null) {
            prodDao.agregar(productoEliminadoBackup);
            inventario.agregarProducto(productoEliminadoBackup);
            hisDao.registrar(usuario, "RESTAURADO", productoEliminadoBackup);
            mostrarNotificacion("↶ Eliminación deshecha", ACCENT_GREEN);
            cargarProductos();
            mostrarProductos();
            productoEliminadoBackup = null;
        } else if (productoEditadoBackup != null) {
            prodDao.editar(productoEditadoBackup);
            inventario.editarProducto(productoEditadoIndexBackup, 
                productoEditadoBackup.getNombre(),
                productoEditadoBackup.getPrecio(),
                productoEditadoBackup.getCantidad());
            hisDao.registrar(usuario, "RESTAURADO_EDIT", productoEditadoBackup);
            mostrarNotificacion("↶ Edición deshecha", ACCENT_GREEN);
            cargarProductos();
            mostrarProductos();
            productoEditadoBackup = null;
        } else {
            mostrarNotificacion("ℹ️ Nada para deshacer", ACCENT_ORANGE);
        }
    }

    private void busquedaAvanzada() {
        // Crear diálogo personalizado con estilo moderno
        JDialog dialog = new JDialog(this, "🔍 Búsqueda Avanzada", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(SURFACE);
        
        JPanel panel = new JPanel(new GridLayout(7, 2, 10, 10));
        panel.setBackground(SURFACE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JTextField fNombre = crearCampoTexto(0);
        JTextField fCat = crearCampoTexto(0);
        JTextField fPMin = crearCampoTexto(0);
        JTextField fPMax = crearCampoTexto(0);
        JTextField fCMin = crearCampoTexto(0);
        JTextField fCMax = crearCampoTexto(0);
        
        panel.add(crearLabel("Nombre:")); panel.add(fNombre);
        panel.add(crearLabel("Categoría:")); panel.add(fCat);
        panel.add(crearLabel("Precio mín:")); panel.add(fPMin);
        panel.add(crearLabel("Precio máx:")); panel.add(fPMax);
        panel.add(crearLabel("Cantidad mín:")); panel.add(fCMin);
        panel.add(crearLabel("Cantidad máx:")); panel.add(fCMax);
        
        JPanel botones = new JPanel(new FlowLayout());
        botones.setBackground(SURFACE);
        JButton btnBuscar = crearBotonModerno("🔍 Buscar", ACCENT_BLUE, "");
        JButton btnCancelar = crearBotonModerno("❌ Cancelar", ACCENT_RED, "");
        
        btnBuscar.addActionListener(e -> {
            Double pmin = fPMin.getText().isEmpty() ? null : parseDoubleSafe(fPMin.getText());
            Double pmax = fPMax.getText().isEmpty() ? null : parseDoubleSafe(fPMax.getText());
            Integer cmin = fCMin.getText().isEmpty() ? null : parseIntSafe(fCMin.getText());
            Integer cmax = fCMax.getText().isEmpty() ? null : parseIntSafe(fCMax.getText());
            
            ListaProductos res = new ListaProductos();
            prodDao.buscarAvanzado(usuario, fNombre.getText(), fCat.getText(), pmin, pmax, cmin, cmax, res);
            
            modeloTabla.setRowCount(0);
            for (int i = 0; i < res.size(); i++) {
                Producto p = res.get(i);
                modeloTabla.addRow(new Object[]{p.getNombre(), p.getPrecio(), p.getCantidad(), p.getCategoria()});
            }
            mostrarNotificacion("🔍 Mostrando resultado de búsqueda", ACCENT_BLUE);
            dialog.dispose();
        });
        
        btnCancelar.addActionListener(e -> dialog.dispose());
        
        botones.add(btnBuscar);
        botones.add(btnCancelar);
        panel.add(botones);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void mostrarHistorial() {
        ListaHistorial historial = new ListaHistorial();
        hisDao.historialUsuario(usuario, historial);
        
        JDialog dialog = new JDialog(this, "📊 Historial de Operaciones", true);
        dialog.setSize(800, 500);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(SURFACE);
        
        JTextArea area = new JTextArea(20, 70);
        area.setFont(new Font("Consolas", Font.PLAIN, 12));
        area.setBackground(SURFACE_LIGHT);
        area.setForeground(TEXT_PRIMARY);
        area.setCaretColor(ACCENT_BLUE);
        
        for (int i = 0; i < historial.size(); i++) {
            area.append(historial.get(i) + "\n");
        }
        area.setEditable(false);
        
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        scroll.getViewport().setBackground(SURFACE_LIGHT);
        
        dialog.add(scroll);
        dialog.setVisible(true);
    }

    private void ordenarPorPrecio() {
        Producto[] arr = inventario.getCopiaProductos();
        MergeSortProductos ms = new MergeSortProductos();
        ms.ordenar(arr);
        
        modeloTabla.setRowCount(0);
        for (Producto p : arr) {
            modeloTabla.addRow(new Object[]{p.getNombre(), p.getPrecio(), p.getCantidad(), p.getCategoria()});
        }
        mostrarNotificacion("🔄 MergeSort aplicado: O(n log n). Tiempo: " + 
            ms.getTiempoEjecucion() / 1_000_000.0 + " ms", ACCENT_GREEN);
        actualizarResumen();
    }

    private void seleccionarPromocionVoraz() {
        String input = JOptionPane.showInputDialog(this, "💰 Ingresa el presupuesto máximo para la promoción:");
        if (input == null) return;
        try {
            double presupuesto = Double.parseDouble(input);
            Producto[] arr = inventario.getCopiaProductos();

            long ini = System.nanoTime();
            SeleccionVorazPromocion voraz = new SeleccionVorazPromocion();
            Producto[] seleccion = voraz.seleccionarProductos(arr, presupuesto);
            long tiempo = System.nanoTime() - ini;

            StringBuilder sb = new StringBuilder("🎯 Productos seleccionados (Algoritmo Voraz):\n\n");
            double total = 0;
            for (Producto p : seleccion) {
                sb.append("• ").append(p.getNombre()).append(" ($").append(p.getPrecio()).append(")\n");
                total += p.getPrecio();
            }
            sb.append("\n💰 Total: $").append(String.format("%.2f", total));
            sb.append("\n\n🔧 Técnica: Algoritmo voraz (greedy) con QuickSort propio");
            sb.append("\n⏱️ Complejidad: O(n log n)\n⚡ Tiempo: ").append(tiempo/1_000_000.0).append(" ms");
            sb.append("\n✨ Sin usar ArrayList ni Arrays.sort de Java");

            mostrarDialogoInfo("🎯 Promoción Voraz", sb.toString());
        } catch (Exception e) {
            mostrarNotificacion("❌ Presupuesto inválido", ACCENT_RED);
        }
    }

    private void calcularStockTotal() {
        Producto[] arr = inventario.getCopiaProductos();
        
        long ini = System.nanoTime();
        SumaStockDivideYVenceras suma = new SumaStockDivideYVenceras();
        int total = suma.sumarStock(arr, 0, arr.length - 1);
        long tiempo = System.nanoTime() - ini;

        String mensaje = "🧮 CÁLCULO DE STOCK TOTAL\n\n" +
            "📦 Stock total: " + total + " unidades\n\n" +
            "🔧 Algoritmo: Divide y Vencerás\n" +
            "⏱️ Complejidad: O(n)\n" +
            "⚡ Tiempo de ejecución: " + (tiempo / 1_000_000.0) + " ms\n" +
            "📊 Productos analizados: " + arr.length;
            
        mostrarDialogoInfo("🧮 Suma de Stock - Divide y Vencerás", mensaje);
    }

    private void calcularStockPorCategoria() {
        String categoria = JOptionPane.showInputDialog(this, 
            "📂 Ingresa la categoría para calcular el stock total:");
        if (categoria == null || categoria.trim().isEmpty()) return;
        
        Producto[] arr = inventario.getCopiaProductos();
        
        long ini = System.nanoTime();
        SumaStockDivideYVenceras suma = new SumaStockDivideYVenceras();
        int totalCategoria = suma.sumarStockPorCategoria(arr, 0, arr.length - 1, categoria.trim());
        long tiempo = System.nanoTime() - ini;

        String mensaje = "📂 STOCK POR CATEGORÍA\n\n" +
            "🏷️ Categoría: " + categoria + "\n" +
            "📦 Stock total: " + totalCategoria + " unidades\n\n" +
            "🔧 Algoritmo: Divide y Vencerás\n" +
            "⏱️ Complejidad: O(n)\n" +
            "⚡ Tiempo de ejecución: " + (tiempo / 1_000_000.0) + " ms\n" +
            "📊 Productos analizados: " + arr.length;
            
        mostrarDialogoInfo("📂 Stock por Categoría - Divide y Vencerás", mensaje);
    }

    private void mostrarGraficoStock() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (int i = 0; i < inventario.getCantidad(); i++) {
            Producto p = inventario.getProducto(i);
            dataset.addValue(p.getCantidad(), "Stock", p.getNombre());
        }
        
        JFreeChart chart = ChartFactory.createBarChart(
                "📈 Stock por Producto", "Producto", "Cantidad", dataset);
        
        // Personalizar colores del gráfico
        chart.setBackgroundPaint(SURFACE);
        chart.getTitle().setPaint(TEXT_PRIMARY);
        chart.getCategoryPlot().setBackgroundPaint(SURFACE_LIGHT);
        chart.getCategoryPlot().setRangeGridlinePaint(BORDER_COLOR);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(800, 500));
        chartPanel.setBackground(SURFACE);
        
        mostrarDialogoPersonalizado("📈 Gráfica de Stock", chartPanel);
    }

    private void mostrarGraficoCategorias() {
        DefaultPieDataset dataset = new DefaultPieDataset();
        
        MapaString mapa = new MapaString();
        for (int i = 0; i < inventario.getCantidad(); i++) {
            Producto p = inventario.getProducto(i);
            String cat = p.getCategoria();
            mapa.put(cat, mapa.get(cat) + 1);
        }
        
        String[] categorias = mapa.getClaves();
        Integer[] cantidades = mapa.getValores();
        for (int i = 0; i < mapa.size(); i++) {
            dataset.setValue(categorias[i], cantidades[i]);
        }
        
        JFreeChart chart = ChartFactory.createPieChart(
                "🥧 Productos por Categoría", dataset, true, true, false);
                
        // Personalizar colores del gráfico
        chart.setBackgroundPaint(SURFACE);
        chart.getTitle().setPaint(TEXT_PRIMARY);
        chart.getPlot().setBackgroundPaint(SURFACE_LIGHT);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(600, 500));
        chartPanel.setBackground(SURFACE);
        
        mostrarDialogoPersonalizado("🥧 Gráfica de Categorías", chartPanel);
    }

    private void filtrarTabla() {
        String filtro = campoBuscar.getText().trim().toLowerCase();
        if (filtro.isEmpty()) {
            for (int i = 0; i < tabla.getRowCount(); i++)
                tabla.setRowHeight(i, 40); // Altura consistente con la configuración
            return;
        }
        for (int i = 0; i < tabla.getRowCount(); i++) {
            String nombre = tabla.getValueAt(i, 0).toString().toLowerCase();
            String cat = tabla.getValueAt(i, 3).toString().toLowerCase();
            boolean visible = nombre.contains(filtro) || cat.contains(filtro);
            tabla.setRowHeight(i, visible ? 40 : 0); // Altura consistente
        }
    }

    private void limpiarCampos() {
        campoNombre.setText("");
        campoPrecio.setText("");
        campoCantidad.setText("");
        campoCategoria.setText("");
    }

    private Double parseDoubleSafe(String s) {
        try { return Double.parseDouble(s); } catch (Exception e) { return null; }
    }

    private Integer parseIntSafe(String s) {
        try { return Integer.parseInt(s); } catch (Exception e) { return null; }
    }

    private void actualizarResumen() {
        int totalProductos = inventario.getCantidad();
        int stockTotal = 0;
        double valorTotal = 0;
        
        for (int i = 0; i < inventario.getCantidad(); i++) {
            Producto p = inventario.getProducto(i);
            stockTotal += p.getCantidad();
            valorTotal += p.getCantidad() * p.getPrecio();
        }
        
        lblResumen.setText(String.format(
                "📦 Total productos: %d  |  📊 Stock total: %d  |  💰 Valor total: $%.2f",
                totalProductos, stockTotal, valorTotal
        ));
    }

    // ===== MÉTODOS AUXILIARES PARA UI =====
    
    private void mostrarNotificacion(String mensaje, Color color) {
        new NotificacionToast(this, mensaje, color);
    }

    private void mostrarDialogoInfo(String titulo, String mensaje) {
        JDialog dialog = new JDialog(this, titulo, true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(SURFACE);
        
        JTextArea area = new JTextArea(mensaje);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        area.setBackground(SURFACE);
        area.setForeground(TEXT_PRIMARY);
        area.setEditable(false);
        area.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(SURFACE);
        
        dialog.add(scroll);
        dialog.setVisible(true);
    }

    private void mostrarDialogoPersonalizado(String titulo, Component componente) {
        JDialog dialog = new JDialog(this, titulo, true);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(SURFACE);
        dialog.add(componente);
        dialog.pack();
        dialog.setVisible(true);
    }
}