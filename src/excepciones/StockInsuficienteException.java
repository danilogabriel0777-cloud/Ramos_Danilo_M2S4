package excepciones;

/**
 * Se lanza cuando se intenta despachar una cantidad mayor al stock disponible.
 * Autor: Danilo Gabriel Ramos Estacio
 * Fecha: 12/12/2026
 */
public class StockInsuficienteException extends InventarioException {
    // Recibe detalles del producto, cantidad solicitada y stock disponible
    public StockInsuficienteException(String codigo, int solicitado, int disponible) {
        super("Stock insuficiente para [" + codigo + "]: se solicitó " + solicitado + " u., disponible: " + disponible + " u.");
    }
}