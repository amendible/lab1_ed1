package restaurante;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

/**
 * Interfaz gráfica principal - El Salchipapón
 * Laboratorio 1 - Estructura de Datos I
 */
public class MenuPrincipal extends JFrame {

    private static final Color ROJO        = new Color(180, 30, 30);
    private static final Color ROJO_OSCURO = new Color(120, 15, 15);
    private static final Color AMARILLO    = new Color(230, 160, 0);
    private static final Color FONDO       = new Color(245, 240, 230);
    private static final Color GRIS_CLARO  = new Color(235, 228, 215);

    public MenuPrincipal() {
        setTitle("El Salchipapon - Sistema de Gestion");
        setSize(520, 660);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        cargarIcono();

        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setBackground(FONDO);
        panelPrincipal.add(crearHeader(),    BorderLayout.NORTH);
        panelPrincipal.add(crearContenido(), BorderLayout.CENTER);
        panelPrincipal.add(crearFooter(),    BorderLayout.SOUTH);
        add(panelPrincipal);
    }

    // ─── Header con logo y nombre ──────────────────────────────────────────
    private JPanel crearHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(ROJO_OSCURO);
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        // Logo
        JLabel logoLabel = new JLabel();
        URL logoUrl = getClass().getResource("salchipapon_logo.png");
        if (logoUrl != null) {
           ImageIcon iconoOriginal = new ImageIcon(logoUrl);
int alturaDeseada = 90;
int anchoOriginal = iconoOriginal.getIconWidth();
int altoOriginal  = iconoOriginal.getIconHeight();
int anchoProporcional = (anchoOriginal * alturaDeseada) / altoOriginal;
Image imgEscalada = iconoOriginal.getImage()
        .getScaledInstance(anchoProporcional, alturaDeseada, Image.SCALE_SMOOTH);
logoLabel.setIcon(new ImageIcon(imgEscalada));
        }
        logoLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));

        // Textos
        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.setBackground(ROJO_OSCURO);

        JLabel nombre = new JLabel("El Salchipapon");
        nombre.setFont(new Font("Arial", Font.BOLD, 22));
        nombre.setForeground(AMARILLO);

        JLabel subtitulo = new JLabel("Restaurante de Comida Rapida  |  Sistema de Gestion");
        subtitulo.setFont(new Font("Arial", Font.PLAIN, 11));
        subtitulo.setForeground(new Color(220, 200, 180));

        textos.add(nombre);
        textos.add(subtitulo);

        header.add(logoLabel, BorderLayout.WEST);
        header.add(textos,    BorderLayout.CENTER);
        return header;
    }

    // ─── Módulos con botones ───────────────────────────────────────────────
    private JPanel crearContenido() {
        JPanel contenido = new JPanel(new GridLayout(4, 1, 0, 10));
        contenido.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        contenido.setBackground(FONDO);

        contenido.add(crearModulo("PLATOS", ROJO,
                new String[]{"Agregar plato", "Listar platos", "Actualizar plato", "Eliminar plato"},
                new Runnable[]{
                    () -> GestorPlatos.crear(),
                    () -> GestorPlatos.listar(),
                    () -> GestorPlatos.actualizar(),
                    () -> GestorPlatos.eliminar()
                }));

        contenido.add(crearModulo("MESAS", new Color(39, 140, 80),
                new String[]{"Agregar mesa", "Listar mesas", "Actualizar estado", "Eliminar mesa"},
                new Runnable[]{
                    () -> GestorMesas.crear(),
                    () -> GestorMesas.listar(),
                    () -> GestorMesas.actualizarEstado(),
                    () -> GestorMesas.eliminar()
                }));

        contenido.add(crearModulo("PEDIDOS", new Color(130, 60, 160),
                new String[]{"Nuevo pedido", "Agregar plato", "Consultar pedido", "Cerrar pedido", "Cancelar pedido"},
                new Runnable[]{
                    () -> GestorPedidos.crearPedido(),
                    () -> GestorPedidos.agregarPlato(),
                    () -> GestorPedidos.consultarPedido(),
                    () -> GestorPedidos.cerrarPedido(),
                    () -> GestorPedidos.cancelarPedido()
                }));

        contenido.add(crearModulo("REPORTES", new Color(180, 100, 0),
                new String[]{"Top 5 platos mas vendidos", "Pedidos abiertos"},
                new Runnable[]{
                    () -> Reportes.top5Platos(),
                    () -> Reportes.pedidosAbiertos()
                }));

        return contenido;
    }

    // ─── Footer ───────────────────────────────────────────────────────────
    private JPanel crearFooter() {
        JPanel footer = new JPanel();
        footer.setBackground(ROJO_OSCURO);
        footer.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        JLabel pie = new JLabel("Estructura de Datos I  |  Laboratorio 1  |  Universidad del Norte  |  2026");
        pie.setFont(new Font("Arial", Font.PLAIN, 10));
        pie.setForeground(new Color(190, 170, 150));
        footer.add(pie);
        return footer;
    }

    // ─── Crear módulo con título y botones ────────────────────────────────
    private JPanel crearModulo(String titulo, Color color,
                                String[] nombres, Runnable[] acciones) {
        JPanel modulo = new JPanel(new BorderLayout(0, 4));
        modulo.setBackground(FONDO);

        JLabel label = new JLabel("  " + titulo);
        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setForeground(Color.WHITE);
        label.setOpaque(true);
        label.setBackground(color);
        label.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
        modulo.add(label, BorderLayout.NORTH);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 5));
        botones.setBackground(GRIS_CLARO);
        botones.setBorder(BorderFactory.createLineBorder(color, 1));

        for (int i = 0; i < nombres.length; i++) {
            JButton btn = new JButton(nombres[i]);
            btn.setFont(new Font("Arial", Font.PLAIN, 12));
            btn.setFocusPainted(false);
            btn.setBackground(Color.WHITE);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(color, 1),
                    BorderFactory.createEmptyBorder(4, 10, 4, 10)));

            final Runnable accion = acciones[i];
            btn.addActionListener(e -> accion.run());

            btn.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    btn.setBackground(new Color(255, 245, 220));
                }
                public void mouseExited(java.awt.event.MouseEvent e) {
                    btn.setBackground(Color.WHITE);
                }
            });

            botones.add(btn);
        }

        modulo.add(botones, BorderLayout.CENTER);
        return modulo;
    }

    // ─── Icono de la ventana ──────────────────────────────────────────────
    private void cargarIcono() {
        URL iconUrl = getClass().getResource("salchipapon_logo.png");
        if (iconUrl != null) {
            setIconImage(new ImageIcon(iconUrl).getImage());
        }
    }
}
