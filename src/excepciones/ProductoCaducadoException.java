package excepciones;

import java.time.LocalDate;

/**
 * Se lanza al intentar despachar un insumo cuya fecha de caducidad ya venció.
 * Autor: Danilo Gabriel Ramos Estacio
 * Fecha: 12/12/2026
 */
public class ProductoCaducadoException extends InventarioException {
    // Informa el código del producto y la fecha en que caducó
    public ProductoCaducadoException(String codigo, LocalDate fechaCaducidad) {
        super("Operación bloqueada: el producto [" + codigo + "] caducó el " + fechaCaducidad + ".");
    }
}