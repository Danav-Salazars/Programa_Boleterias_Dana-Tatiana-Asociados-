package vista;

import modelo.*;
import persistencia.BaseDatos;

import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;

public class VentanaReservarBoleta extends JFrame {

    private static final String[] METODOS_PAGO = {
            "Seleccione método de pago...",
            "Tarjeta de Crédito",
            "Tarjeta de Débito",
            "PSE"
    };

    public VentanaReservarBoleta() {

        setTitle("Reservar / Comprar Boleta");
        setSize(480, 560);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill      = GridBagConstraints.HORIZONTAL;
        gbc.insets    = new Insets(5, 4, 5, 4);
        gbc.weightx   = 1.0;

        // ── Título ─────────────────────────────────────────────────────────
        JLabel lblTitulo = new JLabel("Compra / Reserva de Boletas", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(lblTitulo, gbc);
        gbc.gridwidth = 1;

        // ── Número de identificación ────────────────────────────────────────
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Número de Identificación:"), gbc);
        JTextField txtCedula = new JTextField();
        gbc.gridx = 1;
        panel.add(txtCedula, gbc);

        // ── Nombre del comprador ────────────────────────────────────────────
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Nombre del Comprador:"), gbc);
        JTextField txtNombre = new JTextField();
        gbc.gridx = 1;
        panel.add(txtNombre, gbc);

        // ── Seleccionar evento (muestra tipo + nombre + fecha) ──────────────
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Evento Disponible:"), gbc);
        JComboBox<Evento> comboEvento =
                new JComboBox<>(BaseDatos.eventos.toArray(new Evento[0]));
        gbc.gridx = 1;
        panel.add(comboEvento, gbc);

        // ── Tipo de evento (solo lectura, se rellena automáticamente) ───────
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Tipo de Evento:"), gbc);
        JTextField txtTipoEvento = new JTextField();
        txtTipoEvento.setEditable(false);
        txtTipoEvento.setBackground(new Color(240, 240, 240));
        gbc.gridx = 1;
        panel.add(txtTipoEvento, gbc);

        // ── Nombre del evento (solo lectura, se rellena automáticamente) ────
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("Nombre del Evento:"), gbc);
        JTextField txtNombreEvento = new JTextField();
        txtNombreEvento.setEditable(false);
        txtNombreEvento.setBackground(new Color(240, 240, 240));
        gbc.gridx = 1;
        panel.add(txtNombreEvento, gbc);

        // Rellena automáticamente tipo y nombre al cambiar el combo
        comboEvento.addActionListener(e -> {
            Evento sel = (Evento) comboEvento.getSelectedItem();
            if (sel != null) {
                txtTipoEvento.setText(sel.getTipoEvento());
                txtNombreEvento.setText(sel.getNombre());
            }
        });
        // Dispara el evento inicial
        if (comboEvento.getItemCount() > 0) {
            Evento primer = (Evento) comboEvento.getSelectedItem();
            if (primer != null) {
                txtTipoEvento.setText(primer.getTipoEvento());
                txtNombreEvento.setText(primer.getNombre());
            }
        }

        // ── Localidad ──────────────────────────────────────────────────────
        gbc.gridx = 0; gbc.gridy = 6;
        panel.add(new JLabel("Localidad:"), gbc);
        String[] opcionesLocalidad = {
                "Seleccione localidad...",
                "Localidad A — $200.000",
                "Localidad B — $100.000",
                "Localidad C — $50.000"
        };
        JComboBox<String> comboLocalidad = new JComboBox<>(opcionesLocalidad);
        gbc.gridx = 1;
        panel.add(comboLocalidad, gbc);

        // ── Número de boletas ───────────────────────────────────────────────
        gbc.gridx = 0; gbc.gridy = 7;
        panel.add(new JLabel("Número de Boletas:"), gbc);
        JSpinner spinnerCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        gbc.gridx = 1;
        panel.add(spinnerCantidad, gbc);

        // ── Método de pago ──────────────────────────────────────────────────
        gbc.gridx = 0; gbc.gridy = 8;
        panel.add(new JLabel("Método de Pago:"), gbc);
        JComboBox<String> comboPago = new JComboBox<>(METODOS_PAGO);
        gbc.gridx = 1;
        panel.add(comboPago, gbc);

        // ── Total (informativo) ─────────────────────────────────────────────
        gbc.gridx = 0; gbc.gridy = 9;
        panel.add(new JLabel("Total a Pagar:"), gbc);
        JLabel lblTotal = new JLabel("$0");
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTotal.setForeground(new Color(0, 120, 0));
        gbc.gridx = 1;
        panel.add(lblTotal, gbc);

        // Recalcula total cuando cambia localidad o cantidad
        Runnable recalcularTotal = () -> {
            int idx = comboLocalidad.getSelectedIndex();
            double precio = 0;
            if      (idx == 1) precio = 200000;
            else if (idx == 2) precio = 100000;
            else if (idx == 3) precio = 50000;
            int cant = (int) spinnerCantidad.getValue();
            NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("es","CO"));
            lblTotal.setText("$" + fmt.format(precio * cant));
        };
        comboLocalidad.addActionListener(e -> recalcularTotal.run());
        spinnerCantidad.addChangeListener(e -> recalcularTotal.run());

        // ── Botón Reservar ──────────────────────────────────────────────────
        JButton btnReservar = new JButton("Confirmar Reserva / Compra");
        btnReservar.setBackground(new Color(0, 100, 180));
        btnReservar.setForeground(Color.WHITE);
        btnReservar.setFont(new Font("SansSerif", Font.BOLD, 13));
        gbc.gridx = 0; gbc.gridy = 10; gbc.gridwidth = 2;
        panel.add(btnReservar, gbc);

        btnReservar.addActionListener(e -> {

            // ── Validaciones ────────────────────────────────────────────────
            if (txtCedula.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Ingrese el número de identificación.", "Campo requerido",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (txtNombre.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Ingrese el nombre del comprador.", "Campo requerido",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (comboEvento.getItemCount() == 0 || comboEvento.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this,
                        "No hay eventos disponibles.", "Sin eventos",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (comboLocalidad.getSelectedIndex() == 0) {
                JOptionPane.showMessageDialog(this,
                        "Seleccione una localidad.", "Campo requerido",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (comboPago.getSelectedIndex() == 0) {
                JOptionPane.showMessageDialog(this,
                        "Seleccione un método de pago.", "Campo requerido",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            Evento evento = (Evento) comboEvento.getSelectedItem();
            int idxLocalidad = comboLocalidad.getSelectedIndex() - 1; // 0=A,1=B,2=C
            Zona zona = evento.getZonas().get(idxLocalidad);
            int cantidad = (int) spinnerCantidad.getValue();
            String metodoPago = (String) comboPago.getSelectedItem();

            if (zona.getDisponibles() < cantidad) {
                JOptionPane.showMessageDialog(this,
                        "No hay suficientes boletas disponibles en " + zona.getNombre() +
                                ".\nDisponibles: " + zona.getDisponibles(),
                        "Sin disponibilidad", JOptionPane.WARNING_MESSAGE);
                return;
            }

            zona.reservar(cantidad);

            Compra compra = new Compra(
                    txtCedula.getText().trim(),
                    txtNombre.getText().trim(),
                    evento,
                    zona,
                    cantidad,
                    metodoPago
            );

            BaseDatos.compras.add(compra);

            NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("es","CO"));
            JOptionPane.showMessageDialog(this,
                    "✅ Reserva registrada exitosamente\n\n" +
                            "Comprador : " + compra.getComprador() + "\n" +
                            "Cédula    : " + compra.getCedula() + "\n" +
                            "Evento    : " + evento.getNombre() + "\n" +
                            "Tipo      : " + evento.getTipoEvento() + "\n" +
                            "Localidad : " + zona.getNombre() + "\n" +
                            "Boletas   : " + cantidad + "\n" +
                            "Método    : " + metodoPago + "\n" +
                            "Total     : $" + fmt.format(compra.getTotal()),
                    "Reserva Exitosa", JOptionPane.INFORMATION_MESSAGE);

            dispose();
        });

        add(new JScrollPane(panel));
        setVisible(true);
    }
}