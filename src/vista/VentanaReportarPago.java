package vista;

import modelo.Compra;
import servicio.CompraServicio;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class VentanaReportarPago extends JFrame {

    private final CompraServicio servicio = new CompraServicio();

    public VentanaReportarPago() {

        setTitle("Registrar Pago de Boletas");
        setSize(500, 520);
        setLocationRelativeTo(null);
        setResizable(false);

        // Liberar reservas expiradas al abrir la ventana
        servicio.liberarReservasExpiradas();

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // ── Panel búsqueda ───────────────────────────────────────────────────
        JPanel panelBusqueda = new JPanel(new GridBagLayout());
        panelBusqueda.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 180)),
                "Buscar Reservas por Identificación",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12), new Color(60, 60, 180)));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(6, 6, 6, 6);
        g.weightx = 1.0;

        JTextField txtCedula = new JTextField();
        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.setBackground(new Color(60, 60, 200));
        btnBuscar.setForeground(Color.WHITE);

        g.gridx = 0; g.gridy = 0; g.gridwidth = 1;
        panelBusqueda.add(new JLabel("Número de Identificación:"), g);
        g.gridx = 1;
        panelBusqueda.add(txtCedula, g);
        g.gridx = 0; g.gridy = 1; g.gridwidth = 2;
        panelBusqueda.add(btnBuscar, g);

        // ── Panel reservas encontradas ───────────────────────────────────────
        JPanel panelReservas = new JPanel(new BorderLayout(5, 5));
        panelReservas.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 100, 0)),
                "Reservas Pendientes",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12), new Color(160, 80, 0)));

        String[] cols = {"Evento", "Localidad", "Boletas", "Total", "Reservada el"};
        javax.swing.table.DefaultTableModel tableModel =
                new javax.swing.table.DefaultTableModel(cols, 0) {
                    public boolean isCellEditable(int r, int c) { return false; }
                };
        JTable tabla = new JTable(tableModel);
        tabla.setRowHeight(24);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panelReservas.add(new JScrollPane(tabla), BorderLayout.CENTER);

        NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("es", "CO"));

        // Lista interna para mapear fila → Compra
        final List<Compra>[] listaRef = new List[]{null};

        btnBuscar.addActionListener(e -> {
            String cedula = txtCedula.getText().trim();
            if (cedula.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ingrese el número de identificación.",
                        "Campo requerido", JOptionPane.WARNING_MESSAGE);
                return;
            }
            servicio.liberarReservasExpiradas();
            List<Compra> reservas = servicio.buscarReservasPendientes(cedula);
            tableModel.setRowCount(0);
            listaRef[0] = reservas;
            if (reservas.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "No se encontraron reservas pendientes para la cédula: " + cedula +
                                "\n\nPosibles causas:\n  • No existen reservas con esa cédula\n  • Las reservas ya fueron pagadas o expiraron",
                        "Sin reservas", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            for (Compra c : reservas) {
                tableModel.addRow(new Object[]{
                        c.getEvento().getNombre(),
                        c.getZona().getNombre(),
                        c.getCantidad(),
                        "$" + fmt.format(c.getTotal()),
                        c.getFechaReserva().toString().replace("T", " ").substring(0, 16)
                });
            }
        });

        // ── Panel pago ───────────────────────────────────────────────────────
        JPanel panelPago = new JPanel(new GridBagLayout());
        panelPago.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(0, 140, 0)),
                "Registrar Pago",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12), new Color(0, 120, 0)));
        GridBagConstraints gp = new GridBagConstraints();
        gp.fill = GridBagConstraints.HORIZONTAL;
        gp.insets = new Insets(5, 6, 5, 6);
        gp.weightx = 1.0;

        JTextField txtComprobante = new JTextField();
        JTextField txtValorPagado = new JTextField();
        JLabel lblTotalReservas   = new JLabel("$0");
        lblTotalReservas.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblTotalReservas.setForeground(new Color(0, 100, 180));

        gp.gridx = 0; gp.gridy = 0; gp.gridwidth = 1;
        panelPago.add(new JLabel("Total a pagar (todas las reservas):"), gp);
        gp.gridx = 1; panelPago.add(lblTotalReservas, gp);

        gp.gridx = 0; gp.gridy = 1;
        panelPago.add(new JLabel("Número de Comprobante:"), gp);
        gp.gridx = 1; panelPago.add(txtComprobante, gp);

        gp.gridx = 0; gp.gridy = 2;
        panelPago.add(new JLabel("Valor Pagado ($):"), gp);
        gp.gridx = 1; panelPago.add(txtValorPagado, gp);

        // Actualizar total cuando se selecciona fila o se busca
        tabla.getSelectionModel().addListSelectionListener(ev -> {
            if (listaRef[0] == null) return;
            double total = 0;
            int[] filas = tabla.getSelectedRows();
            if (filas.length == 0) {
                // Suma todo si no hay selección
                for (Compra c : listaRef[0]) total += c.getTotal();
            } else {
                for (int f : filas) if (f < listaRef[0].size()) total += listaRef[0].get(f).getTotal();
            }
            lblTotalReservas.setText("$" + fmt.format(total));
        });

        // Actualizar total al llenar la tabla
        tableModel.addTableModelListener(ev -> {
            if (listaRef[0] == null) return;
            double total = listaRef[0].stream().mapToDouble(Compra::getTotal).sum();
            lblTotalReservas.setText("$" + fmt.format(total));
        });

        JButton btnPagar = new JButton("Confirmar Pago");
        btnPagar.setBackground(new Color(0, 150, 0));
        btnPagar.setForeground(Color.WHITE);
        btnPagar.setFont(new Font("SansSerif", Font.BOLD, 13));
        gp.gridx = 0; gp.gridy = 3; gp.gridwidth = 2;
        panelPago.add(btnPagar, gp);

        btnPagar.addActionListener(e -> {
            if (listaRef[0] == null || listaRef[0].isEmpty()) {
                JOptionPane.showMessageDialog(this, "Primero busque las reservas con la cédula.",
                        "Sin reservas", JOptionPane.WARNING_MESSAGE); return;
            }
            if (txtComprobante.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ingrese el número de comprobante.",
                        "Campo requerido", JOptionPane.WARNING_MESSAGE); return;
            }
            if (txtValorPagado.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ingrese el valor pagado.",
                        "Campo requerido", JOptionPane.WARNING_MESSAGE); return;
            }

            double valorIngresado;
            try {
                valorIngresado = Double.parseDouble(txtValorPagado.getText().trim().replace(".", "").replace(",", "."));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "El valor ingresado no es un número válido.",
                        "Valor inválido", JOptionPane.WARNING_MESSAGE); return;
            }

            double totalEsperado = listaRef[0].stream().mapToDouble(Compra::getTotal).sum();

            if (Math.abs(valorIngresado - totalEsperado) > 1.0) {
                JOptionPane.showMessageDialog(this,
                        "El valor pagado no coincide con el total de las reservas.\n\n" +
                                "Total esperado : $" + fmt.format(totalEsperado) + "\n" +
                                "Valor ingresado: $" + fmt.format(valorIngresado),
                        "Valor incorrecto", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String comprobante = txtComprobante.getText().trim();
            for (Compra c : listaRef[0]) {
                c.pagar(comprobante);
            }

            JOptionPane.showMessageDialog(this,
                    "Pago registrado exitosamente\n\n" +
                            "Comprobante: " + comprobante + "\n" +
                            "Total pagado: $" + fmt.format(totalEsperado) + "\n" +
                            "Boletas asignadas al comprador.",
                    "Pago Exitoso", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        });

        mainPanel.add(panelBusqueda, BorderLayout.NORTH);
        mainPanel.add(panelReservas, BorderLayout.CENTER);
        mainPanel.add(panelPago,     BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);
    }
}
