package excepciones;

/**
 * Excepción base (checked) para todas las reglas de negocio del inventario.
 * Autor: Danilo Gabriel Ramos Estacio
 * Fecha: 12/12/2026
 */
public class InventarioException extends Exception {
    // Constructor que recibe el mensaje descriptivo del error de dominio
    public InventarioException(String mensaje) {
        super(mensaje);
    }
}