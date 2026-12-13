package excepciones;

/**
 * Se lanza cuando el código consultado no existe en las colecciones del inventario.
 * Autor: Danilo Gabriel Ramos Estacio
 * Fecha: 12/12/2026
 */
public class ProductoNoEncontradoException extends InventarioException {
    // Constructor con el código inexistente
    public ProductoNoEncontradoException(String codigo) {
        super("No existe ningún producto registrado con el código: " + codigo);
    }
}