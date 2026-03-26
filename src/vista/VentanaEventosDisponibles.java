package vista;

import modelo.Evento;
import modelo.Zona;
import persistencia.BaseDatos;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;

public class VentanaEventosDisponibles extends JFrame {

    public VentanaEventosDisponibles() {

        setTitle("Eventos Disponibles");
        setSize(820, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("es", "CO"));

        // ── Título ───────────────────────────────────────────────────────────
        JLabel lblTitulo = new JLabel("Eventos Disponibles", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTitulo.setOpaque(true);
        lblTitulo.setBackground(new Color(30, 30, 60));
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));
        add(lblTitulo, BorderLayout.NORTH);

        // ── Tabla de eventos ─────────────────────────────────────────────────
        String[] columnas = {
                "Nombre del Evento", "Tipo", "Fecha", "Hora",
                "Loc. A ($200.000)", "Loc. B ($100.000)", "Loc. C ($50.000)",
                "Total Disponible"
        };

        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        for (Evento e : BaseDatos.eventos) {
            int dispA = 0, dispB = 0, dispC = 0;
            if (e.getZonas().size() >= 3) {
                dispA = e.getZonas().get(0).getDisponibles();
                dispB = e.getZonas().get(1).getDisponibles();
                dispC = e.getZonas().get(2).getDisponibles();
            }
            int total = dispA + dispB + dispC;
            modelo.addRow(new Object[]{
                    e.getNombre(),
                    e.getTipoEvento(),
                    e.getFecha().toString(),
                    e.getHora().toString().substring(0, 5),
                    dispA + " boletas",
                    dispB + " boletas",
                    dispC + " boletas",
                    total + " boletas"
            });
        }

        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(28);
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setSelectionBackground(new Color(200, 220, 255));
        tabla.setGridColor(new Color(200, 200, 200));

        // Cabecera estilizada
        tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tabla.getTableHeader().setBackground(new Color(30, 30, 60));
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.getTableHeader().setReorderingAllowed(false);

        // Colorear columnas de disponibilidad
        DefaultTableCellRenderer rendererCentro = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                                                           boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                if (!sel) {
                    if (col == 4) setBackground(new Color(255, 220, 220)); // A rojo suave
                    else if (col == 5) setBackground(new Color(220, 235, 255)); // B azul suave
                    else if (col == 6) setBackground(new Color(220, 255, 225)); // C verde suave
                    else if (col == 7) setBackground(new Color(255, 255, 200)); // total amarillo
                    else setBackground(Color.WHITE);
                }
                return this;
            }
        };
        for (int c = 2; c < columnas.length; c++) {
            tabla.getColumnModel().getColumn(c).setCellRenderer(rendererCentro);
        }

        // Anchos de columna
        tabla.getColumnModel().getColumn(0).setPreferredWidth(180);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(90);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(90);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(55);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(110);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(110);
        tabla.getColumnModel().getColumn(6).setPreferredWidth(110);
        tabla.getColumnModel().getColumn(7).setPreferredWidth(110);

        add(new JScrollPane(tabla), BorderLayout.CENTER);

        // ── Panel inferior — info + botón reservar ───────────────────────────
        JPanel panelSur = new JPanel(new BorderLayout(10, 5));
        panelSur.setBorder(BorderFactory.createEmptyBorder(8, 15, 12, 15));

        // Leyenda de colores
        JPanel panelLeyenda = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        panelLeyenda.add(leyenda(new Color(255, 220, 220), "Localidad A — $200.000"));
        panelLeyenda.add(leyenda(new Color(220, 235, 255), "Localidad B — $100.000"));
        panelLeyenda.add(leyenda(new Color(220, 255, 225), "Localidad C — $50.000"));
        panelSur.add(panelLeyenda, BorderLayout.CENTER);

        // Botón Reservar
        JButton btnReservar = new JButton("🎟  Reservar Boletas para este Evento");
        btnReservar.setBackground(new Color(0, 130, 0));
        btnReservar.setForeground(Color.WHITE);
        btnReservar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnReservar.setPreferredSize(new Dimension(290, 38));
        btnReservar.setEnabled(false); // Se habilita al seleccionar evento

        // Habilitar botón al seleccionar fila
        tabla.getSelectionModel().addListSelectionListener(e -> {
            btnReservar.setEnabled(tabla.getSelectedRow() >= 0);
        });

        btnReservar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila < 0 || fila >= BaseDatos.eventos.size()) return;

            Evento eventoSeleccionado = BaseDatos.eventos.get(fila);

            // Verificar que tenga boletas disponibles
            int totalDisp = eventoSeleccionado.getZonas().stream()
                    .mapToInt(Zona::getDisponibles).sum();
            if (totalDisp == 0) {
                JOptionPane.showMessageDialog(this,
                        "El evento \"" + eventoSeleccionado.getNombre() + "\" no tiene boletas disponibles.",
                        "Sin disponibilidad", JOptionPane.WARNING_MESSAGE);
                return;
            }

            dispose();
            new VentanaReservarBoleta(eventoSeleccionado);
        });

        panelSur.add(btnReservar, BorderLayout.EAST);
        add(panelSur, BorderLayout.SOUTH);

        setVisible(true);
    }

    private JPanel leyenda(Color color, String texto) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setOpaque(false);
        JLabel cuadro = new JLabel("   ");
        cuadro.setOpaque(true);
        cuadro.setBackground(color);
        cuadro.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        p.add(cuadro);
        p.add(new JLabel(texto));
        return p;
    }
}
