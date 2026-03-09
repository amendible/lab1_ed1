package restaurante;

import java.util.ArrayList;
import javax.swing.JOptionPane;

/**
 * RF8 - Reportes
 * Reporte 2: Top 5 platos más vendidos (desde DetallePedido.txt)
 * Reporte 4: Pedidos abiertos con mesa y hora
 */
public class Reportes {

    // ─── REPORTE 2: Top 5 platos más vendidos ─────────────────────────────
    public static void top5Platos() {
        ArrayList<String> detalles = Archivos.leer(Archivos.DETALLE_PEDIDO);

        if (detalles.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No hay detalles de pedidos registrados.");
            return;
        }

        // Acumular cantidad vendida por idPlato usando dos ArrayLists paralelos
        ArrayList<String> ids      = new ArrayList<>();
        ArrayList<Integer> cantidades = new ArrayList<>();

        for (String linea : detalles) {
            String[] d = linea.split("\\|");
            String idPlato = d[2];
            int cantidad   = Integer.parseInt(d[3]);

            int pos = ids.indexOf(idPlato);
            if (pos == -1) {
                // Plato nuevo → agregar
                ids.add(idPlato);
                cantidades.add(cantidad);
            } else {
                // Plato existente → sumar
                cantidades.set(pos, cantidades.get(pos) + cantidad);
            }
        }

        // Ordenar de mayor a menor (burbuja simple)
        for (int i = 0; i < ids.size() - 1; i++) {
            for (int j = 0; j < ids.size() - i - 1; j++) {
                if (cantidades.get(j) < cantidades.get(j + 1)) {
                    // Intercambiar cantidades
                    int tmpCant = cantidades.get(j);
                    cantidades.set(j, cantidades.get(j + 1));
                    cantidades.set(j + 1, tmpCant);
                    // Intercambiar ids
                    String tmpId = ids.get(j);
                    ids.set(j, ids.get(j + 1));
                    ids.set(j + 1, tmpId);
                }
            }
        }

        // Mostrar los primeros 5 (o menos si no hay suficientes)
        int limite = Math.min(5, ids.size());
        StringBuilder sb = new StringBuilder();
        sb.append("🏆 TOP 5 PLATOS MÁS VENDIDOS\n");
        sb.append("─".repeat(40)).append("\n");
        sb.append(String.format("%-5s %-20s %-10s%n", "POS.", "PLATO", "CANT. VENDIDA"));
        sb.append("─".repeat(40)).append("\n");

        for (int i = 0; i < limite; i++) {
            String[] plato = GestorPlatos.buscarPorId(ids.get(i));
            String nombrePlato = (plato != null) ? plato[1] : "ID:" + ids.get(i);
            sb.append(String.format("%-5s %-20s %-10s%n",
                    (i + 1) + "°", nombrePlato, cantidades.get(i)));
        }

        JOptionPane.showMessageDialog(null, sb.toString(), "Reporte: Top 5 Platos",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ─── REPORTE 4: Pedidos abiertos ──────────────────────────────────────
    public static void pedidosAbiertos() {
        ArrayList<String> pedidos = Archivos.leer(Archivos.PEDIDOS);

        StringBuilder sb = new StringBuilder();
        sb.append("📋 PEDIDOS ABIERTOS\n");
        sb.append("─".repeat(45)).append("\n");
        sb.append(String.format("%-10s %-8s %-20s%n", "ID PEDIDO", "MESA", "FECHA Y HORA"));
        sb.append("─".repeat(45)).append("\n");

        int conteo = 0;
        for (String linea : pedidos) {
            String[] c = linea.split("\\|");
            // c[3] = estado
            if (c[3].equals("ABIERTO")) {
                sb.append(String.format("%-10s %-8s %-20s%n", c[0], c[1], c[2]));
                conteo++;
            }
        }

        if (conteo == 0) {
            JOptionPane.showMessageDialog(null, "No hay pedidos abiertos en este momento.");
            return;
        }

        sb.append("─".repeat(45)).append("\n");
        sb.append("Total pedidos abiertos: ").append(conteo);

        JOptionPane.showMessageDialog(null, sb.toString(), "Reporte: Pedidos Abiertos",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
