package vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class VentanaPrincipal extends JFrame {

    // Paleta de colores
    static final Color COLOR_FONDO        = new Color(13, 17, 38);
    static final Color COLOR_CARD         = new Color(22, 28, 58);
    static final Color COLOR_ACENTO       = new Color(99, 102, 241);
    static final Color COLOR_ACENTO2      = new Color(139, 92, 246);
    static final Color COLOR_TEXTO        = new Color(241, 245, 249);
    static final Color COLOR_SUBTEXTO     = new Color(148, 163, 184);
    static final Color COLOR_VERDE        = new Color(16, 185, 129);
    static final Color COLOR_ROJO         = new Color(239, 68, 68);
    static final Color COLOR_AMARILLO     = new Color(245, 158, 11);
    static final Color COLOR_BORDE        = new Color(51, 65, 115);

    public VentanaPrincipal() {
        setTitle("TicketApp — Sistema de Boletas");
        setSize(580, 620);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setUndecorated(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(COLOR_FONDO);
        root.setBorder(new EmptyBorder(0, 0, 0, 0));

        // ── HEADER ─────────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(COLOR_CARD);
        header.setBorder(new EmptyBorder(28, 35, 28, 35));

        JPanel headerLeft = new JPanel(new GridLayout(2, 1, 0, 4));
        headerLeft.setOpaque(false);

        JLabel lblApp = new JLabel("🎟  TicketApp");
        lblApp.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblApp.setForeground(COLOR_TEXTO);

        JLabel lblSub = new JLabel("Sistema profesional de venta de boletas");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSub.setForeground(COLOR_SUBTEXTO);

        headerLeft.add(lblApp);
        headerLeft.add(lblSub);
        header.add(headerLeft, BorderLayout.WEST);

        // Badge versión
        JLabel badge = new JLabel("v1.0", SwingConstants.CENTER);
        badge.setFont(new Font("SansSerif", Font.BOLD, 11));
        badge.setForeground(COLOR_ACENTO);
        badge.setOpaque(true);
        badge.setBackground(new Color(99, 102, 241, 30));
        badge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_ACENTO, 1, true),
                new EmptyBorder(4, 10, 4, 10)));
        header.add(badge, BorderLayout.EAST);

        // Separador degradado
        JSeparator sep = new JSeparator();
        sep.setForeground(COLOR_BORDE);
        sep.setBackground(COLOR_BORDE);

        root.add(header, BorderLayout.NORTH);

        // ── MENÚ CENTRAL ───────────────────────────────────────────────────
        JPanel menuPanel = new JPanel(new GridBagLayout());
        menuPanel.setBackground(COLOR_FONDO);
        menuPanel.setBorder(new EmptyBorder(25, 35, 15, 35));
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;
        gc.insets = new Insets(7, 0, 7, 0);
        gc.gridx = 0;

        // Título sección
        JLabel lblMenu = new JLabel("¿Qué deseas hacer?");
        lblMenu.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblMenu.setForeground(COLOR_SUBTEXTO);
        lblMenu.setBorder(new EmptyBorder(0, 0, 8, 0));
        gc.gridy = 0;
        menuPanel.add(lblMenu, gc);

        // Botones del menú
        Object[][] botones = {
                {"  Crear Evento",         "Registra un nuevo evento con fechas y localidades",   "🎪", COLOR_ACENTO},
                {"  Eventos Disponibles",  "Ver todos los eventos activos y sus boletas",          "📋", COLOR_VERDE},
                {"  Reservar Boletas",     "Compra o reserva boletas para un evento",              "🎟", COLOR_ACENTO2},
                {"  Reportar Pago",        "Confirma el pago de tus boletas reservadas",           "💳", COLOR_AMARILLO},
                {"  Mis Compras",          "Consulta el historial de tus reservas y compras",      "📦", new Color(236, 72, 153)},
        };

        Runnable[] acciones = {
                () -> new VentanaCrearEvento(),
                () -> new VentanaEventosDisponibles(),
                () -> new VentanaReservarBoleta(),
                () -> new VentanaReportarPago(),
                () -> new VentanaMisCompras()
        };

        for (int i = 0; i < botones.length; i++) {
            final int idx = i;
            JPanel card = crearCardBoton(
                    (String) botones[i][0],
                    (String) botones[i][1],
                    (String) botones[i][2],
                    (Color)  botones[i][3],
                    acciones[idx]
            );
            gc.gridy = i + 1;
            menuPanel.add(card, gc);
        }

        root.add(menuPanel, BorderLayout.CENTER);

        // ── FOOTER ─────────────────────────────────────────────────────────
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(COLOR_CARD);
        footer.setBorder(new EmptyBorder(14, 35, 14, 35));
        JLabel lblFooter = new JLabel("© 2026 Dana Salazar & Tatiana Bravo — Todos los derechos reservados");
        lblFooter.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblFooter.setForeground(COLOR_SUBTEXTO);
        footer.add(lblFooter, BorderLayout.WEST);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        setVisible(true);
    }

    private JPanel crearCardBoton(String titulo, String subtitulo, String icono, Color color, Runnable accion) {
        JPanel card = new JPanel(new BorderLayout(14, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBackground(COLOR_CARD);
        card.setBorder(new EmptyBorder(14, 18, 14, 18));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Icono circular
        JLabel lblIcono = new JLabel(icono, SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 40));
                g2.fillOval(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
                g2.dispose();
            }
        };
        lblIcono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        lblIcono.setPreferredSize(new Dimension(52, 52));

        // Textos
        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 3));
        textos.setOpaque(false);
        JLabel lblTit = new JLabel(titulo);
        lblTit.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTit.setForeground(COLOR_TEXTO);
        JLabel lblSub = new JLabel(subtitulo);
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(COLOR_SUBTEXTO);
        textos.add(lblTit);
        textos.add(lblSub);

        // Flecha
        JLabel flecha = new JLabel("›");
        flecha.setFont(new Font("SansSerif", Font.BOLD, 22));
        flecha.setForeground(COLOR_SUBTEXTO);

        // Barra de color izquierda
        JPanel barra = new JPanel();
        barra.setBackground(color);
        barra.setPreferredSize(new Dimension(4, 0));
        barra.setOpaque(true);

        card.add(barra,    BorderLayout.WEST);
        card.add(lblIcono, BorderLayout.AFTER_LINE_ENDS);
        card.add(textos,   BorderLayout.CENTER);
        card.add(flecha,   BorderLayout.EAST);

        // Hover
        card.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(30, 38, 75));
                card.repaint();
            }
            @Override public void mouseExited(MouseEvent e) {
                card.setBackground(COLOR_CARD);
                card.repaint();
            }
            @Override public void mouseClicked(MouseEvent e) { accion.run(); }
        });

        return card;
    }
}
