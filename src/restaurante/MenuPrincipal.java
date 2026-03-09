package restaurante;

import javax.swing.*;
import java.awt.*;

/**
 * Interfaz gráfica principal del sistema de restaurante.
 * Presenta un menú con botones agrupados por módulo.
 */
public class MenuPrincipal extends JFrame {

    public MenuPrincipal() {
        setTitle("🍽️  Sistema de Gestión - Restaurante");
        setSize(520, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // ─── Panel principal ───────────────────────────────────────────────
        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setBackground(new Color(245, 245, 245));

        // ─── Encabezado ────────────────────────────────────────────────────
        JPanel header = new JPanel();
        header.setBackground(new Color(44, 62, 80));
        header.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        JLabel titulo = new JLabel("🍽️  Sistema de Gestión de Restaurante");
        titulo.setFont(new Font("Arial", Font.BOLD, 16));
        titulo.setForeground(Color.WHITE);
        header.add(titulo);

        // ─── Panel de módulos ──────────────────────────────────────────────
        JPanel contenido = new JPanel(new GridLayout(4, 1, 0, 12));
        contenido.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        contenido.setBackground(new Color(245, 245, 245));

        contenido.add(crearModulo("🥗  PLATOS",
                new Color(41, 128, 185),
                new String[]{"Agregar plato", "Listar platos", "Actualizar plato", "Eliminar plato"},
                new Runnable[]{
                    () -> GestorPlatos.crear(),
                    () -> GestorPlatos.listar(),
                    () -> GestorPlatos.actualizar(),
                    () -> GestorPlatos.eliminar()
                }));

        contenido.add(crearModulo("🪑  MESAS",
                new Color(39, 174, 96),
                new String[]{"Agregar mesa", "Listar mesas", "Actualizar estado", "Eliminar mesa"},
                new Runnable[]{
                    () -> GestorMesas.crear(),
                    () -> GestorMesas.listar(),
                    () -> GestorMesas.actualizarEstado(),
                    () -> GestorMesas.eliminar()
                }));

        contenido.add(crearModulo("📋  PEDIDOS",
                new Color(142, 68, 173),
                new String[]{"Nuevo pedido", "Agregar plato", "Consultar pedido", "Cerrar pedido", "Cancelar pedido"},
                new Runnable[]{
                    () -> GestorPedidos.crearPedido(),
                    () -> GestorPedidos.agregarPlato(),
                    () -> GestorPedidos.consultarPedido(),
                    () -> GestorPedidos.cerrarPedido(),
                    () -> GestorPedidos.cancelarPedido()
                }));

        contenido.add(crearModulo("📊  REPORTES",
                new Color(192, 57, 43),
                new String[]{"Top 5 platos más vendidos", "Pedidos abiertos"},
                new Runnable[]{
                    () -> Reportes.top5Platos(),
                    () -> Reportes.pedidosAbiertos()
                }));

        // ─── Footer ────────────────────────────────────────────────────────
        JPanel footer = new JPanel();
        footer.setBackground(new Color(44, 62, 80));
        footer.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        JLabel pie = new JLabel("Estructura de Datos I  |  Laboratorio 1  |  2026");
        pie.setFont(new Font("Arial", Font.PLAIN, 11));
        pie.setForeground(new Color(180, 180, 180));
        footer.add(pie);

        panelPrincipal.add(header, BorderLayout.NORTH);
        panelPrincipal.add(contenido, BorderLayout.CENTER);
        panelPrincipal.add(footer, BorderLayout.SOUTH);

        add(panelPrincipal);
    }

    /**
     * Crea un panel de módulo con título y botones para cada operación.
     */
    private JPanel crearModulo(String titulo, Color color,
                                String[] nombresBotones, Runnable[] acciones) {
        JPanel modulo = new JPanel(new BorderLayout(0, 6));
        modulo.setBackground(new Color(245, 245, 245));

        // Título del módulo
        JLabel label = new JLabel("  " + titulo);
        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setForeground(Color.WHITE);
        label.setOpaque(true);
        label.setBackground(color);
        label.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        modulo.add(label, BorderLayout.NORTH);

        // Botones
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        botones.setBackground(new Color(235, 235, 235));
        botones.setBorder(BorderFactory.createLineBorder(color.brighter(), 1));

        for (int i = 0; i < nombresBotones.length; i++) {
            JButton btn = new JButton(nombresBotones[i]);
            btn.setFont(new Font("Arial", Font.PLAIN, 12));
            btn.setFocusPainted(false);
            btn.setBackground(Color.WHITE);
            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(color, 1),
                    BorderFactory.createEmptyBorder(4, 10, 4, 10)));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

            final Runnable accion = acciones[i];
            btn.addActionListener(e -> accion.run());

            // Hover
            Color colorBase = Color.WHITE;
            Color colorHover = new Color(color.getRed(), color.getGreen(), color.getBlue(), 40);
            btn.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(new Color(230, 240, 255)); }
                public void mouseExited(java.awt.event.MouseEvent e)  { btn.setBackground(colorBase); }
            });

            botones.add(btn);
        }

        modulo.add(botones, BorderLayout.CENTER);
        return modulo;
    }
}
