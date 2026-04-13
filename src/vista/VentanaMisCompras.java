package vista;

import modelo.Compra;
import persistencia.BaseDatos;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.Locale;

import static vista.VentanaCrearEvento.*;
import static vista.VentanaPrincipal.*;
import static vista.VentanaPrincipal.COLOR_SUBTEXTO;

public class VentanaMisCompras extends JFrame {

    public VentanaMisCompras() {
        setTitle("TicketApp — Mis Compras");
        setSize(900, 480);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_FONDO);

        add(crearHeader("📦  Mis Compras y Reservas", "Historial ordenado de más reciente a más antiguo"), BorderLayout.NORTH);

        NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("es","CO"));
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        String[] cols = {"Evento","Localidad","Boletas","Total","Método de Pago","Estado","Fecha"};
        DefaultTableModel modelo = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        BaseDatos.compras.stream()
                .sorted(Comparator.comparing(Compra::getFechaReserva).reversed())
                .forEach(c -> {
                    String estado = switch (c.getEstado()) {
                        case "RESERVADA" -> "⏳ Reservada";
                        case "PAGADA"    -> "✅ Pagada";
                        case "EXPIRADA"  -> "❌ Cancelada";
                        default          -> c.getEstado();
                    };
                    modelo.addRow(new Object[]{
                            c.getEvento().getNombre(),
                            c.getZona().getNombre(),
                            c.getCantidad(),
                            "$" + fmt.format(c.getTotal()),
                            c.getMetodoPago(),
                            estado,
                            c.getFechaReserva().format(dtf)
                    });
                });

        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(34);
        tabla.setBackground(COLOR_CARD);
        tabla.setForeground(COLOR_TEXTO);
        tabla.setSelectionBackground(COLOR_ACENTO);
        tabla.setSelectionForeground(Color.WHITE);
        tabla.setGridColor(COLOR_BORDE);
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabla.getTableHeader().setBackground(new Color(18,24,50));
        tabla.getTableHeader().setForeground(COLOR_SUBTEXTO);
        tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tabla.getTableHeader().setPreferredSize(new Dimension(0,38));
        tabla.getTableHeader().setReorderingAllowed(false);

        // Renderer para columna Estado con color
        tabla.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v,
                                                                     boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(new Font("SansSerif", Font.BOLD, 12));
                if (!sel) {
                    String s = v != null ? v.toString() : "";
                    setBackground(COLOR_CARD);
                    if (s.contains("Pagada"))   setForeground(COLOR_VERDE);
                    else if (s.contains("Reservada")) setForeground(COLOR_AMARILLO);
                    else setForeground(COLOR_ROJO);
                }
                return this;
            }
        });

        // Renderer centrado para otras columnas
        DefaultTableCellRenderer rCenter = new DefaultTableCellRenderer();
        rCenter.setHorizontalAlignment(SwingConstants.CENTER);
        rCenter.setBackground(COLOR_CARD);
        rCenter.setForeground(COLOR_TEXTO);
        for (int i : new int[]{2,3,4,6}) tabla.getColumnModel().getColumn(i).setCellRenderer(rCenter);

        tabla.getColumnModel().getColumn(0).setPreferredWidth(180);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(100);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(130);
        tabla.getColumnModel().getColumn(6).setPreferredWidth(130);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder(12, 20, 0, 20));
        scroll.getViewport().setBackground(COLOR_FONDO);
        scroll.setBackground(COLOR_FONDO);
        add(scroll, BorderLayout.CENTER);

        // Footer con contador
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(COLOR_CARD);
        footer.setBorder(new EmptyBorder(10,20,10,20));
        long pagadas   = BaseDatos.compras.stream().filter(c -> "PAGADA".equals(c.getEstado())).count();
        long reservadas= BaseDatos.compras.stream().filter(c -> "RESERVADA".equals(c.getEstado())).count();
        JLabel stats = new JLabel(
                "Total: " + BaseDatos.compras.size() + " registros  |  " +
                        "✅ Pagadas: " + pagadas + "  |  " +
                        "⏳ Reservadas: " + reservadas);
        stats.setFont(new Font("SansSerif", Font.PLAIN, 12));
        stats.setForeground(COLOR_SUBTEXTO);
        footer.add(stats, BorderLayout.WEST);
        add(footer, BorderLayout.SOUTH);

        setVisible(true);
    }
}
