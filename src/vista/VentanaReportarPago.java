package vista;

import modelo.Compra;
import servicio.CompraServicio;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

import static vista.VentanaPrincipal.*;
import static vista.VentanaCrearEvento.*;

public class VentanaReportarPago extends JFrame {

    private final CompraServicio servicio = new CompraServicio();

    public VentanaReportarPago() {
        setTitle("TicketApp — Reportar Pago");
        setSize(560, 580);
        setLocationRelativeTo(null);
        setResizable(false);

        servicio.liberarReservasExpiradas();

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(COLOR_FONDO);
        root.add(crearHeader("💳  Reportar Pago", "Ingresa tu identificación para confirmar el pago"), BorderLayout.NORTH);

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setBackground(COLOR_FONDO);
        centro.setBorder(new EmptyBorder(20, 30, 20, 30));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1.0; g.gridx = 0; g.gridwidth = 2;

        // Búsqueda
        JTextField txtCedula = campo("Ingrese su número de identificación");
        JButton btnBuscar = botonPrimario("Buscar Reservas", COLOR_ACENTO);
        btnBuscar.setPreferredSize(new Dimension(0, 40));

        g.gridy = 0; g.insets = new Insets(0,0,4,0);
        centro.add(etiqueta("Número de Identificación"), g);
        g.gridy = 1; g.insets = new Insets(0,0,10,0);
        centro.add(txtCedula, g);
        g.gridy = 2; g.insets = new Insets(0,0,18,0);
        centro.add(btnBuscar, g);

        // Tabla reservas
        String[] cols = {"Evento", "Localidad", "Boletas", "Total", "Reservada el"};
        DefaultTableModel tm = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabla = new JTable(tm);
        tabla.setRowHeight(30); tabla.setBackground(COLOR_CARD); tabla.setForeground(COLOR_TEXTO);
        tabla.setSelectionBackground(COLOR_ACENTO); tabla.setSelectionForeground(Color.WHITE);
        tabla.setGridColor(COLOR_BORDE); tabla.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabla.getTableHeader().setBackground(new Color(18,24,50));
        tabla.getTableHeader().setForeground(COLOR_SUBTEXTO);
        tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setPreferredSize(new Dimension(0, 140));
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDE));
        scroll.getViewport().setBackground(COLOR_CARD);
        g.gridy = 3; g.insets = new Insets(0,0,18,0);
        centro.add(scroll, g);

        NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("es","CO"));
        final List<Compra>[] lRef = new List[]{null};

        // Panel pago
        JLabel lblTotalRes = new JLabel("$0");
        lblTotalRes.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTotalRes.setForeground(COLOR_ACENTO);

        JTextField txtComp = campo("Número de comprobante");
        JTextField txtValor = campo("Valor pagado (ej: 350000)");

        g.gridy = 4; g.insets = new Insets(0,0,4,0);
        centro.add(etiqueta("Total a Pagar"), g);
        g.gridy = 5; g.insets = new Insets(0,0,14,0);
        centro.add(lblTotalRes, g);
        g.gridy = 6; g.insets = new Insets(0,0,4,0);
        centro.add(etiqueta("Número de Comprobante"), g);
        g.gridy = 7; g.insets = new Insets(0,0,10,0);
        centro.add(txtComp, g);
        g.gridy = 8; g.insets = new Insets(0,0,4,0);
        centro.add(etiqueta("Valor Pagado ($)"), g);
        g.gridy = 9; g.insets = new Insets(0,0,0,0);
        centro.add(txtValor, g);

        btnBuscar.addActionListener(e -> {
            String ced = txtCedula.getText().trim();
            if (ced.isEmpty()) { mostrarError(this,"Ingrese identificación."); return; }
            servicio.liberarReservasExpiradas();
            List<Compra> res = servicio.buscarReservasPendientes(ced);
            tm.setRowCount(0); lRef[0] = res;
            if (res.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "No hay reservas pendientes para: " + ced +
                                "\n\nPuede que ya estén pagadas o hayan expirado.",
                        "Sin reservas", JOptionPane.INFORMATION_MESSAGE);
                lblTotalRes.setText("$0"); return;
            }
            for (Compra c : res) {
                tm.addRow(new Object[]{
                        c.getEvento().getNombre(), c.getZona().getNombre(), c.getCantidad(),
                        "$" + fmt.format(c.getTotal()),
                        c.getFechaReserva().toString().replace("T"," ").substring(0,16)
                });
            }
            double tot = res.stream().mapToDouble(Compra::getTotal).sum();
            lblTotalRes.setText("$" + fmt.format(tot));
        });

        tm.addTableModelListener(e -> {
            if (lRef[0]==null) return;
            double t = lRef[0].stream().mapToDouble(Compra::getTotal).sum();
            lblTotalRes.setText("$" + fmt.format(t));
        });

        JButton btnPagar = botonPrimario("✅  Confirmar Pago", COLOR_VERDE);
        JPanel sur = new JPanel(new BorderLayout());
        sur.setBackground(COLOR_CARD);
        sur.setBorder(new EmptyBorder(12,30,12,30));
        sur.add(btnPagar);

        btnPagar.addActionListener(e -> {
            if (lRef[0]==null||lRef[0].isEmpty()) { mostrarError(this,"Primero busca tus reservas."); return; }
            if (txtComp.getText().trim().isEmpty()) { mostrarError(this,"Ingrese número de comprobante."); return; }
            if (txtValor.getText().trim().isEmpty()) { mostrarError(this,"Ingrese el valor pagado."); return; }
            double val;
            try { val = Double.parseDouble(txtValor.getText().trim().replace(".","").replace(",",".")); }
            catch (NumberFormatException ex) { mostrarError(this,"Valor inválido."); return; }
            double esperado = lRef[0].stream().mapToDouble(Compra::getTotal).sum();
            if (Math.abs(val-esperado)>1.0) {
                JOptionPane.showMessageDialog(this,
                        "El valor no coincide.\n\nEsperado : $"+fmt.format(esperado)+"\nIngresado: $"+fmt.format(val),
                        "Valor incorrecto", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String comp = txtComp.getText().trim();
            lRef[0].forEach(c -> c.pagar(comp));
            JOptionPane.showMessageDialog(this,
                    "✅  Pago registrado exitosamente\n\nComprobante: "+comp+"\nTotal: $"+fmt.format(esperado),
                    "Pago Exitoso", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        });

        root.add(new JScrollPane(centro) {{ setBorder(null); getViewport().setBackground(COLOR_FONDO); }}, BorderLayout.CENTER);
        root.add(sur, BorderLayout.SOUTH);
        setContentPane(root);
        setVisible(true);
    }
}
