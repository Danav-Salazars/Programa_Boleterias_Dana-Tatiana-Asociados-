package vista;

import modelo.*;
import persistencia.BaseDatos;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;

public class VentanaReservarBoleta extends JFrame {

    private static final int MAX_BOLETAS_TOTAL = 10;

    private static final String[] METODOS_PAGO = {
            "Seleccione método de pago...",
            "Tarjeta de Crédito",
            "Tarjeta de Débito",
            "PSE"
    };

    private final int[] seleccionados = {0, 0, 0};

    /** Constructor desde menú principal — sin evento preseleccionado */
    public VentanaReservarBoleta() {
        this(null);
    }

    /** Constructor desde VentanaEventosDisponibles — con evento preseleccionado */
    public VentanaReservarBoleta(Evento eventoPreseleccionado) {

        setTitle("Reservar / Comprar Boleta");
        setExtendedState(JFrame.MAXIMIZED_BOTH); // abre maximizada
        setMinimumSize(new Dimension(760, 700));  // mínimo para que no se comprima
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // ── Datos del comprador ──────────────────────────────────────────────
        JPanel panelDatos = new JPanel(new GridBagLayout());
        panelDatos.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(100, 100, 200)),
                "Datos del Comprador y Evento",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12), new Color(60, 60, 180)));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 6, 4, 6);
        g.weightx = 1.0;

        JTextField txtCedula = new JTextField();
        JTextField txtNombre = new JTextField();
        JComboBox<Evento> comboEvento = new JComboBox<>(BaseDatos.eventos.toArray(new Evento[0]));
        JTextField txtTipo = new JTextField(); txtTipo.setEditable(false);
        txtTipo.setBackground(new Color(240, 240, 250));
        JTextField txtNombreEvento = new JTextField(); txtNombreEvento.setEditable(false);
        txtNombreEvento.setBackground(new Color(240, 240, 250));
        JComboBox<String> comboPago = new JComboBox<>(METODOS_PAGO);

        addRow(panelDatos, g, 0, "Número de Identificación:", txtCedula);
        addRow(panelDatos, g, 1, "Nombre del Comprador:",    txtNombre);
        addRow(panelDatos, g, 2, "Evento Disponible:",       comboEvento);
        addRow(panelDatos, g, 3, "Tipo de Evento:",          txtTipo);
        addRow(panelDatos, g, 4, "Nombre del Evento:",       txtNombreEvento);
        addRow(panelDatos, g, 5, "Método de Pago:",          comboPago);

        comboEvento.addActionListener(e -> {
            Evento sel = (Evento) comboEvento.getSelectedItem();
            if (sel != null) {
                txtTipo.setText(sel.getTipoEvento());
                txtNombreEvento.setText(sel.getNombre());
            }
        });

        // Si viene preseleccionado desde la ventana de eventos, seleccionarlo
        if (eventoPreseleccionado != null) {
            comboEvento.setSelectedItem(eventoPreseleccionado);
        }
        if (comboEvento.getItemCount() > 0) {
            Evento p = (Evento) comboEvento.getSelectedItem();
            if (p != null) { txtTipo.setText(p.getTipoEvento()); txtNombreEvento.setText(p.getNombre()); }
        }

        // ── Mapa de localidades tipo cine — 20 sillas por zona (4×5) ─────────
        JPanel panelCine = new JPanel(new BorderLayout(5, 8));
        panelCine.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 100, 0)),
                "Selección de Localidades  (máximo " + MAX_BOLETAS_TOTAL + " boletas en total)",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12), new Color(160, 80, 0)));

        JLabel lblEscenario = new JLabel("★  ESCENARIO  ★", SwingConstants.CENTER);
        lblEscenario.setOpaque(true);
        lblEscenario.setBackground(new Color(30, 30, 30));
        lblEscenario.setForeground(Color.WHITE);
        lblEscenario.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblEscenario.setBorder(BorderFactory.createEmptyBorder(7, 0, 7, 0));
        panelCine.add(lblEscenario, BorderLayout.NORTH);

        JPanel panelZonas = new JPanel(new GridLayout(3, 1, 0, 8));
        panelZonas.setBackground(new Color(30, 30, 30));
        panelZonas.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JLabel lblTotalSel = new JLabel("Boletas seleccionadas: 0 / " + MAX_BOLETAS_TOTAL, SwingConstants.CENTER);
        lblTotalSel.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblTotalSel.setForeground(new Color(0, 140, 0));

        JLabel lblTotal = new JLabel("Total a Pagar: $0", SwingConstants.CENTER);
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTotal.setForeground(new Color(0, 100, 180));

        NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("es", "CO"));

        String[] nombres = {"Localidad A", "Localidad B", "Localidad C"};
        double[] precios = {200000, 100000, 50000};
        Color[]  colores = {new Color(180, 30, 30), new Color(30, 100, 180), new Color(30, 150, 60)};
        // 20 sillas por zona: 4 filas × 5 columnas
        int FILAS = 4, COLS = 5, SILLAS_POR_ZONA = FILAS * COLS;

        for (int z = 0; z < 3; z++) {
            final int zona = z;
            JPanel panelZona = new JPanel(new BorderLayout(4, 4));
            panelZona.setBackground(new Color(40, 40, 40));
            panelZona.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));

            JLabel lblZona = new JLabel(
                    nombres[z] + "  —  $" + fmt.format(precios[z]) + " c/u   [" + SILLAS_POR_ZONA + " sillas]",
                    SwingConstants.CENTER);
            lblZona.setForeground(colores[z].brighter());
            lblZona.setFont(new Font("SansSerif", Font.BOLD, 11));
            panelZona.add(lblZona, BorderLayout.NORTH);

            JPanel grilla = new JPanel(new GridLayout(FILAS, COLS, 3, 3));
            grilla.setBackground(new Color(40, 40, 40));

            for (int s = 0; s < SILLAS_POR_ZONA; s++) {
                JToggleButton btn = new JToggleButton("[ ]");
                btn.setFont(new Font("SansSerif", Font.BOLD, 10));
                btn.setPreferredSize(new Dimension(46, 30));
                btn.setBackground(colores[z].darker());
                btn.setForeground(Color.WHITE);
                btn.setFocusPainted(false);
                btn.setBorder(BorderFactory.createLineBorder(colores[z], 1));
                btn.setToolTipText(nombres[z] + " — $" + fmt.format(precios[z]));

                btn.addActionListener(e -> {
                    int totalActual = seleccionados[0] + seleccionados[1] + seleccionados[2];
                    if (btn.isSelected()) {
                        if (totalActual >= MAX_BOLETAS_TOTAL) {
                            btn.setSelected(false);
                            JOptionPane.showMessageDialog(VentanaReservarBoleta.this,
                                    "No puede seleccionar más de " + MAX_BOLETAS_TOTAL + " boletas en total.",
                                    "Límite alcanzado", JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                        seleccionados[zona]++;
                        btn.setBackground(Color.ORANGE);
                        btn.setForeground(Color.BLACK);
                        btn.setText("[X]");
                    } else {
                        seleccionados[zona]--;
                        btn.setBackground(colores[zona].darker());
                        btn.setForeground(Color.WHITE);
                        btn.setText("[ ]");
                    }
                    int tot = seleccionados[0] + seleccionados[1] + seleccionados[2];
                    lblTotalSel.setText("Boletas seleccionadas: " + tot + " / " + MAX_BOLETAS_TOTAL);
                    lblTotalSel.setForeground(tot >= MAX_BOLETAS_TOTAL ? Color.RED : new Color(0, 140, 0));
                    double monto = seleccionados[0]*precios[0] + seleccionados[1]*precios[1] + seleccionados[2]*precios[2];
                    lblTotal.setText("Total a Pagar: $" + fmt.format(monto));
                });
                grilla.add(btn);
            }
            panelZona.add(grilla, BorderLayout.CENTER);
            panelZonas.add(panelZona);
        }

        panelCine.add(panelZonas, BorderLayout.CENTER);
        JPanel panelInfo = new JPanel(new GridLayout(2, 1, 0, 2));
        panelInfo.add(lblTotalSel);
        panelInfo.add(lblTotal);
        panelCine.add(panelInfo, BorderLayout.SOUTH);

        // ── Botón confirmar ──────────────────────────────────────────────────
        JButton btnReservar = new JButton("Confirmar Reserva / Compra");
        btnReservar.setBackground(new Color(0, 100, 180));
        btnReservar.setForeground(Color.WHITE);
        btnReservar.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnReservar.setPreferredSize(new Dimension(0, 42));

        btnReservar.addActionListener(e -> {
            if (txtCedula.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ingrese el número de identificación.", "Campo requerido", JOptionPane.WARNING_MESSAGE); return;
            }
            if (txtNombre.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ingrese el nombre del comprador.", "Campo requerido", JOptionPane.WARNING_MESSAGE); return;
            }
            if (comboEvento.getItemCount() == 0 || comboEvento.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "No hay eventos disponibles.", "Sin eventos", JOptionPane.WARNING_MESSAGE); return;
            }
            if (comboPago.getSelectedIndex() == 0) {
                JOptionPane.showMessageDialog(this, "Seleccione un método de pago.", "Campo requerido", JOptionPane.WARNING_MESSAGE); return;
            }
            int totalSel = seleccionados[0] + seleccionados[1] + seleccionados[2];
            if (totalSel == 0) {
                JOptionPane.showMessageDialog(this, "Seleccione al menos una boleta en el mapa.", "Sin boletas", JOptionPane.WARNING_MESSAGE); return;
            }

            Evento evento = (Evento) comboEvento.getSelectedItem();
            String cedula = txtCedula.getText().trim();
            String nombre = txtNombre.getText().trim();
            String metodo = (String) comboPago.getSelectedItem();

            for (int z = 0; z < 3; z++) {
                if (seleccionados[z] > 0) {
                    Zona zona = evento.getZonas().get(z);
                    if (zona.getDisponibles() < seleccionados[z]) {
                        JOptionPane.showMessageDialog(this,
                                "No hay suficientes boletas en " + zona.getNombre() +
                                        ".\nDisponibles: " + zona.getDisponibles(),
                                "Sin disponibilidad", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }

            StringBuilder resumen = new StringBuilder("Reserva registrada exitosamente\n\n");
            resumen.append("Comprador : ").append(nombre).append("\n");
            resumen.append("Cedula    : ").append(cedula).append("\n");
            resumen.append("Evento    : ").append(evento.getNombre()).append("\n");
            resumen.append("Metodo    : ").append(metodo).append("\n\n");

            double montoTotal = 0;
            for (int z = 0; z < 3; z++) {
                if (seleccionados[z] > 0) {
                    Zona zona = evento.getZonas().get(z);
                    zona.reservar(seleccionados[z]);
                    Compra compra = new Compra(cedula, nombre, evento, zona, seleccionados[z], metodo);
                    BaseDatos.compras.add(compra);
                    montoTotal += compra.getTotal();
                    resumen.append("  - ").append(zona.getNombre()).append(": ").append(seleccionados[z])
                            .append(" boleta(s)  -> $").append(fmt.format(compra.getTotal())).append("\n");
                }
            }
            resumen.append("\nTOTAL     : $").append(fmt.format(montoTotal));
            resumen.append("\n\nRecuerde pagar en las proximas ").append(util.Configuracion.horasReserva()).append(" horas.");

            JOptionPane.showMessageDialog(this, resumen.toString(), "Reserva Exitosa", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        });

        mainPanel.add(panelDatos,  BorderLayout.NORTH);
        mainPanel.add(panelCine,   BorderLayout.CENTER);
        mainPanel.add(btnReservar, BorderLayout.SOUTH);

        add(new JScrollPane(mainPanel));
        setVisible(true);
    }

    private void addRow(JPanel p, GridBagConstraints g, int row, String label, JComponent comp) {
        g.gridx = 0; g.gridy = row; g.gridwidth = 1;
        p.add(new JLabel(label), g);
        g.gridx = 1;
        p.add(comp, g);
    }
}
