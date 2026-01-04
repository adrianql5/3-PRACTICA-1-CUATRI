// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

package cliente;

import comun.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.rmi.RemoteException;
import java.util.List;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.time.format.DateTimeFormatter;


public class GUI extends JFrame {
    /** Referencia remota al servidor RMI */
    private IntServidor servidor;

    /** Referencia remota a la implementación del cliente RMI */
    private IntCliente cliente;

    /** Identificador único asignado por el servidor al registrar este cliente */
    private String idCliente;

    // Componentes de la interfaz
    private JTable tablaCotizaciones;
    private DefaultTableModel modeloCotizaciones;
    private JTable tablaAlertas;
    private DefaultTableModel modeloAlertas;

    private JTextField txtSimbolo;
    private JComboBox<String> comboTipo;
    private JTextField txtUmbral;
    private JTextArea areaNotificaciones;

    private JLabel lblEstado;
    private JButton btnAgregarAlerta;
    private JButton btnEliminarAlerta;

    public GUI() {
        initComponents();
        configurarVentana();
    }

    private void initComponents() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        setLayout(new BorderLayout(10, 10));

        JPanel panelSuperior = crearPanelSuperior();
        add(panelSuperior, BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Cotizaciones", crearPanelCotizaciones());
        pestanas.addTab("Alertas", crearPanelAlertas());
        pestanas.addTab("Notificaciones", crearPanelNotificaciones());
        add(pestanas, BorderLayout.CENTER);
    }

    private void configurarVentana() {
        setTitle("Sistema de Alertas IBEX-35 - Cliente");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private JPanel crearPanelSuperior() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(245, 245, 245));

        JLabel lblTitulo = new JLabel("IBEX-35 - Sistema de Alertas");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitulo.setForeground(new Color(0, 102, 204));

        lblEstado = new JLabel("Estado: Desconectado");
        lblEstado.setFont(new Font("Arial", Font.PLAIN, 12));
        lblEstado.setForeground(Color.RED);

        panel.add(lblTitulo, BorderLayout.WEST);
        panel.add(lblEstado, BorderLayout.EAST);

        return panel;
    }

    private JPanel crearPanelCotizaciones() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Tabla de cotizaciones
        String[] columnas = {"Símbolo", "Nombre", "Precio (€)", "Variación (%)", "Última Actualización"};
        modeloCotizaciones = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaCotizaciones = new JTable(modeloCotizaciones);
        tablaCotizaciones.setFont(new Font("Monospaced", Font.PLAIN, 12));
        tablaCotizaciones.setRowHeight(25);
        tablaCotizaciones.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        tablaCotizaciones.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tablaCotizaciones.getColumnModel().getColumn(0).setPreferredWidth(80);
        tablaCotizaciones.getColumnModel().getColumn(1).setPreferredWidth(250);
        tablaCotizaciones.getColumnModel().getColumn(2).setPreferredWidth(100);
        tablaCotizaciones.getColumnModel().getColumn(3).setPreferredWidth(120);
        tablaCotizaciones.getColumnModel().getColumn(4).setPreferredWidth(150);

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(modeloCotizaciones);
        tablaCotizaciones.setRowSorter(sorter);

        tablaCotizaciones.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (!isSelected) {
                    setBackground(Color.WHITE);
                    String valorStr = value.toString().replace("%", "").trim();
                    try {
                        double variacion = Double.parseDouble(valorStr);
                        if (variacion > 0) {
                            setForeground(new Color(0, 150, 0));
                            setText("▲ " + value);
                        } else if (variacion < 0) {
                            setForeground(Color.RED);
                            setText("▼ " + value);
                        } else {
                            setForeground(Color.GRAY);
                            setText(value.toString());
                        }
                    } catch (NumberFormatException e) {
                        setForeground(Color.BLACK);
                    }
                } else {
                    setBackground(table.getSelectionBackground());
                    setForeground(table.getSelectionForeground());
                }
                setHorizontalAlignment(SwingConstants.CENTER);
                return c;
            }
        });

        JScrollPane scrollCotizaciones = new JScrollPane(tablaCotizaciones);
        scrollCotizaciones.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                "Cotizaciones Actuales del IBEX-35 (Actualización automática cada 60 segundos)",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 14)
        ));

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton btnCrearAlerta = new JButton("Crear Alerta desde Selección");
        btnCrearAlerta.setToolTipText("Crear una alerta basada en la cotización seleccionada");
        btnCrearAlerta.addActionListener(e -> crearAlertaDesdeSeleccion());

        panelBotones.add(btnCrearAlerta);

        panel.add(scrollCotizaciones, BorderLayout.CENTER);
        panel.add(panelBotones, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearPanelAlertas() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                "Nueva Alerta",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 14)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panelFormulario.add(new JLabel("Símbolo:"), gbc);

        gbc.gridx = 1;
        txtSimbolo = new JTextField(10);
        txtSimbolo.setToolTipText("Ej: SAN, TEF, BBVA");
        panelFormulario.add(txtSimbolo, gbc);

        gbc.gridx = 2;
        panelFormulario.add(new JLabel("Tipo:"), gbc);

        gbc.gridx = 3;
        comboTipo = new JComboBox<>(new String[]{"COMPRA", "VENTA"});
        comboTipo.setToolTipText("COMPRA: alertar cuando precio < umbral | VENTA: alertar cuando precio > umbral");
        panelFormulario.add(comboTipo, gbc);

        gbc.gridx = 4;
        panelFormulario.add(new JLabel("Umbral (€):"), gbc);

        gbc.gridx = 5;
        txtUmbral = new JTextField(10);
        txtUmbral.setToolTipText("Precio objetivo para la alerta (Ej: 3,50 o 3.50)");
        panelFormulario.add(txtUmbral, gbc);

        gbc.gridx = 6;
        btnAgregarAlerta = new JButton("Agregar Alerta");
        btnAgregarAlerta.addActionListener(e -> agregarAlerta());
        panelFormulario.add(btnAgregarAlerta, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 7;
        JLabel lblAyuda = new JLabel("<html><i>COMPRA: se activa cuando el precio baja del umbral | VENTA: se activa cuando el precio sube del umbral</i></html>");
        lblAyuda.setFont(new Font("Arial", Font.PLAIN, 11));
        lblAyuda.setForeground(Color.GRAY);
        panelFormulario.add(lblAyuda, gbc);

        String[] columnas = {"ID", "Símbolo", "Tipo", "Umbral (€)", "Fecha Creación"};
        modeloAlertas = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaAlertas = new JTable(modeloAlertas);
        tablaAlertas.setFont(new Font("Monospaced", Font.PLAIN, 12));
        tablaAlertas.setRowHeight(25);
        tablaAlertas.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        // Ajustar anchos
        tablaAlertas.getColumnModel().getColumn(0).setPreferredWidth(100);
        tablaAlertas.getColumnModel().getColumn(1).setPreferredWidth(80);
        tablaAlertas.getColumnModel().getColumn(2).setPreferredWidth(80);
        tablaAlertas.getColumnModel().getColumn(3).setPreferredWidth(100);
        tablaAlertas.getColumnModel().getColumn(4).setPreferredWidth(150);

        JScrollPane scrollAlertas = new JScrollPane(tablaAlertas);
        scrollAlertas.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                "Alertas Activas",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 14)
        ));

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnEliminarAlerta = new JButton("Eliminar Alerta Seleccionada");
        btnEliminarAlerta.addActionListener(e -> eliminarAlerta());
        panelBotones.add(btnEliminarAlerta);

        JLabel lblInfo = new JLabel("  Las alertas se eliminan automáticamente cuando se cumplen");
        lblInfo.setFont(new Font("Arial", Font.ITALIC, 11));
        lblInfo.setForeground(Color.GRAY);
        panelBotones.add(lblInfo);

        panel.add(panelFormulario, BorderLayout.NORTH);
        panel.add(scrollAlertas, BorderLayout.CENTER);
        panel.add(panelBotones, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearPanelNotificaciones() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        areaNotificaciones = new JTextArea();
        areaNotificaciones.setEditable(false);
        areaNotificaciones.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaNotificaciones.setLineWrap(true);
        areaNotificaciones.setWrapStyleWord(true);

        JScrollPane scrollNotificaciones = new JScrollPane(areaNotificaciones);
        scrollNotificaciones.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                "Historial de Notificaciones y Eventos",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 14)
        ));

        JButton btnLimpiar = new JButton("Limpiar Notificaciones");
        btnLimpiar.addActionListener(e -> {
            areaNotificaciones.setText("");
            agregarNotificacion("Historial limpiado");
        });

        JPanel panelBoton = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBoton.add(btnLimpiar);

        panel.add(scrollNotificaciones, BorderLayout.CENTER);
        panel.add(panelBoton, BorderLayout.SOUTH);

        return panel;
    }


    /**
     * Actualiza la tabla de cotizaciones con los datos recibidos del servidor.
     * Este método es invocado desde ImplCliente.notificarCotizaciones() cuando
     * el servidor envía actualizaciones de las cotizaciones.
     */
    public void actualizarCotizaciones(List<Cotizacion> cotizaciones) {
        SwingUtilities.invokeLater(() -> {
            modeloCotizaciones.setRowCount(0);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss dd/MM/yyyy");

            for (Cotizacion c : cotizaciones) {
                modeloCotizaciones.addRow(new Object[]{
                        c.getSimbolo(),
                        c.getNombre(),
                        String.format("%.2f", c.getPrecio()),
                        String.format("%.2f%%", c.getVariacion()),
                        c.getTimestamp().format(formatter)
                });
            }

            tablaCotizaciones.repaint();
            tablaCotizaciones.revalidate();

            agregarNotificacion("Cotizaciones actualizadas: " + cotizaciones.size() + " valores del IBEX-35");
        });
    }

    /**
     * Muestra una notificación cuando se cumple una alerta registrada.
     * Este método es invocado desde ImplCliente.notificarAlerta() cuando
     * el servidor detecta que se han cumplido las condiciones de una alerta.
     * Muestra un diálogo y elimina la alerta de la tabla.
     */
    public void mostrarNotificacionAlerta(Alerta alerta, Cotizacion cotizacion) {
        SwingUtilities.invokeLater(() -> {
            String tipoAccion = alerta.getTipo() == Alerta.TipoAlerta.COMPRA ? "COMPRAR" : "VENDER";

            String mensaje = String.format(
                    "ALERTA CUMPLIDA!\n\n" +
                            "Símbolo: %s (%s)\n" +
                            "Tipo: %s\n" +
                            "Umbral objetivo: %.2f€\n" +
                            "Precio actual: %.2f€\n" +
                            "Variación: %.2f%%\n\n" +
                            "Acción sugerida: %s",
                    cotizacion.getSimbolo(),
                    cotizacion.getNombre(),
                    alerta.getTipo(),
                    alerta.getUmbral(),
                    cotizacion.getPrecio(),
                    cotizacion.getVariacion(),
                    tipoAccion
            );

            agregarNotificacion("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            agregarNotificacion(mensaje.replace("\n", " | "));
            agregarNotificacion("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

            JOptionPane.showMessageDialog(this,
                    mensaje,
                    "Alerta Cumplida!",
                    JOptionPane.INFORMATION_MESSAGE);

            for (int i = 0; i < modeloAlertas.getRowCount(); i++) {
                String simboloTabla = (String) modeloAlertas.getValueAt(i, 1);
                String tipoTabla = (String) modeloAlertas.getValueAt(i, 2);

                if (simboloTabla.equals(alerta.getSimbolo()) &&
                        tipoTabla.equals(alerta.getTipo().toString())) {
                    modeloAlertas.removeRow(i);
                    agregarNotificacion("Alerta eliminada automáticamente tras cumplirse");
                    break;
                }
            }
        });
    }


    /**
     * Establece la referencia remota al servidor RMI.
     */
    public void setServidor(IntServidor servidor) {
        this.servidor = servidor;
    }

    /**
     * Establece la referencia remota del cliente y lo registra
     */
    public void setCliente(IntCliente cliente) {
        this.cliente = cliente;
        registrarCliente();
    }

    /**
     * Obtiene el identificador único del cliente asignado por el servidor.
     */
    public String getNombreUsuario() {
        return idCliente;
    }


    /**
     * Registra el cliente en el servidor RMI y actualiza el estado de la conexión.
     * Obtiene un identificador único del servidor y lo muestra en la interfaz.
     */
    private void registrarCliente() {
        try {
            if (servidor != null && cliente != null) {
                idCliente = servidor.registrarCliente(cliente);
                lblEstado.setText("Estado: Conectado - ID: " + idCliente.substring(0, 8) + "...");
                lblEstado.setForeground(new Color(0, 150, 0));
                agregarNotificacion("Cliente registrado correctamente en el servidor");
                agregarNotificacion("ID de cliente: " + idCliente);
            }
        } catch (RemoteException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al registrar cliente: " + e.getMessage(),
                    "Error de Conexión",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    /**
     * Copia los datos de la cotización seleccionada al formulario de alertas
     * y cambia a la pestaña de alertas para facilitar la creación de una nueva alerta.
     */
    private void crearAlertaDesdeSeleccion() {
        int filaSeleccionada = tablaCotizaciones.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione una cotización de la tabla",
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String simbolo = (String) tablaCotizaciones.getValueAt(filaSeleccionada, 0);
        String precioStr = (String) tablaCotizaciones.getValueAt(filaSeleccionada, 2);

        txtSimbolo.setText(simbolo);
        // Convertir el precio de punto a coma para formato europeo
        txtUmbral.setText(precioStr.replace(".", ","));

        Component[] components = getContentPane().getComponents();
        for (Component comp : components) {
            if (comp instanceof JTabbedPane) {
                ((JTabbedPane) comp).setSelectedIndex(1);
                break;
            }
        }

        agregarNotificacion("Datos copiados a formulario de alerta: " + simbolo);
    }

    /**
     * Verifica si un símbolo existe en las cotizaciones actuales.
     */
    private boolean existeSimbolo(String simbolo) {
        for (int i = 0; i < modeloCotizaciones.getRowCount(); i++) {
            String simboloTabla = (String) modeloCotizaciones.getValueAt(i, 0);
            if (simboloTabla.equalsIgnoreCase(simbolo)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Obtiene una lista de todos los símbolos disponibles en las cotizaciones actuales.
     */
    private String obtenerSimbolosDisponibles() {
        StringBuilder simbolos = new StringBuilder();
        for (int i = 0; i < modeloCotizaciones.getRowCount(); i++) {
            if (i > 0) simbolos.append(", ");
            simbolos.append(modeloCotizaciones.getValueAt(i, 0));
        }
        return simbolos.toString();
    }

    /**
     * Convierte una cadena con formato europeo (coma decimal) o inglés (punto decimal) a double.
     * Acepta tanto "3,50" como "3.50" y los convierte correctamente.
     */
    private double parsearNumeroEuropeo(String texto) throws NumberFormatException {
        // Eliminar espacios
        texto = texto.trim();

        // Reemplazar coma por punto para que Java lo pueda parsear
        texto = texto.replace(",", ".");

        // Parsear a double
        return Double.parseDouble(texto);
    }

    /**
     * Valida los datos del formulario, crea una nueva alerta y la envía al servidor.
     * Si la validación es exitosa, añade la alerta a la tabla local y limpia el formulario.
     */
    private void agregarAlerta() {
        try {
            String simbolo = txtSimbolo.getText().trim().toUpperCase();
            String umbralStr = txtUmbral.getText().trim();
            String tipoStr = (String) comboTipo.getSelectedItem();

            if (simbolo.isEmpty() || umbralStr.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Complete todos los campos (Símbolo y Umbral)",
                        "Campos Incompletos",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // VALIDACIÓN: Verificar si el símbolo existe en las cotizaciones
            if (modeloCotizaciones.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this,
                        "No hay cotizaciones disponibles.\n" +
                                "Por favor, espere a que el servidor envíe las cotizaciones actuales.",
                        "Sin Cotizaciones",
                        JOptionPane.WARNING_MESSAGE);
                agregarNotificacion("ERROR: Intento de crear alerta sin cotizaciones disponibles");
                return;
            }

            if (!existeSimbolo(simbolo)) {
                String simbolosDisponibles = obtenerSimbolosDisponibles();
                JOptionPane.showMessageDialog(this,
                        "El símbolo '" + simbolo + "' no existe en las cotizaciones actuales del IBEX-35.\n\n" +
                                "Símbolos disponibles:\n" + simbolosDisponibles,
                        "Símbolo No Válido",
                        JOptionPane.ERROR_MESSAGE);
                agregarNotificacion("ERROR: Símbolo inválido '" + simbolo + "' - no existe en cotizaciones");
                return;
            }

            // Parsear el umbral aceptando tanto coma como punto
            double umbral = parsearNumeroEuropeo(umbralStr);

            if (umbral <= 0) {
                JOptionPane.showMessageDialog(this,
                        "El umbral debe ser mayor que 0",
                        "Valor Inválido",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            Alerta.TipoAlerta tipo = tipoStr.equals("COMPRA") ?
                    Alerta.TipoAlerta.COMPRA : Alerta.TipoAlerta.VENTA;

            Alerta alerta = new Alerta(simbolo, tipo, umbral);

            if (!alerta.esValida()) {
                JOptionPane.showMessageDialog(this,
                        "La alerta no es válida. Verifique los datos.",
                        "Alerta Inválida",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            String idAlerta = servidor.añadirAlerta(idCliente, alerta);

            if (idAlerta != null) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss dd/MM/yyyy");

                modeloAlertas.addRow(new Object[]{
                        idAlerta.substring(0, 8) + "...",
                        simbolo,
                        tipo.toString(),
                        String.format("%.2f", umbral),
                        alerta.getFechaCreacion().format(formatter)
                });

                String descripcion = alerta.getDescripcion();
                agregarNotificacion("Alerta creada: " + descripcion);

                txtSimbolo.setText("");
                txtUmbral.setText("");

                JOptionPane.showMessageDialog(this,
                        "Alerta creada exitosamente:\n" + descripcion,
                        "Éxito",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Error al crear la alerta en el servidor",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "El umbral debe ser un número válido.\n" +
                            "Ejemplos: 3,50 o 3.50",
                    "Error de Formato",
                    JOptionPane.ERROR_MESSAGE);
        } catch (RemoteException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al crear alerta: " + e.getMessage(),
                    "Error de Conexión",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    /**
     * Elimina la alerta seleccionada de la tabla local tras confirmación del usuario.
     * Nota: La eliminación solo afecta a la interfaz local, no al servidor.
     */
    private void eliminarAlerta() {
        int filaSeleccionada = tablaAlertas.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione una alerta para eliminar",
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idAlerta = (String) tablaAlertas.getValueAt(filaSeleccionada, 0);
        String simbolo = (String) tablaAlertas.getValueAt(filaSeleccionada, 1);
        String tipo = (String) tablaAlertas.getValueAt(filaSeleccionada, 2);
        String umbral = (String) tablaAlertas.getValueAt(filaSeleccionada, 3);

        int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Eliminar alerta?\n" +
                        "Símbolo: " + simbolo + "\n" +
                        "Tipo: " + tipo + "\n" +
                        "Umbral: " + umbral + "€",
                "Confirmar Eliminación",
                JOptionPane.YES_NO_OPTION);

        if (confirmacion == JOptionPane.YES_OPTION) {
            modeloAlertas.removeRow(filaSeleccionada);
            agregarNotificacion("Alerta eliminada: " + simbolo + " " + tipo + " " + umbral + "€");
            agregarNotificacion("Nota: La alerta solo se elimina localmente. Considere implementar eliminación en servidor.");
        }
    }

    /**
     * Añade un mensaje al área de notificaciones con timestamp.
     * Se ejecuta en el hilo de eventos de Swing (EDT) para garantizar thread-safety.
     */
    private void agregarNotificacion(String mensaje) {
        SwingUtilities.invokeLater(() -> {
            String timestamp = new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date());
            areaNotificaciones.append("[" + timestamp + "] " + mensaje + "\n");
            areaNotificaciones.setCaretPosition(areaNotificaciones.getDocument().getLength());
        });
    }
}
