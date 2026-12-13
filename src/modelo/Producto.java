package modelo;

import excepciones.ProductoCaducadoException;
import excepciones.StockInsuficienteException;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Representa un bien o donación del inventario de Centro Una Familia de Familias.
 * Implementa Comparable (orden natural por código) y equals/hashCode por código.
 * Autor: Danilo Gabriel Ramos Estacio
 * Fecha: 12/12/2026
 */
public class Producto implements Comparable<Producto> {
    private String codigo;
    private String nombre;
    private String categoria; // Ej: Herramientas, Maquinaria, Juegos/Infantil, Alimentos
    private int stock;
    private LocalDate fechaCaducidad; // null si es no perecible (herramientas/maquinaria)

    // Constructor completo con validaciones de integridad
    public Producto(String codigo, String nombre, String categoria, int stock, LocalDate fechaCaducidad) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código del producto no puede estar vacío.");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("El stock inicial no puede ser negativo.");
        }
        this.codigo = codigo.trim().toUpperCase();
        this.nombre = nombre.trim();
        this.categoria = categoria.trim();
        this.stock = stock;
        this.fechaCaducidad = fechaCaducidad;
    }

    // Despacha unidades validando fecha de caducidad y disponibilidad de stock
    public void despachar(int cantidad) throws ProductoCaducadoException, StockInsuficienteException {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a despachar debe ser mayor a cero.");
        }
        if (fechaCaducidad != null && fechaCaducidad.isBefore(LocalDate.now())) {
            throw new ProductoCaducadoException(codigo, fechaCaducidad);
        }
        if (cantidad > stock) {
            throw new StockInsuficienteException(codigo, cantidad, stock);
        }
        this.stock -= cantidad;
    }

    // Verifica si el producto vence dentro de los próximos N días
    public boolean estaPorVencer(int diasAlerta) {
        if (fechaCaducidad == null) return false;
        LocalDate hoy = LocalDate.now();
        return !fechaCaducidad.isBefore(hoy) && !fechaCaducidad.isAfter(hoy.plusDays(diasAlerta));
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getCategoria() { return categoria; }
    public int getStock() { return stock; }
    public LocalDate getFechaCaducidad() { return fechaCaducidad; }

    // Orden natural por código (requisito Parte 2 - ítem 1)
    @Override
    public int compareTo(Producto otro) {
        return this.codigo.compareToIgnoreCase(otro.codigo);
    }

    // Identidad basada exclusivamente en el código único del producto
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Producto)) return false;
        Producto producto = (Producto) o;
        return Objects.equals(codigo, producto.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        String cad = (fechaCaducidad != null) ? fechaCaducidad.toString() : "No perecible";
        return String.format("%-8s | %-24s | %-15s | Stock: %4d | Caducidad: %s",
                codigo, nombre, categoria, stock, cad);
    }
}