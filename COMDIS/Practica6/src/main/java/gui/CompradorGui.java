package gui;

import agentes.CompradorAgent;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class CompradorGui extends JFrame {

    private final CompradorAgent agent;

    private JTextField txtArticulo;
    private JTextField txtTope;
    private JButton btnAgregar;
    private JTextArea txtLog;

    public CompradorGui(CompradorAgent agent) {
        this.agent = agent;
        initUI();
    }

    private void initUI() {
        setTitle("Comprador - " + agent.getLocalName());
        setSize(800, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10)) {
            private Image backgroundImage;

            {
                // Cargar imagen de fondo eeuu.png
                try {
                    backgroundImage = ImageIO.read(new File("resources/eeuu.png"));
                    System.out.println("Imagen de fondo cargada correctamente");
                } catch (IOException e) {
                    System.err.println("No se pudo cargar resources/eeuu.pngFUE: " + e.getMessage());
                    backgroundImage = null;
                }
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    // Dibujar imagen ajustada al tamaño del panel
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);

                    // Overlay oscuro semi-transparente para mejorar legibilidad con fondo oscuro
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setColor(new Color(0, 0, 0, 40)); // Overlay oscuro con poca transparencia
                    g2d.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        mainPanel.setOpaque(true);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Panel superior con el nombre del agente (se mantiene arriba)
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false); // Transparente para ver el fondo

        JLabel lblNombreAgente = new JLabel("Agente: " + agent.getLocalName());
        lblNombreAgente.setFont(new Font("Arial", Font.BOLD, 18)); // Texto más grande
        lblNombreAgente.setForeground(new Color(255, 200, 100)); // Color dorado/naranja visible
        lblNombreAgente.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        headerPanel.add(lblNombreAgente, BorderLayout.EAST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Panel central vacío para mostrar el logo
        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false); // Transparente para ver el logo
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Panel inferior que contiene todo el contenido
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setOpaque(false);

        // Formulario
        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.setOpaque(false); // Transparente

        // Borde del formulario con texto visible
        javax.swing.border.TitledBorder titledBorder = BorderFactory.createTitledBorder("Agregar Puja");
        titledBorder.setTitleColor(new Color(255, 200, 100)); // Color dorado/naranja
        titledBorder.setTitleFont(new Font("Arial", Font.BOLD, 14));
        form.setBorder(titledBorder);

        // Labels con color visible
        JLabel lblArticulo = new JLabel("Libro:");
        lblArticulo.setForeground(new Color(255, 220, 120)); // Color claro visible
        lblArticulo.setFont(new Font("Arial", Font.BOLD, 14));
        form.add(lblArticulo);

        txtArticulo = new JTextField();
        txtArticulo.setFont(new Font("Arial", Font.PLAIN, 14));
        txtArticulo.setBackground(new Color(255, 255, 255, 240)); // Fondo más opaco
        form.add(txtArticulo);

        JLabel lblTope = new JLabel("Tope Máximo (€):");
        lblTope.setForeground(new Color(255, 220, 120)); // Color claro visible
        lblTope.setFont(new Font("Arial", Font.BOLD, 14));
        form.add(lblTope);

        txtTope = new JTextField();
        txtTope.setFont(new Font("Arial", Font.PLAIN, 14));
        txtTope.setBackground(new Color(255, 255, 255, 240)); // Fondo más opaco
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

        // Borde del log con texto visible
        javax.swing.border.TitledBorder logBorder = BorderFactory.createTitledBorder("Log de Actividad");
        logBorder.setTitleColor(new Color(255, 200, 100)); // Color dorado/naranja
        logBorder.setTitleFont(new Font("Arial", Font.BOLD, 14));
        logPanel.setBorder(logBorder);
        logPanel.setPreferredSize(new Dimension(0, 180)); // Altura del log

        txtLog = new JTextArea();
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtLog.setBackground(new Color(255, 255, 255, 250)); // Fondo casi opaco para mejor lectura
        txtLog.setForeground(new Color(40, 40, 40)); // Texto oscuro
        txtLog.setOpaque(true);

        JScrollPane scrollLog = new JScrollPane(txtLog);
        scrollLog.setOpaque(false);
        scrollLog.getViewport().setOpaque(false);
        logPanel.add(scrollLog, BorderLayout.CENTER);

        bottomPanel.add(logPanel, BorderLayout.CENTER);

        // Agregar el panel inferior al mainPanel en la posición SOUTH
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void configurarBotonConImagen(JButton boton) {
        try {
            // Cargar imagen de llamas desde resources
            Image imagenLlamas = ImageIO.read(new File("resources/fuego.png"));

            // Crear un botón personalizado que dibuja la imagen escalada
            boton.setPreferredSize(new Dimension(120, 50));
            boton.setContentAreaFilled(false);
            boton.setBorderPainted(false);
            boton.setFocusPainted(false);
            boton.setOpaque(false);
            boton.setCursor(new Cursor(Cursor.HAND_CURSOR));

            // Sobrescribir el método paint para dibujar la imagen
            boton.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
                @Override
                public void paint(Graphics g, JComponent c) {
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    // Dibujar la imagen escalada ocupando todo el botón
                    g2d.drawImage(imagenLlamas, 0, 0, c.getWidth(), c.getHeight(), null);

                    // Si el botón está siendo presionado, agregar un overlay oscuro
                    if (boton.getModel().isPressed()) {
                        g2d.setColor(new Color(0, 0, 0, 50));
                        g2d.fillRect(0, 0, c.getWidth(), c.getHeight());
                    }
                    // Si el mouse está sobre el botón, agregar un overlay brillante
                    else if (boton.getModel().isRollover()) {
                        g2d.setColor(new Color(255, 255, 255, 30));
                        g2d.fillRect(0, 0, c.getWidth(), c.getHeight());
                    }
                }
            });

            System.out.println("Icono del botón cargado correctamente");

        } catch (Exception e) {
            System.err.println("No se pudo cargar resources/fuego.png: " + e.getMessage());
            // Si falla, poner un botón normal
            boton.setText("Pujar");
            boton.setBackground(new Color(255, 100, 0));
            boton.setForeground(Color.WHITE);
        }
    }

    private void agregarPuja() {
        try {
            String articulo = txtArticulo.getText().trim();
            double tope = Double.parseDouble(txtTope.getText());

            if (articulo.isEmpty() || tope <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Artículo y tope deben ser válidos",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Agrego la puja al agente
            agent.agregarPuja(articulo, tope);

            // Limpiar campos
            txtArticulo.setText("");
            txtTope.setText("");
            txtArticulo.requestFocus();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "El tope debe ser un número válido",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void log(String msg) {
        txtLog.append(msg + "\n");
        txtLog.setCaretPosition(txtLog.getDocument().getLength());
    }
}