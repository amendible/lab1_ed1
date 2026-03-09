package restaurante;

import java.util.ArrayList;
import javax.swing.JOptionPane;

/**
 * RF1 - CRUD de Platos
 * Formato en archivo: idPlato|nombre|categoria|precio|disponible
 */
public class GestorPlatos {

    // Índices de cada campo en la línea
    private static final int ID         = 0;
    private static final int NOMBRE     = 1;
    private static final int CATEGORIA  = 2;
    private static final int PRECIO     = 3;
    private static final int DISPONIBLE = 4;

    // ─── CREAR ────────────────────────────────────────────────────────────
    public static void crear() {
        String nombre = JOptionPane.showInputDialog("Nombre del plato:");
        if (nombre == null || nombre.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "El nombre no puede estar vacío.");
            return;
        }

        String categoria = JOptionPane.showInputDialog("Categoría (Entrada/Plato principal/Postre/Bebida):");
        if (categoria == null || categoria.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "La categoría no puede estar vacía.");
            return;
        }

        double precio;
        try {
            String precioStr = JOptionPane.showInputDialog("Precio:");
            precio = Double.parseDouble(precioStr);
            if (precio <= 0) {
                JOptionPane.showMessageDialog(null, "El precio debe ser mayor a 0.");
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "El precio debe ser un número válido.");
            return;
        }

        // Verificar nombre duplicado
        ArrayList<String> platos = Archivos.leer(Archivos.PLATOS);
        for (String linea : platos) {
            String[] campos = linea.split("\\|");
            if (campos[NOMBRE].equalsIgnoreCase(nombre.trim())) {
                JOptionPane.showMessageDialog(null, "Ya existe un plato con ese nombre.");
                return;
            }
        }

        int id = Archivos.generarId(Archivos.PLATOS);
        String nuevaLinea = id + "|" + nombre.trim() + "|" + categoria.trim() + "|" + precio + "|SI";
        Archivos.agregarLinea(Archivos.PLATOS, nuevaLinea);
        JOptionPane.showMessageDialog(null, "✅ Plato creado con ID: " + id);
    }

    // ─── LEER (listar todos) ───────────────────────────────────────────────
    public static void listar() {
        ArrayList<String> platos = Archivos.leer(Archivos.PLATOS);
        if (platos.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No hay platos registrados.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-5s %-20s %-18s %-10s %-10s%n",
                "ID", "NOMBRE", "CATEGORÍA", "PRECIO", "DISPONIBLE"));
        sb.append("─".repeat(65)).append("\n");

        for (String linea : platos) {
            String[] c = linea.split("\\|");
            sb.append(String.format("%-5s %-20s %-18s %-10s %-10s%n",
                    c[ID], c[NOMBRE], c[CATEGORIA], "$" + c[PRECIO], c[DISPONIBLE]));
        }

        JOptionPane.showMessageDialog(null, sb.toString(), "Lista de Platos",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ─── ACTUALIZAR ───────────────────────────────────────────────────────
    public static void actualizar() {
        String idStr = JOptionPane.showInputDialog("ID del plato a actualizar:");
        if (idStr == null || idStr.trim().isEmpty()) return;

        ArrayList<String> platos = Archivos.leer(Archivos.PLATOS);
        boolean encontrado = false;

        for (int i = 0; i < platos.size(); i++) {
            String[] c = platos.get(i).split("\\|");
            if (c[ID].equals(idStr.trim())) {
                encontrado = true;

                String[] opciones = {"Nombre", "Categoría", "Precio", "Disponibilidad"};
                String campo = (String) JOptionPane.showInputDialog(null,
                        "¿Qué desea actualizar?", "Actualizar Plato",
                        JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
                if (campo == null) return;

                switch (campo) {
                    case "Nombre":
                        String nuevoNombre = JOptionPane.showInputDialog("Nuevo nombre:", c[NOMBRE]);
                        if (nuevoNombre == null || nuevoNombre.trim().isEmpty()) return;
                        c[NOMBRE] = nuevoNombre.trim();
                        break;
                    case "Categoría":
                        String nuevaCat = JOptionPane.showInputDialog("Nueva categoría:", c[CATEGORIA]);
                        if (nuevaCat == null || nuevaCat.trim().isEmpty()) return;
                        c[CATEGORIA] = nuevaCat.trim();
                        break;
                    case "Precio":
                        try {
                            String nuevoPrecio = JOptionPane.showInputDialog("Nuevo precio:", c[PRECIO]);
                            double p = Double.parseDouble(nuevoPrecio);
                            if (p <= 0) { JOptionPane.showMessageDialog(null, "Precio inválido."); return; }
                            c[PRECIO] = String.valueOf(p);
                        } catch (NumberFormatException e) {
                            JOptionPane.showMessageDialog(null, "Precio no numérico.");
                            return;
                        }
                        break;
                    case "Disponibilidad":
                        String[] dispOpc = {"SI", "NO"};
                        String disp = (String) JOptionPane.showInputDialog(null,
                                "Disponible:", "Disponibilidad",
                                JOptionPane.QUESTION_MESSAGE, null, dispOpc, c[DISPONIBLE]);
                        if (disp == null) return;
                        c[DISPONIBLE] = disp;
                        break;
                }

                // Reconstruir la línea y reemplazarla en el ArrayList
                platos.set(i, String.join("|", c));
                Archivos.escribir(Archivos.PLATOS, platos);
                JOptionPane.showMessageDialog(null, "✅ Plato actualizado.");
                break;
            }
        }

        if (!encontrado) {
            JOptionPane.showMessageDialog(null, "No se encontró un plato con ID: " + idStr);
        }
    }

    // ─── ELIMINAR ─────────────────────────────────────────────────────────
    public static void eliminar() {
        String idStr = JOptionPane.showInputDialog("ID del plato a eliminar:");
        if (idStr == null || idStr.trim().isEmpty()) return;

        ArrayList<String> platos = Archivos.leer(Archivos.PLATOS);
        ArrayList<String> nuevo = new ArrayList<>();
        boolean encontrado = false;

        for (String linea : platos) {
            String[] c = linea.split("\\|");
            if (c[ID].equals(idStr.trim())) {
                encontrado = true;
                int confirm = JOptionPane.showConfirmDialog(null,
                        "¿Eliminar el plato \"" + c[NOMBRE] + "\"?",
                        "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) return;
                // No se agrega al nuevo ArrayList → queda eliminado
            } else {
                nuevo.add(linea);
            }
        }

        if (!encontrado) {
            JOptionPane.showMessageDialog(null, "No se encontró un plato con ID: " + idStr);
            return;
        }

        Archivos.escribir(Archivos.PLATOS, nuevo);
        JOptionPane.showMessageDialog(null, "✅ Plato eliminado.");
    }

    // ─── Método auxiliar: buscar plato por ID (usado por GestorPedidos) ───
    public static String[] buscarPorId(String idPlato) {
        ArrayList<String> platos = Archivos.leer(Archivos.PLATOS);
        for (String linea : platos) {
            String[] c = linea.split("\\|");
            if (c[ID].equals(idPlato)) {
                return c;
            }
        }
        return null;
    }
}
