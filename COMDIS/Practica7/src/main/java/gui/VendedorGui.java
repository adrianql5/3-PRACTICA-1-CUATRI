package gui;

import agentes.VendedorAgent;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class VendedorGui extends JFrame {

    private final VendedorAgent agent;

    private JTextField txtTitulo;
    private JTextField txtDescripcion;
    private JTextField txtPrecioInicial;
    private JTextField txtIncremento;
    private JButton btnIniciar;
    private JTextArea txtLog;

    // Tabla de subastas
    private JTable tablaSubastas;
    private DefaultTableModel modeloTabla;

    public VendedorGui(VendedorAgent agent) {
        this.agent = agent;
        initUI();
    }

    private void initUI() {
        setTitle("Vendedor - " + agent.getLocalName());
        setSize(900, 750);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10)) {
            private Image backgroundImage;

            {
                try {
                    backgroundImage = ImageIO.read(new File("resources/vendedor.png"));
                    System.out.println("Imagen de fondo vendedor cargada correctamente");
                } catch (IOException e) {
                    System.err.println("No se pudo cargar resources/vendedor.png: " + e.getMessage());
                    backgroundImage = null;
                }
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setColor(new Color(0, 0, 0, 40));
                    g2d.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        mainPanel.setOpaque(true);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Panel superior con el nombre del agente
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel lblNombreAgente = new JLabel("Agente: " + agent.getLocalName());
        lblNombreAgente.setFont(new Font("Arial", Font.BOLD, 18));
        lblNombreAgente.setForeground(new Color(255, 200, 100));
        lblNombreAgente.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        headerPanel.add(lblNombreAgente, BorderLayout.EAST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Panel central con la tabla de subastas
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);

        // Crear tabla de subastas
        String[] columnas = { "ID", "Libro", "Descripción", "Precio Inicial", "Estado", "Ganador" };
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaSubastas = new JTable(modeloTabla);
        tablaSubastas.setFont(new Font("Arial", Font.PLAIN, 12));
        tablaSubastas.setRowHeight(25);
        tablaSubastas.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        tablaSubastas.setBackground(new Color(255, 255, 255, 230));
        tablaSubastas.setFillsViewportHeight(true);

        JScrollPane scrollTabla = new JScrollPane(tablaSubastas);
        scrollTabla.setOpaque(false);
        scrollTabla.getViewport().setOpaque(false);

        javax.swing.border.TitledBorder tablaBorder = BorderFactory.createTitledBorder("Subastas Activas");
        tablaBorder.setTitleColor(new Color(255, 200, 100));
        tablaBorder.setTitleFont(new Font("Arial", Font.BOLD, 14));
        scrollTabla.setBorder(tablaBorder);

        centerPanel.add(scrollTabla, BorderLayout.CENTER);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Panel inferior que contiene formulario y log
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setOpaque(false);

        // Formulario
        JPanel form = new JPanel(new GridLayout(5, 2, 10, 8));
        form.setOpaque(false);

        javax.swing.border.TitledBorder titledBorder = BorderFactory.createTitledBorder("Crear Nueva Subasta");
        titledBorder.setTitleColor(new Color(255, 200, 100));
        titledBorder.setTitleFont(new Font("Arial", Font.BOLD, 14));
        form.setBorder(titledBorder);

        // Campo Título del Libro
        JLabel lblTitulo = new JLabel("Título del Libro:");
        lblTitulo.setForeground(new Color(255, 220, 120));
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 13));
        form.add(lblTitulo);

        txtTitulo = new JTextField("");
        txtTitulo.setFont(new Font("Arial", Font.PLAIN, 13));
        txtTitulo.setBackground(new Color(255, 255, 255, 240));
        form.add(txtTitulo);

        // Campo Descripción del Libro
        JLabel lblDescripcion = new JLabel("Descripción:");
        lblDescripcion.setForeground(new Color(255, 220, 120));
        lblDescripcion.setFont(new Font("Arial", Font.BOLD, 13));
        form.add(lblDescripcion);

        txtDescripcion = new JTextField("");
        txtDescripcion.setFont(new Font("Arial", Font.PLAIN, 13));
        txtDescripcion.setBackground(new Color(255, 255, 255, 240));
        form.add(txtDescripcion);

        // Campo Precio Inicial
        JLabel lblPrecio = new JLabel("Precio Inicial (€):");
        lblPrecio.setForeground(new Color(255, 220, 120));
        lblPrecio.setFont(new Font("Arial", Font.BOLD, 13));
        form.add(lblPrecio);

        txtPrecioInicial = new JTextField("100");
        txtPrecioInicial.setFont(new Font("Arial", Font.PLAIN, 13));
        txtPrecioInicial.setBackground(new Color(255, 255, 255, 240));
        form.add(txtPrecioInicial);

        // Campo Incremento
        JLabel lblIncremento = new JLabel("Incremento (€):");
        lblIncremento.setForeground(new Color(255, 220, 120));
        lblIncremento.setFont(new Font("Arial", Font.BOLD, 13));
        form.add(lblIncremento);

        txtIncremento = new JTextField("10");
        txtIncremento.setFont(new Font("Arial", Font.PLAIN, 13));
        txtIncremento.setBackground(new Color(255, 255, 255, 240));
        form.add(txtIncremento);

        // Botón
        btnIniciar = new JButton();
        configurarBotonConImagen(btnIniciar);
        btnIniciar.addActionListener(e -> iniciar());
        form.add(new JLabel());
        form.add(btnIniciar);

        bottomPanel.add(form, BorderLayout.NORTH);

        // Log de actividad
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setOpaque(false);

        javax.swing.border.TitledBorder logBorder = BorderFactory.createTitledBorder("Log de Subastas");
        logBorder.setTitleColor(new Color(255, 200, 100));
        logBorder.setTitleFont(new Font("Arial", Font.BOLD, 14));
        logPanel.setBorder(logBorder);
        logPanel.setPreferredSize(new Dimension(0, 150));

        txtLog = new JTextArea();
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtLog.setBackground(new Color(255, 255, 255, 250));
        txtLog.setForeground(new Color(40, 40, 40));
        txtLog.setOpaque(true);

        JScrollPane scrollLog = new JScrollPane(txtLog);
        scrollLog.setOpaque(false);
        scrollLog.getViewport().setOpaque(false);
        logPanel.add(scrollLog, BorderLayout.CENTER);

        bottomPanel.add(logPanel, BorderLayout.CENTER);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void configurarBotonConImagen(JButton boton) {
        try {
            Image imagenBoton = ImageIO.read(new File("resources/martillo.png"));

            boton.setPreferredSize(new Dimension(120, 45));
            boton.setContentAreaFilled(false);
            boton.setBorderPainted(false);
            boton.setFocusPainted(false);
            boton.setOpaque(false);
            boton.setCursor(new Cursor(Cursor.HAND_CURSOR));

            boton.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
                @Override
                public void paint(Graphics g, JComponent c) {
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2d.drawImage(imagenBoton, 0, 0, c.getWidth(), c.getHeight(), null);

                    if (boton.getModel().isPressed()) {
                        g2d.setColor(new Color(0, 0, 0, 50));
                        g2d.fillRect(0, 0, c.getWidth(), c.getHeight());
                    } else if (boton.getModel().isRollover()) {
                        g2d.setColor(new Color(255, 255, 255, 30));
                        g2d.fillRect(0, 0, c.getWidth(), c.getHeight());
                    }
                }
            });

            System.out.println("Icono del botón vendedor cargado correctamente");

        } catch (Exception e) {
            System.err.println("No se pudo cargar resources/martillo.png: " + e.getMessage());
            boton.setText("Iniciar Subasta");
            boton.setBackground(new Color(76, 175, 80));
            boton.setForeground(Color.WHITE);
            boton.setFont(new Font("Arial", Font.BOLD, 13));
        }
    }

    private void iniciar() {
        try {
            String titulo = txtTitulo.getText().trim();
            String descripcion = txtDescripcion.getText().trim();
            double precio = Double.parseDouble(txtPrecioInicial.getText());
            double incr = Double.parseDouble(txtIncremento.getText());

            if (titulo.isEmpty() || precio <= 0 || incr <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Todos los campos deben tener valores válidos",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Si no hay descripción, usar una por defecto
            if (descripcion.isEmpty()) {
                descripcion = "Libro sin descripción";
            }

            // Inicio la subasta con título y descripción
            int subastaId = agent.iniciarSubasta(titulo, descripcion, precio, incr);

            // Añadir a la tabla
            modeloTabla.addRow(new Object[] {
                    subastaId,
                    titulo,
                    descripcion,
                    String.format("%.2f€", precio),
                    "En curso",
                    "-"
            });

            // Limpio
            txtTitulo.setText("");
            txtDescripcion.setText("");
            txtPrecioInicial.setText("100");
            txtIncremento.setText("10");
            txtTitulo.requestFocus();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Precio e incremento deben ser números válidos",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void actualizarSubasta(int subastaId, String estado, String ganador) {
        for (int i = 0; i < modeloTabla.getRowCount(); i++) {
            if ((int) modeloTabla.getValueAt(i, 0) == subastaId) {
                modeloTabla.setValueAt(estado, i, 4);
                modeloTabla.setValueAt(ganador, i, 5);
                break;
            }
        }
    }

    public void log(String msg) {
        txtLog.append(msg + "\n");
        txtLog.setCaretPosition(txtLog.getDocument().getLength());
    }
}