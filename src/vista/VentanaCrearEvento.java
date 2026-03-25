package vista;

import modelo.Evento;
import persistencia.BaseDatos;
import servicio.EventoServicio;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;

public class VentanaCrearEvento extends JFrame {

    private static final String[] TIPOS_EVENTO = {
            "Concierto", "Teatro", "Deportivo", "Festival", "Conferencia", "Otro"
    };

    public VentanaCrearEvento() {

        setTitle("Crear Evento");
        setSize(450, 600);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill    = GridBagConstraints.HORIZONTAL;
        gbc.insets  = new Insets(5, 4, 5, 4);
        gbc.weightx = 1.0;

        JLabel lblTitulo = new JLabel("Crear Nuevo Evento", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(lblTitulo, gbc);
        gbc.gridwidth = 1;

        // Nombre
        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Nombre del Evento:"), gbc);
        JTextField txtNombre = new JTextField();
        gbc.gridx = 1; panel.add(txtNombre, gbc);

        // Tipo de evento
        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Tipo de Evento:"), gbc);
        JComboBox<String> comboTipo = new JComboBox<>(TIPOS_EVENTO);
        gbc.gridx = 1; panel.add(comboTipo, gbc);

        // Lugar
        gbc.gridx = 0; gbc.gridy = 3; panel.add(new JLabel("Lugar:"), gbc);
        JTextField txtLugar = new JTextField();
        gbc.gridx = 1; panel.add(txtLugar, gbc);

        // Patrocinador
        gbc.gridx = 0; gbc.gridy = 4; panel.add(new JLabel("Patrocinador:"), gbc);
        JTextField txtPatrocinador = new JTextField();
        gbc.gridx = 1; panel.add(txtPatrocinador, gbc);

        // Fecha
        gbc.gridx = 0; gbc.gridy = 5; panel.add(new JLabel("Fecha del Evento:"), gbc);
        SpinnerDateModel modeloFecha = new SpinnerDateModel();
        JSpinner spinnerFecha = new JSpinner(modeloFecha);
        spinnerFecha.setEditor(new JSpinner.DateEditor(spinnerFecha, "yyyy-MM-dd"));
        gbc.gridx = 1; panel.add(spinnerFecha, gbc);

        // Hora
        gbc.gridx = 0; gbc.gridy = 6; panel.add(new JLabel("Hora del Evento:"), gbc);
        SpinnerDateModel modeloHora = new SpinnerDateModel();
        JSpinner spinnerHora = new JSpinner(modeloHora);
        spinnerHora.setEditor(new JSpinner.DateEditor(spinnerHora, "HH:mm"));
        gbc.gridx = 1; panel.add(spinnerHora, gbc);

        // Cantidades por localidad con precios informativos
        gbc.gridx = 0; gbc.gridy = 7;
        panel.add(new JLabel("Boletas Localidad A ($200.000):"), gbc);
        JSpinner spinnerA = new JSpinner(new SpinnerNumberModel(200, 0, 200, 1));
        gbc.gridx = 1; panel.add(spinnerA, gbc);

        gbc.gridx = 0; gbc.gridy = 8;
        panel.add(new JLabel("Boletas Localidad B ($100.000):"), gbc);
        JSpinner spinnerB = new JSpinner(new SpinnerNumberModel(100, 0, 100, 1));
        gbc.gridx = 1; panel.add(spinnerB, gbc);

        gbc.gridx = 0; gbc.gridy = 9;
        panel.add(new JLabel("Boletas Localidad C ($50.000):"), gbc);
        JSpinner spinnerC = new JSpinner(new SpinnerNumberModel(50, 0, 50, 1));
        gbc.gridx = 1; panel.add(spinnerC, gbc);

        // Botón guardar
        JButton btnGuardar = new JButton("Guardar Evento");
        btnGuardar.setBackground(new Color(0, 140, 60));
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFont(new Font("SansSerif", Font.BOLD, 13));
        gbc.gridx = 0; gbc.gridy = 10; gbc.gridwidth = 2;
        panel.add(btnGuardar, gbc);

        EventoServicio servicio = new EventoServicio();

        btnGuardar.addActionListener(e -> {

            if (txtNombre.getText().trim().isEmpty() || txtLugar.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Complete nombre y lugar del evento.", "Campo requerido",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            Date fechaSel = (Date) spinnerFecha.getValue();
            Date horaSel  = (Date) spinnerHora.getValue();

            LocalDate fecha = fechaSel.toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDate();
            LocalTime hora  = horaSel.toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalTime();

            if (fecha.isBefore(LocalDate.now())) {
                JOptionPane.showMessageDialog(this,
                        "No puede crear un evento en una fecha pasada.",
                        "Fecha inválida", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int cA = (int) spinnerA.getValue();
            int cB = (int) spinnerB.getValue();
            int cC = (int) spinnerC.getValue();

            Evento evento = servicio.crearEvento(
                    txtNombre.getText().trim(),
                    txtLugar.getText().trim(),
                    txtPatrocinador.getText().trim(),
                    (String) comboTipo.getSelectedItem(),
                    fecha, hora, cA, cB, cC
            );

            BaseDatos.eventos.add(evento);

            JOptionPane.showMessageDialog(this,
                    "✅ Evento creado correctamente\n\n" +
                            "Nombre  : " + evento.getNombre() + "\n" +
                            "Tipo    : " + evento.getTipoEvento() + "\n" +
                            "Fecha   : " + fecha + "\n\n" +
                            "Localidad A ($200.000): " + cA + " boletas\n" +
                            "Localidad B ($100.000): " + cB + " boletas\n" +
                            "Localidad C  ($50.000): " + cC + " boletas\n" +
                            "Total boletas: " + evento.getTotalBoletas(),
                    "Evento Creado", JOptionPane.INFORMATION_MESSAGE);

            dispose();
        });

        add(new JScrollPane(panel));
        setVisible(true);
    }
}
