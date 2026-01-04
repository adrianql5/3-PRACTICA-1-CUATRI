package gui;

import agentes.VendedorAgent;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class VendedorGui extends JFrame {

    private final VendedorAgent agent;

    private JTextField txtArticulo;
    private JTextField txtPrecioInicial;
    private JTextField txtIncremento;
    private JButton btnIniciar;
    private JTextArea txtLog;

    public VendedorGui(VendedorAgent agent) {
        this.agent = agent;
        initUI();
    }

    private void initUI() {
        setTitle("Vendedor - " + agent.getLocalName());
        setSize(800, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10)) {
            private Image backgroundImage;

            {
                try {
                    backgroundImage = ImageIO.read(new File("resources/vendedor.png"));
                    System.out.println("Imagen de fondo vendedor cargada correctamente");
                } catch (IOException e) {
                    System.err.println("No se pudo cargar resources/vendedor.jpg: " + e.getMessage());
                    backgroundImage = null;
                }
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    // Dibujar imagen ajustada al tamaño del panel
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);

                    // Overlay oscuro semi-transparente para mejorar legibilidad
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setColor(new Color(0, 0, 0, 40)); // Overlay oscuro con poca transparencia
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
        lblNombreAgente.setForeground(new Color(255, 200, 100)); // Color dorado/naranja visible
        lblNombreAgente.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        headerPanel.add(lblNombreAgente, BorderLayout.EAST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Panel central vacío para mostrar el logo/fondo
        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Panel inferior que contiene todo el contenido
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setOpaque(false);

        // Formulario
        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setOpaque(false);

        // Borde del formulario con texto visible
        javax.swing.border.TitledBorder titledBorder = BorderFactory.createTitledBorder("Crear Nueva Subasta");
        titledBorder.setTitleColor(new Color(255, 200, 100)); // Color dorado/naranja
        titledBorder.setTitleFont(new Font("Arial", Font.BOLD, 14));
        form.setBorder(titledBorder);

        // Campo Artículo/Libro
        JLabel lblArticulo = new JLabel("Libro:");
        lblArticulo.setForeground(new Color(255, 220, 120));
        lblArticulo.setFont(new Font("Arial", Font.BOLD, 14));
        form.add(lblArticulo);

        txtArticulo = new JTextField("");
        txtArticulo.setFont(new Font("Arial", Font.PLAIN, 14));
        txtArticulo.setBackground(new Color(255, 255, 255, 240));
        form.add(txtArticulo);

        // Campo Precio Inicial
        JLabel lblPrecio = new JLabel("Precio Inicial (€):");
        lblPrecio.setForeground(new Color(255, 220, 120));
        lblPrecio.setFont(new Font("Arial", Font.BOLD, 14));
        form.add(lblPrecio);

        txtPrecioInicial = new JTextField("100");
        txtPrecioInicial.setFont(new Font("Arial", Font.PLAIN, 14));
        txtPrecioInicial.setBackground(new Color(255, 255, 255, 240));
        form.add(txtPrecioInicial);

        // Campo Incremento
        JLabel lblIncremento = new JLabel("Incremento (€):");
        lblIncremento.setForeground(new Color(255, 220, 120));
        lblIncremento.setFont(new Font("Arial", Font.BOLD, 14));
        form.add(lblIncremento);

        txtIncremento = new JTextField("10");
        txtIncremento.setFont(new Font("Arial", Font.PLAIN, 14));
        txtIncremento.setBackground(new Color(255, 255, 255, 240));
        form.add(txtIncremento);

        // Botón con imagen
        btnIniciar = new JButton();
        configurarBotonConImagen(btnIniciar);
        btnIniciar.addActionListener(e -> iniciar());
        form.add(new JLabel());
        form.add(btnIniciar);

        bottomPanel.add(form, BorderLayout.NORTH);

        // Log de actividad
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setOpaque(false);

        // Borde del log con texto visible
        javax.swing.border.TitledBorder logBorder = BorderFactory.createTitledBorder("Log de Subastas");
        logBorder.setTitleColor(new Color(255, 200, 100));
        logBorder.setTitleFont(new Font("Arial", Font.BOLD, 14));
        logPanel.setBorder(logBorder);
        logPanel.setPreferredSize(new Dimension(0, 180));

        txtLog = new JTextArea();
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtLog.setBackground(new Color(255, 255, 255, 250));
        txtLog.setForeground(new Color(40, 40, 40));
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

    // Configura el botón con una imagen ocupando toda su superficie
    private void configurarBotonConImagen(JButton boton) {
        try {
            // Cargar imagen del botón vendedor (puedes usar martillo, dinero, etc.)
            Image imagenBoton = ImageIO.read(new File("resources/martillo.png"));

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
                    g2d.drawImage(imagenBoton, 0, 0, c.getWidth(), c.getHeight(), null);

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

            System.out.println("Icono del botón vendedor cargado correctamente");

        } catch (Exception e) {
            System.err.println("No se pudo cargar resources/martillo.png: " + e.getMessage());
            // Si falla, poner un botón normal
            boton.setText("Iniciar Subasta");
            boton.setBackground(new Color(76, 175, 80));
            boton.setForeground(Color.WHITE);
            boton.setFont(new Font("Arial", Font.BOLD, 13));
        }
    }

    private void iniciar() {
        try {
            String articulo = txtArticulo.getText().trim();
            double precio = Double.parseDouble(txtPrecioInicial.getText());
            double incr = Double.parseDouble(txtIncremento.getText());

            if (articulo.isEmpty() || precio <= 0 || incr <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Todos los campos deben tener valores válidos",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Inicio la subasta
            agent.iniciarSubasta(articulo, precio, incr);

            // Limpio
            txtArticulo.setText("");
            txtPrecioInicial.setText("100");
            txtIncremento.setText("10");
            txtArticulo.requestFocus();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Precio e incremento deben ser números válidos",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void log(String msg) {
        txtLog.append(msg + "\n");
        txtLog.setCaretPosition(txtLog.getDocument().getLength());
    }
}