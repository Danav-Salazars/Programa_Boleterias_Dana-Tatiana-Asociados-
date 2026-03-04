package vista;

import modelo.Evento;
import persistencia.BaseDatos;
import servicio.EventoServicio;

import javax.swing.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.Calendar;

public class VentanaCrearEvento extends JFrame {

    public VentanaCrearEvento() {

        setTitle("Crear Evento");
        setSize(450, 550);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JTextField txtNombre = new JTextField();
        JTextField txtLugar = new JTextField();
        JTextField txtPatrocinador = new JTextField();

        // 📅 Selector de Fecha
        SpinnerDateModel modeloFecha = new SpinnerDateModel();
        JSpinner spinnerFecha = new JSpinner(modeloFecha);
        spinnerFecha.setEditor(new JSpinner.DateEditor(spinnerFecha, "yyyy-MM-dd"));

        // ⏰ Selector de Hora
        SpinnerDateModel modeloHora = new SpinnerDateModel();
        JSpinner spinnerHora = new JSpinner(modeloHora);
        spinnerHora.setEditor(new JSpinner.DateEditor(spinnerHora, "HH:mm"));

        // 🎟 Cantidades por zona
        JSpinner spinnerZonaA = new JSpinner(new SpinnerNumberModel(200, 0, 1000, 1));
        JSpinner spinnerZonaB = new JSpinner(new SpinnerNumberModel(100, 0, 1000, 1));
        JSpinner spinnerZonaC = new JSpinner(new SpinnerNumberModel(50, 0, 1000, 1));

        JButton btnGuardar = new JButton("Guardar Evento");

        panel.add(new JLabel("Nombre del evento"));
        panel.add(txtNombre);

        panel.add(new JLabel("Lugar"));
        panel.add(txtLugar);

        panel.add(new JLabel("Patrocinador"));
        panel.add(txtPatrocinador);

        panel.add(new JLabel("Seleccione Fecha"));
        panel.add(spinnerFecha);

        panel.add(new JLabel("Seleccione Hora"));
        panel.add(spinnerHora);

        panel.add(new JLabel("Cantidad Zona A"));
        panel.add(spinnerZonaA);

        panel.add(new JLabel("Cantidad Zona B"));
        panel.add(spinnerZonaB);

        panel.add(new JLabel("Cantidad Zona C"));
        panel.add(spinnerZonaC);

        panel.add(btnGuardar);

        EventoServicio servicio = new EventoServicio();

        btnGuardar.addActionListener(e -> {

            Date fechaSeleccionada = (Date) spinnerFecha.getValue();
            Date horaSeleccionada = (Date) spinnerHora.getValue();

            LocalDate fecha = fechaSeleccionada.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();

            LocalTime hora = horaSeleccionada.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalTime();

            // 🚫 Validar que no sea fecha pasada
            if (fecha.isBefore(LocalDate.now())) {
                JOptionPane.showMessageDialog(this,
                        "No puede crear un evento en una fecha pasada");
                return;
            }

            int cantidadA = (int) spinnerZonaA.getValue();
            int cantidadB = (int) spinnerZonaB.getValue();
            int cantidadC = (int) spinnerZonaC.getValue();

            Evento evento = servicio.crearEvento(
                    txtNombre.getText(),
                    txtLugar.getText(),
                    txtPatrocinador.getText(),
                    fecha,
                    hora,
                    cantidadA,
                    cantidadB,
                    cantidadC
            );

            BaseDatos.eventos.add(evento);

            JOptionPane.showMessageDialog(this,
                    "Evento creado correctamente\n\n" +
                            "Zona A: " + cantidadA + "\n" +
                            "Zona B: " + cantidadB + "\n" +
                            "Zona C: " + cantidadC + "\n\n" +
                            "Total Boletas: " + evento.getTotalBoletas()
            );

            dispose();
        });

        add(panel);
        setVisible(true);
    }
}