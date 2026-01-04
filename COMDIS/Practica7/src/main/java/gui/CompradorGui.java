package gui;

import agentes.CompradorAgent;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class CompradorGui extends JFrame {

    private final CompradorAgent agent;

    private JTextField txtLibro;
    private JTextField txtTope;
    private JButton btnAgregar;
    private JTextArea txtLog;

    // Tabla de pujas configuradas
    private JTable tablaPujas;
    private DefaultTableModel modeloPujas;

    // Tabla de subastas participadas
    private JTable tablaSubastas;
    private DefaultTableModel modeloSubastas;

    public CompradorGui(CompradorAgent agent) {
        this.agent = agent;
        initUI();
    }

    private void initUI() {
        setTitle("Comprador - " + agent.getLocalName());
        setSize(900, 800);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10)) {
            private Image backgroundImage;

            {
                try {
                    backgroundImage = ImageIO.read(new File("resources/eeuu.png"));
                    System.out.println("Imagen de fondo cargada correctamente");
                } catch (IOException e) {
                    System.err.println("No se pudo cargar resources/eeuu.png: " + e.getMessage());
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

        // Panel central con las tablas
        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        centerPanel.setOpaque(false);

        // Tabla de libros de interés (pujas configuradas)
        String[] columnasPujas = { "Libro", "Tope Máximo (€)" };
        modeloPujas = new DefaultTableModel(columnasPujas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaPujas = new JTable(modeloPujas);
        tablaPujas.setFont(new Font("Arial", Font.PLAIN, 12));
        tablaPujas.setRowHeight(22);
        tablaPujas.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        tablaPujas.setBackground(new Color(255, 255, 255, 230));
        tablaPujas.setFillsViewportHeight(true);

        JScrollPane scrollPujas = new JScrollPane(tablaPujas);
        scrollPujas.setOpaque(false);
        scrollPujas.getViewport().setOpaque(false);

        javax.swing.border.TitledBorder pujasBorder = BorderFactory.createTitledBorder("Libros de Interés");
        pujasBorder.setTitleColor(new Color(255, 200, 100));
        pujasBorder.setTitleFont(new Font("Arial", Font.BOLD, 14));
        scrollPujas.setBorder(pujasBorder);

        centerPanel.add(scrollPujas);

        // Tabla de subastas participadas
        String[] columnasSubastas = { "Libro", "Descripción", "Último Precio", "Estado" };
        modeloSubastas = new DefaultTableModel(columnasSubastas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaSubastas = new JTable(modeloSubastas);
        tablaSubastas.setFont(new Font("Arial", Font.PLAIN, 12));
        tablaSubastas.setRowHeight(22);
        tablaSubastas.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        tablaSubastas.setBackground(new Color(255, 255, 255, 230));
        tablaSubastas.setFillsViewportHeight(true);

        JScrollPane scrollSubastas = new JScrollPane(tablaSubastas);
        scrollSubastas.setOpaque(false);
        scrollSubastas.getViewport().setOpaque(false);

        javax.swing.border.TitledBorder subastasBorder = BorderFactory.createTitledBorder("Subastas Participadas");
        subastasBorder.setTitleColor(new Color(255, 200, 100));
        subastasBorder.setTitleFont(new Font("Arial", Font.BOLD, 14));
        scrollSubastas.setBorder(subastasBorder);

        centerPanel.add(scrollSubastas);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Panel inferior con formulario y log
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setOpaque(false);

        // Formulario
        JPanel form = new JPanel(new GridLayout(3, 2, 10, 8));
        form.setOpaque(false);

        javax.swing.border.TitledBorder titledBorder = BorderFactory.createTitledBorder("Agregar Libro de Interés");
        titledBorder.setTitleColor(new Color(255, 200, 100));
        titledBorder.setTitleFont(new Font("Arial", Font.BOLD, 14));
        form.setBorder(titledBorder);

        JLabel lblLibro = new JLabel("Título del Libro:");
        lblLibro.setForeground(new Color(255, 220, 120));
        lblLibro.setFont(new Font("Arial", Font.BOLD, 13));
        form.add(lblLibro);

        txtLibro = new JTextField();
        txtLibro.setFont(new Font("Arial", Font.PLAIN, 13));
        txtLibro.setBackground(new Color(255, 255, 255, 240));
        form.add(txtLibro);

        JLabel lblTope = new JLabel("Tope Máximo (€):");
        lblTope.setForeground(new Color(255, 220, 120));
        lblTope.setFont(new Font("Arial", Font.BOLD, 13));
        form.add(lblTope);

        txtTope = new JTextField();
        txtTope.setFont(new Font("Arial", Font.PLAIN, 13));
        txtTope.setBackground(new Color(255, 255, 255, 240));
        form.add(txtTope);

        btnAgregar = new JButton();
        configurarBotonConImagen(btnAgregar);
        btnAgregar.addActionListener(e -> agregarPuja());
        form.add(new JLabel());
        form.add(btnAgregar);

        bottomPanel.add(form, BorderLayout.NORTH);

        // Log de actividad
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setOpaque(false);

        javax.swing.border.TitledBorder logBorder = BorderFactory.createTitledBorder("Log de Actividad");
        logBorder.setTitleColor(new Color(255, 200, 100));
        logBorder.setTitleFont(new Font("Arial", Font.BOLD, 14));
        logPanel.setBorder(logBorder);
        logPanel.setPreferredSize(new Dimension(0, 130));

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
            Image imagenLlamas = ImageIO.read(new File("resources/fuego.png"));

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
                    g2d.drawImage(imagenLlamas, 0, 0, c.getWidth(), c.getHeight(), null);

                    if (boton.getModel().isPressed()) {
                        g2d.setColor(new Color(0, 0, 0, 50));
                        g2d.fillRect(0, 0, c.getWidth(), c.getHeight());
                    } else if (boton.getModel().isRollover()) {
                        g2d.setColor(new Color(255, 255, 255, 30));
                        g2d.fillRect(0, 0, c.getWidth(), c.getHeight());
                    }
                }
            });

            System.out.println("Icono del botón cargado correctamente");

        } catch (Exception e) {
            System.err.println("No se pudo cargar resources/fuego.png: " + e.getMessage());
            boton.setText("Agregar");
            boton.setBackground(new Color(255, 100, 0));
            boton.setForeground(Color.WHITE);
        }
    }

    private void agregarPuja() {
        try {
            String libro = txtLibro.getText().trim();
            double tope = Double.parseDouble(txtTope.getText());

            if (libro.isEmpty() || tope <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Libro y tope deben ser válidos",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Verificar si ya existe
            for (int i = 0; i < modeloPujas.getRowCount(); i++) {
                if (modeloPujas.getValueAt(i, 0).toString().equalsIgnoreCase(libro)) {
                    // Actualizar el tope existente
                    modeloPujas.setValueAt(String.format("%.2f€", tope), i, 1);
                    agent.agregarPuja(libro, tope);
                    txtLibro.setText("");
                    txtTope.setText("");
                    txtLibro.requestFocus();
                    return;
                }
            }

            // Añadir a la tabla
            modeloPujas.addRow(new Object[] { libro, String.format("%.2f€", tope) });

            // Agregar al agente
            agent.agregarPuja(libro, tope);

            // Limpiar campos
            txtLibro.setText("");
            txtTope.setText("");
            txtLibro.requestFocus();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "El tope debe ser un número válido",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void agregarSubasta(String libro, String descripcion, float precio, String estado) {
        // Buscar si ya existe
        for (int i = 0; i < modeloSubastas.getRowCount(); i++) {
            if (modeloSubastas.getValueAt(i, 0).toString().equalsIgnoreCase(libro)) {
                // Actualizar
                modeloSubastas.setValueAt(descripcion, i, 1);
                modeloSubastas.setValueAt(String.format("%.2f€", precio), i, 2);
                modeloSubastas.setValueAt(estado, i, 3);
                return;
            }
        }
        // Nuevo
        modeloSubastas.addRow(new Object[] { libro, descripcion, String.format("%.2f€", precio), estado });
    }

    public void actualizarEstadoSubasta(String libro, String estado) {
        for (int i = 0; i < modeloSubastas.getRowCount(); i++) {
            if (modeloSubastas.getValueAt(i, 0).toString().equalsIgnoreCase(libro)) {
                modeloSubastas.setValueAt(estado, i, 3);
                return;
            }
        }
    }

    public void log(String msg) {
        txtLog.append(msg + "\n");
        txtLog.setCaretPosition(txtLog.getDocument().getLength());
    }
}