package vista;

import modelo.Evento;
import modelo.Zona;
import persistencia.BaseDatos;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;

import static vista.VentanaCrearEvento.*;
import static vista.VentanaPrincipal.*;

public class VentanaEventosDisponibles extends JFrame {

    public VentanaEventosDisponibles() {
        setTitle("TicketApp — Eventos Disponibles");
        setSize(860, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_FONDO);

        add(crearHeader("📋  Eventos Disponibles", "Selecciona un evento para ver detalles o reservar boletas"), BorderLayout.NORTH);

        NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("es", "CO"));

        String[] cols = {"Nombre del Evento", "Tipo", "Fecha", "Hora",
                "Loc. A — $200k", "Loc. B — $100k", "Loc. C — $50k", "Total"};
        DefaultTableModel modelo = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        for (Evento e : BaseDatos.eventos) {
            int dA = e.getZonas().size() > 0 ? e.getZonas().get(0).getDisponibles() : 0;
            int dB = e.getZonas().size() > 1 ? e.getZonas().get(1).getDisponibles() : 0;
            int dC = e.getZonas().size() > 2 ? e.getZonas().get(2).getDisponibles() : 0;
            modelo.addRow(new Object[]{
                    e.getNombre(), e.getTipoEvento(), e.getFecha().toString(),
                    e.getHora().toString().substring(0, 5),
                    dA + " boletas", dB + " boletas", dC + " boletas", (dA+dB+dC) + " boletas"
            });
        }

        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(36);
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabla.setBackground(COLOR_CARD);
        tabla.setForeground(COLOR_TEXTO);
        tabla.setSelectionBackground(COLOR_ACENTO);
        tabla.setSelectionForeground(Color.WHITE);
        tabla.setGridColor(COLOR_BORDE);
        tabla.setShowGrid(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getTableHeader().setReorderingAllowed(false);

        // Header de tabla
        tabla.getTableHeader().setBackground(new Color(18, 24, 50));
        tabla.getTableHeader().setForeground(COLOR_SUBTEXTO);
        tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tabla.getTableHeader().setPreferredSize(new Dimension(0, 38));

        // Renderer centrado con colores por zona
        DefaultTableCellRenderer rCenter = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v,
                                                                     boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                if (!sel) {
                    if      (col == 4) { setBackground(new Color(239, 68, 68, 40));   setForeground(new Color(252, 165, 165)); }
                    else if (col == 5) { setBackground(new Color(99, 102, 241, 40));  setForeground(new Color(165, 180, 252)); }
                    else if (col == 6) { setBackground(new Color(16, 185, 129, 40));  setForeground(new Color(110, 231, 183)); }
                    else if (col == 7) { setBackground(new Color(245, 158, 11, 40));  setForeground(new Color(252, 211, 77)); }
                    else               { setBackground(COLOR_CARD); setForeground(COLOR_TEXTO); }
                }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return this;
            }
        };
        for (int c = 0; c < cols.length; c++) tabla.getColumnModel().getColumn(c).setCellRenderer(rCenter);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(190);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(90);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        scroll.getViewport().setBackground(COLOR_FONDO);
        scroll.setBackground(COLOR_FONDO);
        add(scroll, BorderLayout.CENTER);

        // Panel inferior
        JPanel sur = new JPanel(new BorderLayout(15, 0));
        sur.setBackground(COLOR_CARD);
        sur.setBorder(new EmptyBorder(14, 20, 14, 20));

        // Leyenda
        JPanel leyenda = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        leyenda.setOpaque(false);
        leyenda.add(chip("Loc. A", new Color(239, 68, 68)));
        leyenda.add(chip("Loc. B", COLOR_ACENTO));
        leyenda.add(chip("Loc. C", COLOR_VERDE));
        sur.add(leyenda, BorderLayout.CENTER);

        JButton btnRes = botonPrimario("🎟  Reservar Boletas", COLOR_VERDE);
        btnRes.setPreferredSize(new Dimension(220, 40));
        btnRes.setEnabled(false);
        tabla.getSelectionModel().addListSelectionListener(e -> btnRes.setEnabled(tabla.getSelectedRow() >= 0));

        btnRes.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila < 0 || fila >= BaseDatos.eventos.size()) return;
            Evento ev = BaseDatos.eventos.get(fila);
            int total = ev.getZonas().stream().mapToInt(Zona::getDisponibles).sum();
            if (total == 0) {
                mostrarError(this, "El evento no tiene boletas disponibles."); return;
            }
            dispose();
            new VentanaReservarBoleta(ev);
        });
        sur.add(btnRes, BorderLayout.EAST);
        add(sur, BorderLayout.SOUTH);
        setVisible(true);
    }

    private JPanel chip(String texto, Color color) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        p.setOpaque(false);
        JLabel dot = new JLabel("●");
        dot.setFont(new Font("SansSerif", Font.PLAIN, 14));
        dot.setForeground(color);
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setForeground(COLOR_SUBTEXTO);
        p.add(dot); p.add(lbl);
        return p;
    }
}
