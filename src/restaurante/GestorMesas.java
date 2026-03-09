package restaurante;

import java.util.ArrayList;
import javax.swing.JOptionPane;

/**
 * RF2 - CRUD de Mesas
 * Formato en archivo: idMesa|capacidad|estado
 * Estado: LIBRE / OCUPADA / RESERVADA
 */
public class GestorMesas {

    private static final int ID        = 0;
    private static final int CAPACIDAD = 1;
    private static final int ESTADO    = 2;

    // ─── CREAR ────────────────────────────────────────────────────────────
    public static void crear() {
        int capacidad;
        try {
            String capStr = JOptionPane.showInputDialog("Capacidad de la mesa (número de personas):");
            if (capStr == null) return;
            capacidad = Integer.parseInt(capStr);
            if (capacidad <= 0) {
                JOptionPane.showMessageDialog(null, "La capacidad debe ser mayor a 0.");
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "La capacidad debe ser un número entero.");
            return;
        }

        int id = Archivos.generarId(Archivos.MESAS);
        String nuevaLinea = id + "|" + capacidad + "|LIBRE";
        Archivos.agregarLinea(Archivos.MESAS, nuevaLinea);
        JOptionPane.showMessageDialog(null, "✅ Mesa creada con ID: " + id + " (estado: LIBRE)");
    }

    // ─── LISTAR ───────────────────────────────────────────────────────────
    public static void listar() {
        ArrayList<String> mesas = Archivos.leer(Archivos.MESAS);
        if (mesas.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No hay mesas registradas.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-8s %-12s %-12s%n", "ID MESA", "CAPACIDAD", "ESTADO"));
        sb.append("─".repeat(35)).append("\n");

        for (String linea : mesas) {
            String[] c = linea.split("\\|");
            sb.append(String.format("%-8s %-12s %-12s%n", c[ID], c[CAPACIDAD] + " personas", c[ESTADO]));
        }

        JOptionPane.showMessageDialog(null, sb.toString(), "Estado de Mesas",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ─── ACTUALIZAR ESTADO ────────────────────────────────────────────────
    public static void actualizarEstado() {
        String idStr = JOptionPane.showInputDialog("ID de la mesa a actualizar:");
        if (idStr == null || idStr.trim().isEmpty()) return;

        ArrayList<String> mesas = Archivos.leer(Archivos.MESAS);
        boolean encontrado = false;

        for (int i = 0; i < mesas.size(); i++) {
            String[] c = mesas.get(i).split("\\|");
            if (c[ID].equals(idStr.trim())) {
                encontrado = true;
                String[] estados = {"LIBRE", "OCUPADA", "RESERVADA"};
                String nuevoEstado = (String) JOptionPane.showInputDialog(null,
                        "Nuevo estado para Mesa " + c[ID] + ":",
                        "Actualizar Mesa", JOptionPane.QUESTION_MESSAGE,
                        null, estados, c[ESTADO]);
                if (nuevoEstado == null) return;

                c[ESTADO] = nuevoEstado;
                mesas.set(i, String.join("|", c));
                Archivos.escribir(Archivos.MESAS, mesas);
                JOptionPane.showMessageDialog(null, "✅ Mesa " + c[ID] + " actualizada a: " + nuevoEstado);
                break;
            }
        }

        if (!encontrado) {
            JOptionPane.showMessageDialog(null, "No se encontró la mesa con ID: " + idStr);
        }
    }

    // ─── ELIMINAR ─────────────────────────────────────────────────────────
    public static void eliminar() {
        String idStr = JOptionPane.showInputDialog("ID de la mesa a eliminar:");
        if (idStr == null || idStr.trim().isEmpty()) return;

        ArrayList<String> mesas = Archivos.leer(Archivos.MESAS);
        ArrayList<String> nuevo = new ArrayList<>();
        boolean encontrado = false;

        for (String linea : mesas) {
            String[] c = linea.split("\\|");
            if (c[ID].equals(idStr.trim())) {
                encontrado = true;
                int confirm = JOptionPane.showConfirmDialog(null,
                        "¿Eliminar la mesa " + c[ID] + "?",
                        "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) return;
            } else {
                nuevo.add(linea);
            }
        }

        if (!encontrado) {
            JOptionPane.showMessageDialog(null, "No se encontró la mesa con ID: " + idStr);
            return;
        }

        Archivos.escribir(Archivos.MESAS, nuevo);
        JOptionPane.showMessageDialog(null, "✅ Mesa eliminada.");
    }

    // ─── Auxiliar: verificar si una mesa existe ────────────────────────────
    public static boolean existe(String idMesa) {
        ArrayList<String> mesas = Archivos.leer(Archivos.MESAS);
        for (String linea : mesas) {
            String[] c = linea.split("\\|");
            if (c[ID].equals(idMesa)) return true;
        }
        return false;
    }

    // ─── Auxiliar: cambiar estado desde GestorPedidos ─────────────────────
    public static void cambiarEstado(String idMesa, String nuevoEstado) {
        ArrayList<String> mesas = Archivos.leer(Archivos.MESAS);
        for (int i = 0; i < mesas.size(); i++) {
            String[] c = mesas.get(i).split("\\|");
            if (c[ID].equals(idMesa)) {
                c[ESTADO] = nuevoEstado;
                mesas.set(i, String.join("|", c));
                break;
            }
        }
        Archivos.escribir(Archivos.MESAS, mesas);
    }
}
