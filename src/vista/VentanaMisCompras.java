package vista;

import modelo.Compra;
import persistencia.BaseDatos;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;

public class VentanaMisCompras extends JFrame {

    public VentanaMisCompras() {

        setTitle("Mis Compras");
        setSize(800, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Columnas de la tabla
        String[] columnas = {
                "Evento", "Boletas", "Localidad",
                "Total", "Estado", "Fecha"
        };

        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            public boolean isCellEditable(int row, int column) {
                return false; // No editable
            }
        };

        JTable tabla = new JTable(modelo);

        // Diseño profesional
        tabla.setRowHeight(25);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabla.getTableHeader().setBackground(new Color(30, 30, 30));
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.setSelectionBackground(new Color(184, 207, 229));

        JScrollPane scroll = new JScrollPane(tabla);

        DateTimeFormatter formato = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");


        BaseDatos.compras.stream()
                .sorted(Comparator.comparing(Compra::getFechaReserva).reversed())
                .forEach(c -> {

                    String estado;

                    switch (c.getEstado()) {
                        case "RESERVADA":
                            estado = "Reservada";
                            break;
                        case "PAGADA":
                            estado = "Pagada";
                            break;
                        case "EXPIRADA":
                            estado = "Cancelada por no pago";
                            break;
                        default:
                            estado = c.getEstado();
                    }

                    Object[] fila = {
                            c.getEvento().getNombre(),
                            c.getCantidad(),
                            c.getZona().getNombre(),
                            "$" + c.getTotal(),
                            estado,
                            c.getFechaReserva().format(formato)
                    };

                    modelo.addRow(fila);
                });


        JLabel titulo = new JLabel("Historial de Compras", JLabel.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titulo.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        add(titulo, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        setVisible(true);
    }
}