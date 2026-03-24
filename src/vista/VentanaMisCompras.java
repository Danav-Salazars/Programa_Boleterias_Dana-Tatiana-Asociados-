package vista;

import modelo.Compra;
import persistencia.BaseDatos;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;

public class VentanaMisCompras extends JFrame {

    public VentanaMisCompras() {

        setTitle("Mis Compras / Reservas");
        setSize(750, 380);
        setLocationRelativeTo(null);

        String[] columnas = {
                "Cédula", "Comprador", "Evento", "Tipo", "Localidad",
                "Boletas", "Total", "Método Pago", "Estado"
        };
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("es","CO"));

        for (Compra c : BaseDatos.compras) {
            modelo.addRow(new Object[]{
                    c.getCedula(),
                    c.getComprador(),
                    c.getEvento().getNombre(),
                    c.getEvento().getTipoEvento(),
                    c.getZona().getNombre(),
                    c.getCantidad(),
                    "$" + fmt.format(c.getTotal()),
                    c.getMetodoPago(),
                    c.getEstado()
            });
        }

        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(24);
        tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        JLabel lblInfo = new JLabel(
                "Total compras: " + BaseDatos.compras.size(), SwingConstants.LEFT);
        lblInfo.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(lblInfo, BorderLayout.SOUTH);
        setVisible(true);
    }
}