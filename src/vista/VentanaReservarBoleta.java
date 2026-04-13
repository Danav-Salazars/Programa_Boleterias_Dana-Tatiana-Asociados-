package vista;

import modelo.*;
import persistencia.BaseDatos;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.NumberFormat;
import java.util.Locale;

import static vista.VentanaPrincipal.*;
import static vista.VentanaCrearEvento.*;

public class VentanaReservarBoleta extends JFrame {

    private static final int MAX = 10;
    private static final String[] METODOS_PAGO = {
            "Seleccione método de pago...", "Tarjeta de Crédito", "Tarjeta de Débito", "PSE"
    };
    private final int[] sel = {0, 0, 0};

    public VentanaReservarBoleta() { this(null); }

    public VentanaReservarBoleta(Evento eventoPresel) {
        setTitle("TicketApp — Reservar Boletas");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(780, 700));
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(COLOR_FONDO);
        root.add(crearHeader("🎟  Reservar / Comprar Boletas", "Selecciona tu localidad y completa tus datos"), BorderLayout.NORTH);

        // ── Panel central con scroll ────────────────────────────────────────
        JPanel centro = new JPanel(new BorderLayout(20, 20));
        centro.setBackground(COLOR_FONDO);
        centro.setBorder(new EmptyBorder(20, 30, 20, 30));

        // ── IZQUIERDA: datos del comprador ──────────────────────────────────
        JPanel panelDatos = card("Datos del Comprador");
        panelDatos.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1.0;
        g.gridx = 0; g.gridwidth = 2;

        JTextField txtCedula = campo("Ej: 1234567890");
        JTextField txtNombre = campo("Nombre completo");
        JComboBox<Evento> cmbEvento = new JComboBox<>(BaseDatos.eventos.toArray(new Evento[0]));
        estilizarCombo(cmbEvento);
        JTextField txtTipo = campo(""); txtTipo.setEditable(false); txtTipo.setBackground(new Color(18,24,50));
        JTextField txtNomEv = campo(""); txtNomEv.setEditable(false); txtNomEv.setBackground(new Color(18,24,50));
        JComboBox<String> cmbPago = new JComboBox<>(METODOS_PAGO); estilizarCombo(cmbPago);

        int r = 0;
        addFormRow(panelDatos, g, r++, "Número de Identificación", txtCedula);
        addFormRow(panelDatos, g, r++, "Nombre del Comprador",     txtNombre);
        addFormRow(panelDatos, g, r++, "Evento Disponible",        cmbEvento);
        addFormRow(panelDatos, g, r++, "Tipo de Evento",           txtTipo);
        addFormRow(panelDatos, g, r++, "Nombre del Evento",        txtNomEv);
        addFormRow(panelDatos, g, r++, "Método de Pago",           cmbPago);

        cmbEvento.addActionListener(e -> {
            Evento s = (Evento) cmbEvento.getSelectedItem();
            if (s != null) { txtTipo.setText(s.getTipoEvento()); txtNomEv.setText(s.getNombre()); }
        });
        if (eventoPresel != null) cmbEvento.setSelectedItem(eventoPresel);
        if (cmbEvento.getItemCount() > 0) {
            Evento p = (Evento) cmbEvento.getSelectedItem();
            if (p != null) { txtTipo.setText(p.getTipoEvento()); txtNomEv.setText(p.getNombre()); }
        }

        // ── DERECHA: mapa tipo cine ─────────────────────────────────────────
        JPanel panelCine = new JPanel(new BorderLayout(0, 10));
        panelCine.setOpaque(false);

        // Escenario
        JLabel escenario = new JLabel("★  ESCENARIO  ★", SwingConstants.CENTER);
        escenario.setOpaque(true);
        escenario.setBackground(new Color(18, 24, 50));
        escenario.setForeground(COLOR_SUBTEXTO);
        escenario.setFont(new Font("SansSerif", Font.BOLD, 12));
        escenario.setBorder(new EmptyBorder(10, 0, 10, 0));
        panelCine.add(escenario, BorderLayout.NORTH);

        JPanel zonas = new JPanel(new GridLayout(3, 1, 0, 10));
        zonas.setOpaque(false);

        NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("es", "CO"));
        String[] nombres = {"Localidad A", "Localidad B", "Localidad C"};
        double[] precios = {200000, 100000, 50000};
        Color[]  colores = {new Color(239,68,68), COLOR_ACENTO, COLOR_VERDE};

        JLabel lblSel   = new JLabel("Seleccionadas: 0 / " + MAX, SwingConstants.CENTER);
        lblSel.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblSel.setForeground(COLOR_VERDE);

        JLabel lblTotal = new JLabel("Total: $0", SwingConstants.CENTER);
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTotal.setForeground(COLOR_ACENTO);

        for (int z = 0; z < 3; z++) {
            final int zona = z;
            JPanel zCard = card(nombres[z] + "  —  $" + fmt.format(precios[z]) + " c/u");
            zCard.setLayout(new BorderLayout(0, 6));

            JPanel grilla = new JPanel(new GridLayout(4, 5, 5, 5));
            grilla.setOpaque(false);
            grilla.setBorder(new EmptyBorder(4, 4, 4, 4));

            for (int s = 0; s < 20; s++) {
                JToggleButton btn = new JToggleButton("○") {
                    @Override protected void paintComponent(Graphics g2) {
                        Graphics2D g = (Graphics2D) g2.create();
                        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g.setColor(getBackground());
                        g.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                        g.dispose();
                        super.paintComponent(g2);
                    }
                };
                btn.setFont(new Font("SansSerif", Font.BOLD, 12));
                btn.setBackground(new Color(colores[z].getRed(), colores[z].getGreen(), colores[z].getBlue(), 50));
                btn.setForeground(colores[z].brighter());
                btn.setBorderPainted(false);
                btn.setContentAreaFilled(false);
                btn.setOpaque(false);
                btn.setFocusPainted(false);
                btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                btn.setPreferredSize(new Dimension(44, 34));

                btn.addActionListener(e -> {
                    int tot = sel[0]+sel[1]+sel[2];
                    if (btn.isSelected()) {
                        if (tot >= MAX) {
                            btn.setSelected(false);
                            JOptionPane.showMessageDialog(this,
                                    "Máximo " + MAX + " boletas en total.", "Límite", JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                        sel[zona]++;
                        btn.setBackground(colores[zona]);
                        btn.setForeground(Color.WHITE);
                        btn.setText("●");
                    } else {
                        sel[zona]--;
                        btn.setBackground(new Color(colores[zona].getRed(), colores[zona].getGreen(), colores[zona].getBlue(), 50));
                        btn.setForeground(colores[zona].brighter());
                        btn.setText("○");
                    }
                    int t = sel[0]+sel[1]+sel[2];
                    lblSel.setText("Seleccionadas: " + t + " / " + MAX);
                    lblSel.setForeground(t >= MAX ? COLOR_ROJO : COLOR_VERDE);
                    double monto = sel[0]*precios[0]+sel[1]*precios[1]+sel[2]*precios[2];
                    lblTotal.setText("Total: $" + fmt.format(monto));
                });
                grilla.add(btn);
            }
            zCard.add(grilla, BorderLayout.CENTER);
            zonas.add(zCard);
        }
        panelCine.add(zonas, BorderLayout.CENTER);

        JPanel infoPanel = new JPanel(new GridLayout(2,1,0,4));
        infoPanel.setOpaque(false);
        infoPanel.setBorder(new EmptyBorder(8,0,0,0));
        infoPanel.add(lblSel);
        infoPanel.add(lblTotal);
        panelCine.add(infoPanel, BorderLayout.SOUTH);

        centro.add(panelDatos, BorderLayout.WEST);
        centro.add(panelCine, BorderLayout.CENTER);
        panelDatos.setPreferredSize(new Dimension(310, 0));

        // ── Botón confirmar ─────────────────────────────────────────────────
        JPanel sur = new JPanel(new BorderLayout());
        sur.setBackground(COLOR_CARD);
        sur.setBorder(new EmptyBorder(12, 30, 12, 30));
        JButton btnOk = botonPrimario("🎟  Confirmar Reserva / Compra", COLOR_ACENTO);
        sur.add(btnOk);

        btnOk.addActionListener(e -> {
            if (txtCedula.getText().trim().isEmpty()) { mostrarError(this,"Ingrese identificación."); return; }
            if (txtNombre.getText().trim().isEmpty())  { mostrarError(this,"Ingrese nombre."); return; }
            if (cmbEvento.getItemCount()==0)           { mostrarError(this,"No hay eventos."); return; }
            if (cmbPago.getSelectedIndex()==0)         { mostrarError(this,"Seleccione método de pago."); return; }
            int total = sel[0]+sel[1]+sel[2];
            if (total == 0) { mostrarError(this,"Seleccione al menos una boleta."); return; }

            Evento ev = (Evento) cmbEvento.getSelectedItem();
            for (int z=0; z<3; z++) {
                if (sel[z]>0 && ev.getZonas().get(z).getDisponibles()<sel[z]) {
                    mostrarError(this,"No hay suficientes boletas en "+nombres[z]); return;
                }
            }
            StringBuilder sb = new StringBuilder("Reserva registrada ✅\n\n");
            sb.append("Comprador: ").append(txtNombre.getText().trim()).append("\n");
            sb.append("Cédula   : ").append(txtCedula.getText().trim()).append("\n");
            sb.append("Evento   : ").append(ev.getNombre()).append("\n");
            sb.append("Método   : ").append(cmbPago.getSelectedItem()).append("\n\n");
            double monto = 0;
            for (int z=0; z<3; z++) {
                if (sel[z]>0) {
                    Zona zona = ev.getZonas().get(z);
                    zona.reservar(sel[z]);
                    Compra c = new Compra(txtCedula.getText().trim(), txtNombre.getText().trim(), ev, zona, sel[z], (String)cmbPago.getSelectedItem());
                    BaseDatos.compras.add(c);
                    monto += c.getTotal();
                    sb.append("  • ").append(zona.getNombre()).append(": ").append(sel[z]).append(" boleta(s) → $").append(fmt.format(c.getTotal())).append("\n");
                }
            }
            sb.append("\nTOTAL: $").append(fmt.format(monto));
            sb.append("\n\n⏰ Pague en las próximas ").append(util.Configuracion.horasReserva()).append(" horas.");
            JOptionPane.showMessageDialog(this, sb.toString(), "Reserva Exitosa", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        });

        root.add(new JScrollPane(centro) {{ setBorder(null); getViewport().setBackground(COLOR_FONDO); }}, BorderLayout.CENTER);
        root.add(sur, BorderLayout.SOUTH);
        setContentPane(root);
        setVisible(true);
    }

    private JPanel card(String titulo) {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COLOR_CARD);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),14,14);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0,0,0,0),
                new EmptyBorder(14, 14, 14, 14)));
        TitledBorderDark tb = new TitledBorderDark(titulo);
        p.setBorder(BorderFactory.createCompoundBorder(tb, new EmptyBorder(10,10,10,10)));
        return p;
    }

    // Borde con título oscuro
    static class TitledBorderDark extends javax.swing.border.TitledBorder {
        TitledBorderDark(String title) {
            super(BorderFactory.createLineBorder(COLOR_BORDE, 1, true), title);
            setTitleColor(COLOR_SUBTEXTO);
            setTitleFont(new Font("SansSerif", Font.BOLD, 12));
        }
    }
}
