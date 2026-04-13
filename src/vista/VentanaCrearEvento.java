package vista;

import modelo.Evento;
import persistencia.BaseDatos;
import servicio.EventoServicio;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;

import static vista.VentanaPrincipal.*;

public class VentanaCrearEvento extends JFrame {

    private static final String[] TIPOS_EVENTO = {
            "Concierto", "Teatro", "Deportivo", "Festival", "Conferencia", "Otro"
    };

    public VentanaCrearEvento() {
        setTitle("TicketApp — Crear Evento");
        setExtendedState(JFrame.MAXIMIZED_BOTH); // ventana maximizada
        setMinimumSize(new Dimension(600, 650));
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(COLOR_FONDO);

        root.add(crearHeader("🎪  TicketApp — Crear Nuevo Evento",
                "Completa la información del evento"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(COLOR_FONDO);
        form.setBorder(new EmptyBorder(20, 30, 20, 30));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;
        g.insets = new Insets(6, 0, 6, 0);
        g.gridx = 0; g.gridwidth = 2;

        JTextField txtNombre       = campo("Nombre del Evento");
        JComboBox<String> cmbTipo  = new JComboBox<>(TIPOS_EVENTO);
        estilizarCombo(cmbTipo);
        JTextField txtLugar        = campo("Lugar del Evento");
        JTextField txtPatrocinador = campo("Patrocinador");

        SpinnerDateModel mdFecha = new SpinnerDateModel();
        JSpinner spFecha = new JSpinner(mdFecha);
        spFecha.setEditor(new JSpinner.DateEditor(spFecha, "yyyy-MM-dd"));
        estilizarSpinner(spFecha);

        SpinnerDateModel mdHora = new SpinnerDateModel();
        JSpinner spHora = new JSpinner(mdHora);
        spHora.setEditor(new JSpinner.DateEditor(spHora, "HH:mm"));
        estilizarSpinner(spHora);

        // ── Campos estáticos para localidades ─────────────────────────────
        // El usuario VE los valores pero NO puede modificarlos
        JTextField lblA = campoEstatico("200 boletas  —  valor fijo");
        JTextField lblB = campoEstatico("100 boletas  —  valor fijo");
        JTextField lblC = campoEstatico(" 50 boletas  —  valor fijo");

        int row = 0;
        addFormRow(form, g, row++, "Nombre del Evento",                    txtNombre);
        addFormRow(form, g, row++, "Tipo de Evento",                       cmbTipo);
        addFormRow(form, g, row++, "Lugar",                                txtLugar);
        addFormRow(form, g, row++, "Patrocinador",                         txtPatrocinador);
        addFormRow(form, g, row++, "Fecha del Evento",                     spFecha);
        addFormRow(form, g, row++, "Hora del Evento",                      spHora);
        addFormRow(form, g, row++, "Localidad A — $200.000 c/u",           lblA);
        addFormRow(form, g, row++, "Localidad B — $100.000 c/u",           lblB);
        addFormRow(form, g, row++, "Localidad C —  $50.000 c/u",           lblC);

        JButton btnGuardar = botonPrimario("  Guardar Evento", COLOR_VERDE);
        g.gridy = row * 2; g.insets = new Insets(18, 0, 0, 0);
        form.add(btnGuardar, g);

        EventoServicio servicio = new EventoServicio();

        btnGuardar.addActionListener(e -> {
            if (txtNombre.getText().trim().isEmpty() || txtLugar.getText().trim().isEmpty()) {
                mostrarError(this, "Complete nombre y lugar del evento."); return;
            }
            LocalDate fecha = ((Date) spFecha.getValue()).toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDate();
            LocalTime hora  = ((Date) spHora.getValue()).toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalTime();
            if (fecha.isBefore(LocalDate.now())) {
                mostrarError(this, "No puede crear un evento en una fecha pasada."); return;
            }

            // Valores fijos: A=200, B=100, C=50
            Evento ev = servicio.crearEvento(
                    txtNombre.getText().trim(),
                    txtLugar.getText().trim(),
                    txtPatrocinador.getText().trim(),
                    (String) cmbTipo.getSelectedItem(),
                    fecha, hora,
                    200, 100, 50  // siempre fijos
            );
            BaseDatos.eventos.add(ev);

            JOptionPane.showMessageDialog(this,
                    "✅  Evento creado correctamente\n\n" +
                            "Nombre : " + ev.getNombre() + "\n" +
                            "Tipo   : " + ev.getTipoEvento() + "\n" +
                            "Fecha  : " + fecha + "\n\n" +
                            "Localidad A ($200.000): 200 boletas\n" +
                            "Localidad B ($100.000): 100 boletas\n" +
                            "Localidad C  ($50.000):  50 boletas\n" +
                            "Total: 350 boletas",
                    "Evento Creado", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        });

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(COLOR_FONDO);
        root.add(scroll, BorderLayout.CENTER);
        setContentPane(root);
        setVisible(true);
    }

    /** Campo de solo lectura con estilo informativo */
    private JTextField campoEstatico(String texto) {
        JTextField f = new JTextField(texto);
        f.setEditable(false);
        f.setBackground(new Color(18, 24, 50));      // fondo más oscuro = "bloqueado"
        f.setForeground(new Color(148, 163, 184));   // texto gris claro
        f.setFont(new Font("SansSerif", Font.BOLD, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(8, 12, 8, 12)));
        f.setCursor(Cursor.getDefaultCursor());
        return f;
    }

    // ── Helpers de estilo (compartidos con otras ventanas) ────────────────
    static JPanel crearHeader(String titulo, String sub) {
        JPanel h = new JPanel(new GridLayout(2, 1, 0, 5));
        h.setBackground(COLOR_CARD);
        h.setBorder(new EmptyBorder(22, 30, 22, 30));
        JLabel t = new JLabel(titulo);
        t.setFont(new Font("SansSerif", Font.BOLD, 18));
        t.setForeground(COLOR_TEXTO);
        JLabel s = new JLabel(sub);
        s.setFont(new Font("SansSerif", Font.PLAIN, 12));
        s.setForeground(COLOR_SUBTEXTO);
        h.add(t); h.add(s);
        return h;
    }

    static JTextField campo(String placeholder) {
        JTextField f = new JTextField();
        f.setBackground(COLOR_CARD);
        f.setForeground(COLOR_TEXTO);
        f.setCaretColor(COLOR_TEXTO);
        f.setFont(new Font("SansSerif", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(8, 12, 8, 12)));
        return f;
    }

    static void estilizarCombo(JComboBox<?> c) {
        c.setBackground(COLOR_CARD);
        c.setForeground(COLOR_TEXTO);
        c.setFont(new Font("SansSerif", Font.PLAIN, 13));
        c.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1));
        ((JLabel) c.getRenderer()).setBorder(new EmptyBorder(6, 10, 6, 10));
    }

    static void estilizarSpinner(JSpinner s) {
        s.setBackground(COLOR_CARD);
        s.setForeground(COLOR_TEXTO);
        s.setFont(new Font("SansSerif", Font.PLAIN, 13));
        s.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1));
        JComponent editor = s.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            JTextField tf = ((JSpinner.DefaultEditor) editor).getTextField();
            tf.setBackground(COLOR_CARD);
            tf.setForeground(COLOR_TEXTO);
            tf.setCaretColor(COLOR_TEXTO);
            tf.setBorder(new EmptyBorder(6, 10, 6, 10));
        }
    }

    static JButton botonPrimario(String texto, Color color) {
        JButton b = new JButton(texto) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? color.darker() : color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 14));
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(0, 44));
        return b;
    }

    static JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(COLOR_SUBTEXTO);
        l.setBorder(new EmptyBorder(0, 0, 3, 0));
        return l;
    }

    static void addFormRow(JPanel p, GridBagConstraints g, int row, String label, JComponent comp) {
        g.gridy = row * 2;     g.insets = new Insets(8, 0, 2, 0); p.add(etiqueta(label), g);
        g.gridy = row * 2 + 1; g.insets = new Insets(0, 0, 4, 0); p.add(comp, g);
    }

    static void mostrarError(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Error", JOptionPane.WARNING_MESSAGE);
    }
}
