package restaurante;

import java.io.*;
import java.util.ArrayList;

/**
 * Clase utilitaria para manejo de archivos secuenciales.
 * Toda lectura carga los datos en un ArrayList.
 * Toda escritura reescribe el archivo completo desde el ArrayList.
 *
 * Formato de cada línea: campo1|campo2|campo3|...
 */
public class Archivos {

    // ─── Nombres de los archivos ───────────────────────────────────────────
    public static final String PLATOS         = "platos.txt";
    public static final String MESAS          = "mesas.txt";
    public static final String PEDIDOS        = "pedidos.txt";
    public static final String DETALLE_PEDIDO = "detallePedido.txt";
    public static final String FACTURAS       = "facturas.txt";

    public static final String SEPARADOR = "|";

    /**
     * Lee un archivo línea por línea y devuelve un ArrayList de Strings.
     * Cada String es una línea del archivo.
     */
    public static ArrayList<String> leer(String nombreArchivo) {
        ArrayList<String> lineas = new ArrayList<>();
        File archivo = new File(nombreArchivo);

        // Si el archivo no existe todavía, devuelve lista vacía
        if (!archivo.exists()) {
            return lineas;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (!linea.trim().isEmpty()) {
                    lineas.add(linea);
                }
            }
        } catch (IOException e) {
            System.err.println("Error leyendo " + nombreArchivo + ": " + e.getMessage());
        }

        return lineas;
    }

    /**
     * Reescribe el archivo completo con las líneas del ArrayList.
     * Este es el patrón de actualización de archivos secuenciales.
     */
    public static void escribir(String nombreArchivo, ArrayList<String> lineas) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(nombreArchivo, false))) {
            for (String linea : lineas) {
                pw.println(linea);
            }
        } catch (IOException e) {
            System.err.println("Error escribiendo " + nombreArchivo + ": " + e.getMessage());
        }
    }

    /**
     * Agrega una sola línea al final del archivo (sin reescribir todo).
     * Útil para crear nuevos registros.
     */
    public static void agregarLinea(String nombreArchivo, String linea) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(nombreArchivo, true))) {
            pw.println(linea);
        } catch (IOException e) {
            System.err.println("Error agregando línea en " + nombreArchivo + ": " + e.getMessage());
        }
    }

    /**
     * Genera un ID automático basado en la cantidad de registros existentes.
     * Ej: si hay 3 platos, el próximo ID es 4.
     */
    public static int generarId(String nombreArchivo) {
        ArrayList<String> lineas = leer(nombreArchivo);
        return lineas.size() + 1;
    }
}
