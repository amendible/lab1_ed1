package restaurante;

import java.util.ArrayList;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JOptionPane;

/**
 * RF3 - Crear pedido
 * RF4 - Agregar platos al pedido (DetallePedido)
 * RF5 - Consultar pedido
 * RF6 - Cerrar pedido y generar factura
 * RF7 - Cancelar pedido
 *
 * Pedidos.txt:        idPedido|idMesa|fechaHora|estado
 * DetallePedido.txt:  idDetalle|idPedido|idPlato|cantidad|subtotal
 * Facturas.txt:       idFactura|idPedido|fechaHora|subtotal|propina|total
 */
public class GestorPedidos {

    // Índices Pedidos
    private static final int P_ID       = 0;
    private static final int P_MESA     = 1;
    private static final int P_FECHA    = 2;
    private static final int P_ESTADO   = 3;

    // Índices DetallePedido
    private static final int D_ID       = 0;
    private static final int D_PEDIDO   = 1;
    private static final int D_PLATO    = 2;
    private static final int D_CANTIDAD = 3;
    private static final int D_SUBTOTAL = 4;

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // ─── RF3: Crear pedido ─────────────────────────────────────────────────
    public static void crearPedido() {
        String idMesa = JOptionPane.showInputDialog("ID de la mesa:");
        if (idMesa == null || idMesa.trim().isEmpty()) return;

        if (!GestorMesas.existe(idMesa.trim())) {
            JOptionPane.showMessageDialog(null, "La mesa con ID " + idMesa + " no existe.");
            return;
        }

        String fechaHora = LocalDateTime.now().format(FMT);
        int id = Archivos.generarId(Archivos.PEDIDOS);
        String nuevoPedido = id + "|" + idMesa.trim() + "|" + fechaHora + "|ABIERTO";

        Archivos.agregarLinea(Archivos.PEDIDOS, nuevoPedido);
        GestorMesas.cambiarEstado(idMesa.trim(), "OCUPADA");

        JOptionPane.showMessageDialog(null,
                "✅ Pedido #" + id + " creado para Mesa " + idMesa + "\n" +
                "Fecha: " + fechaHora + "\nEstado: ABIERTO");
    }

    // ─── RF4: Agregar platos al pedido ────────────────────────────────────
    public static void agregarPlato() {
        String idPedido = JOptionPane.showInputDialog("ID del pedido (debe estar ABIERTO):");
        if (idPedido == null || idPedido.trim().isEmpty()) return;

        // Verificar que el pedido existe y está ABIERTO
        if (!pedidoEstaAbierto(idPedido.trim())) {
            JOptionPane.showMessageDialog(null, "El pedido no existe o no está ABIERTO.");
            return;
        }

        String idPlato = JOptionPane.showInputDialog("ID del plato:");
        if (idPlato == null || idPlato.trim().isEmpty()) return;

        // Verificar que el plato existe y está disponible
        String[] plato = GestorPlatos.buscarPorId(idPlato.trim());
        if (plato == null) {
            JOptionPane.showMessageDialog(null, "No existe un plato con ID: " + idPlato);
            return;
        }
        if (!plato[4].equals("SI")) {
            JOptionPane.showMessageDialog(null, "El plato \"" + plato[1] + "\" no está disponible.");
            return;
        }

        int cantidad;
        try {
            String cantStr = JOptionPane.showInputDialog("Cantidad:");
            if (cantStr == null) return;
            cantidad = Integer.parseInt(cantStr);
            if (cantidad <= 0) {
                JOptionPane.showMessageDialog(null, "La cantidad debe ser mayor a 0.");
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Cantidad inválida.");
            return;
        }

        double precio = Double.parseDouble(plato[3]);
        double subtotal = precio * cantidad;

        int idDetalle = Archivos.generarId(Archivos.DETALLE_PEDIDO);
        String nuevaLinea = idDetalle + "|" + idPedido.trim() + "|" + idPlato.trim()
                + "|" + cantidad + "|" + subtotal;

        Archivos.agregarLinea(Archivos.DETALLE_PEDIDO, nuevaLinea);
        JOptionPane.showMessageDialog(null,
                "✅ Agregado al pedido #" + idPedido + ":\n" +
                "  Plato: " + plato[1] + "\n" +
                "  Cantidad: " + cantidad + "\n" +
                "  Subtotal: $" + subtotal);
    }

    // ─── RF5: Consultar pedido ────────────────────────────────────────────
    public static void consultarPedido() {
        String idPedido = JOptionPane.showInputDialog("ID del pedido a consultar:");
        if (idPedido == null || idPedido.trim().isEmpty()) return;

        // Buscar cabecera del pedido
        ArrayList<String> pedidos = Archivos.leer(Archivos.PEDIDOS);
        String[] cabecera = null;
        for (String linea : pedidos) {
            String[] c = linea.split("\\|");
            if (c[P_ID].equals(idPedido.trim())) {
                cabecera = c;
                break;
            }
        }

        if (cabecera == null) {
            JOptionPane.showMessageDialog(null, "No se encontró el pedido #" + idPedido);
            return;
        }

        // Buscar detalles del pedido
        ArrayList<String> detalles = Archivos.leer(Archivos.DETALLE_PEDIDO);
        StringBuilder sb = new StringBuilder();
        sb.append("═══ PEDIDO #").append(cabecera[P_ID]).append(" ═══\n");
        sb.append("Mesa:   ").append(cabecera[P_MESA]).append("\n");
        sb.append("Fecha:  ").append(cabecera[P_FECHA]).append("\n");
        sb.append("Estado: ").append(cabecera[P_ESTADO]).append("\n");
        sb.append("─".repeat(40)).append("\n");
        sb.append(String.format("%-20s %-8s %-12s%n", "PLATO", "CANT.", "SUBTOTAL"));
        sb.append("─".repeat(40)).append("\n");

        double total = 0;
        for (String linea : detalles) {
            String[] d = linea.split("\\|");
            if (d[D_PEDIDO].equals(idPedido.trim())) {
                String[] plato = GestorPlatos.buscarPorId(d[D_PLATO]);
                String nombrePlato = (plato != null) ? plato[1] : "ID:" + d[D_PLATO];
                double sub = Double.parseDouble(d[D_SUBTOTAL]);
                total += sub;
                sb.append(String.format("%-20s %-8s $%-12.2f%n", nombrePlato, d[D_CANTIDAD], sub));
            }
        }

        sb.append("─".repeat(40)).append("\n");
        sb.append(String.format("%-28s $%-12.2f%n", "SUBTOTAL TOTAL:", total));

        JOptionPane.showMessageDialog(null, sb.toString(), "Detalle del Pedido",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ─── RF6: Cerrar pedido y generar factura ─────────────────────────────
    public static void cerrarPedido() {
        String idPedido = JOptionPane.showInputDialog("ID del pedido a cerrar:");
        if (idPedido == null || idPedido.trim().isEmpty()) return;

        if (!pedidoEstaAbierto(idPedido.trim())) {
            JOptionPane.showMessageDialog(null, "El pedido no existe o no está ABIERTO.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(null,
                "¿Confirmar cierre del pedido #" + idPedido + "?",
                "Cerrar Pedido", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        // Calcular subtotal sumando los detalles
        ArrayList<String> detalles = Archivos.leer(Archivos.DETALLE_PEDIDO);
        double subtotal = 0;
        String idMesa = "";

        for (String linea : detalles) {
            String[] d = linea.split("\\|");
            if (d[D_PEDIDO].equals(idPedido.trim())) {
                subtotal += Double.parseDouble(d[D_SUBTOTAL]);
            }
        }

        // Pedir propina
        double propina = 0;
        try {
            String propinaStr = JOptionPane.showInputDialog(
                    "Subtotal: $" + String.format("%.2f", subtotal) +
                    "\nIngrese el % de propina (ej: 10 para 10%):");
            if (propinaStr != null && !propinaStr.trim().isEmpty()) {
                double pct = Double.parseDouble(propinaStr);
                propina = subtotal * (pct / 100);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Propina inválida, se usará 0.");
        }

        double total = subtotal + propina;

        // Cambiar estado del pedido a CERRADO
        ArrayList<String> pedidos = Archivos.leer(Archivos.PEDIDOS);
        for (int i = 0; i < pedidos.size(); i++) {
            String[] c = pedidos.get(i).split("\\|");
            if (c[P_ID].equals(idPedido.trim())) {
                idMesa = c[P_MESA];
                c[P_ESTADO] = "CERRADO";
                pedidos.set(i, String.join("|", c));
                break;
            }
        }
        Archivos.escribir(Archivos.PEDIDOS, pedidos);

        // Liberar la mesa
        if (!idMesa.isEmpty()) {
            GestorMesas.cambiarEstado(idMesa, "LIBRE");
        }

        // Generar factura
        int idFactura = Archivos.generarId(Archivos.FACTURAS);
        String fechaHora = LocalDateTime.now().format(FMT);
        String facturaLinea = idFactura + "|" + idPedido.trim() + "|" + fechaHora
                + "|" + subtotal + "|" + propina + "|" + total;
        Archivos.agregarLinea(Archivos.FACTURAS, facturaLinea);

        JOptionPane.showMessageDialog(null,
                "✅ Pedido #" + idPedido + " cerrado.\n\n" +
                "═══ FACTURA #" + idFactura + " ═══\n" +
                "Subtotal: $" + String.format("%.2f", subtotal) + "\n" +
                "Propina:  $" + String.format("%.2f", propina) + "\n" +
                "TOTAL:    $" + String.format("%.2f", total));
    }

    // ─── RF7: Cancelar pedido ─────────────────────────────────────────────
    public static void cancelarPedido() {
        String idPedido = JOptionPane.showInputDialog("ID del pedido a cancelar:");
        if (idPedido == null || idPedido.trim().isEmpty()) return;

        if (!pedidoEstaAbierto(idPedido.trim())) {
            JOptionPane.showMessageDialog(null, "El pedido no existe o no está ABIERTO.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(null,
                "¿Confirmar cancelación del pedido #" + idPedido + "?\n" +
                "Se eliminarán también sus detalles.",
                "Cancelar Pedido", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        // Cambiar estado a CANCELADO
        String idMesa = "";
        ArrayList<String> pedidos = Archivos.leer(Archivos.PEDIDOS);
        for (int i = 0; i < pedidos.size(); i++) {
            String[] c = pedidos.get(i).split("\\|");
            if (c[P_ID].equals(idPedido.trim())) {
                idMesa = c[P_MESA];
                c[P_ESTADO] = "CANCELADO";
                pedidos.set(i, String.join("|", c));
                break;
            }
        }
        Archivos.escribir(Archivos.PEDIDOS, pedidos);

        // Eliminar detalles del pedido cancelado
        ArrayList<String> detalles = Archivos.leer(Archivos.DETALLE_PEDIDO);
        ArrayList<String> detallesFiltrado = new ArrayList<>();
        for (String linea : detalles) {
            String[] d = linea.split("\\|");
            if (!d[D_PEDIDO].equals(idPedido.trim())) {
                detallesFiltrado.add(linea);
            }
        }
        Archivos.escribir(Archivos.DETALLE_PEDIDO, detallesFiltrado);

        // Liberar la mesa
        if (!idMesa.isEmpty()) {
            GestorMesas.cambiarEstado(idMesa, "LIBRE");
        }

        JOptionPane.showMessageDialog(null, "✅ Pedido #" + idPedido + " cancelado.");
    }

    // ─── Auxiliar: verificar si un pedido está ABIERTO ───────────────────
    public static boolean pedidoEstaAbierto(String idPedido) {
        ArrayList<String> pedidos = Archivos.leer(Archivos.PEDIDOS);
        for (String linea : pedidos) {
            String[] c = linea.split("\\|");
            if (c[P_ID].equals(idPedido) && c[P_ESTADO].equals("ABIERTO")) {
                return true;
            }
        }
        return false;
    }
}
