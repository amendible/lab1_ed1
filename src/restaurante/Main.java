package restaurante;

/**
 * Punto de entrada de la aplicación.
 * Laboratorio 1 - Estructura de Datos I
 */
public class Main {
    public static void main(String[] args) {
        // Lanza la ventana principal en el hilo de eventos de Swing
        javax.swing.SwingUtilities.invokeLater(() -> {
            new MenuPrincipal().setVisible(true);
        });
    }
}
