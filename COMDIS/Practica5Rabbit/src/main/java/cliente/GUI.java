// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

package cliente;

import comun.Alerta;
import comun.NotificacionAlerta;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class GUI extends JFrame {
    private final Cliente cliente;

    // Formulario
    private final JTextField txtValor = new JTextField();
    private final JComboBox<String> cmbTipo = new JComboBox<>(new String[]{"COMPRA", "VENTA"});
    private final JTextField txtUmbral = new JTextField();
    private final JButton btnCrear = new JButton("Crear alerta");

    // Modelos
    private final ModeloTablaAlerta alertModel = new ModeloTablaAlerta();
    private final ModeloTablaNotificacion notifModel = new ModeloTablaNotificacion();

    // Vistas
    private final JTable tblAlertas = new JTable(alertModel);
    private final JTable tblNotifs = new JTable(notifModel);

    private final JLabel lblEstado = new JLabel(" ");

    private final BandejaNotificacion tray = new BandejaNotificacion();

    public GUI(Cliente cliente) {
        super("Cliente de Alertas Financieras");
        this.cliente = cliente;

        buildUI();
        wireEvents();

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(900, 580));
        setLocationRelativeTo(null);

        // Estado inicial
        lblEstado.setText("Conectado. Cola: " + cliente.getColaNotificaciones());
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        setContentPane(root);

        JPanel header = new JPanel(new GridLayout(0, 1));
        header.add(new JLabel("ID Cliente: " + cliente.getClientId()));
        header.add(new JLabel("Cola de notificaciones: " + cliente.getColaNotificaciones()));
        root.add(header, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        split.setResizeWeight(0.35);
        root.add(split, BorderLayout.CENTER);

        // Parte superior: formulario + tabla de alertas
        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.add(buildFormPanel(), BorderLayout.NORTH);
        tblAlertas.setFillsViewportHeight(true);
        JScrollPane spAlertas = new JScrollPane(tblAlertas);
        spAlertas.setBorder(BorderFactory.createTitledBorder("Alertas creadas (local)"));
        top.add(spAlertas, BorderLayout.CENTER);
        split.setTopComponent(top);

        // Parte inferior: tabla de notificaciones
        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        tblNotifs.setFillsViewportHeight(true);
        tblNotifs.setAutoCreateRowSorter(true);
        JScrollPane spNotifs = new JScrollPane(tblNotifs);
        spNotifs.setBorder(BorderFactory.createTitledBorder("Notificaciones recibidas"));
        bottom.add(spNotifs, BorderLayout.CENTER);
        split.setBottomComponent(bottom);

        // Barra de estado
        lblEstado.setForeground(new Color(0x2D6A4F));
        root.add(lblEstado, BorderLayout.SOUTH);
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;

        int row = 0;
        c.gridx = 0; c.gridy = row;
        form.add(new JLabel("Valor (ej: BBVA, TEF, SAN):"), c);
        c.gridx = 1; c.gridy = row; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1.0;
        form.add(txtValor, c);

        row++;
        c.gridx = 0; c.gridy = row; c.fill = GridBagConstraints.NONE; c.weightx = 0;
        form.add(new JLabel("Tipo:"), c);
        c.gridx = 1; c.gridy = row; c.fill = GridBagConstraints.HORIZONTAL;
        form.add(cmbTipo, c);

        row++;
        c.gridx = 0; c.gridy = row;
        form.add(new JLabel("Umbral (€):"), c);
        c.gridx = 1; c.gridy = row; c.fill = GridBagConstraints.HORIZONTAL;
        txtUmbral.setToolTipText("Introduce un número (ej: 12.35)");
        form.add(txtUmbral, c);

        row++;
        c.gridx = 0; c.gridy = row; c.gridwidth = 2; c.anchor = GridBagConstraints.WEST;
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(btnCrear);
        form.add(buttons, c);

        return form;
    }

    private void wireEvents() {
        btnCrear.addActionListener(e -> onCrearAlerta());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                cliente.cerrar();
            }
        });

        cliente.addNotificationListener(notif ->
                SwingUtilities.invokeLater(() -> onNotificacion(notif)));
    }

    private void onCrearAlerta() {
        String valor = txtValor.getText().trim();
        String tipo = (String) cmbTipo.getSelectedItem();
        String umbralStr = txtUmbral.getText().trim();

        if (valor.isEmpty()) {
            showError("Debe ingresar un valor (ej: BBVA, TEF, SAN).");
            return;
        }
        if (umbralStr.isEmpty()) {
            showError("Debe ingresar un umbral (ej: 10.5).");
            return;
        }

        double umbral;
        try {
            umbral = Double.parseDouble(umbralStr.replace(',', '.'));
        } catch (NumberFormatException ex) {
            showError("Umbral inválido. Use un número (ej: 9.75).");
            return;
        }
        if (umbral <= 0) {
            showError("El umbral debe ser mayor que 0.");
            return;
        }

        try {
            cliente.crearAlerta(valor, tipo, umbral);
            alertModel.addAlerta(new Alerta(
                    cliente.getClientId(),
                    valor.toUpperCase(),
                    tipo.toUpperCase(),
                    umbral,
                    cliente.getColaNotificaciones()
            ));
            showInfo("Alerta creada para " + valor.toUpperCase() + " (" + tipo + " " + umbral + "€).");
            txtValor.setText("");
            txtUmbral.setText("");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void onNotificacion(NotificacionAlerta notif) {
        String nombreValor;
        try {
            nombreValor = notif.getCotizacion().getNombre();
        } catch (NoSuchMethodError | Exception ignore) {
            nombreValor = "VALOR";
        }

        notifModel.addNotificacion(notif);
        Toolkit.getDefaultToolkit().beep();

        tray.notify(
                "Alerta " + notif.getAlerta().getTipo(),
                nombreValor + " @ " + notif.getCotizacion().getPrecio() + "€  (umbral: " + notif.getAlerta().getUmbral() + "€)"
        );

        JOptionPane.showMessageDialog(
                this,
                "¡ALERTA DISPARADA!\n" +
                        "Valor: " + nombreValor + "\n" +
                        "Precio: " + notif.getCotizacion().getPrecio() + "€\n" +
                        "Variación: " + notif.getCotizacion().getVariacion() + "\n" +
                        "Tipo: " + notif.getAlerta().getTipo() + "\n" +
                        "Umbral: " + notif.getAlerta().getUmbral() + "€",
                "Alerta",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void showInfo(String msg) {
        lblEstado.setForeground(new Color(0x2D6A4F));
        lblEstado.setText(msg);
    }

    private void showError(String msg) {
        lblEstado.setForeground(new Color(0xB00020));
        lblEstado.setText(msg);
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
