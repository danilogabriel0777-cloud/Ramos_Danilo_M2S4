package app;

import excepciones.InventarioException;
import modelo.Producto;
import servicio.Inventario;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Aplicación principal de consola para el Sistema de Inventario PIS.
 * Integra validación robusta de entradas, manejo de excepciones y colecciones Java.
 * Prompt: ¿Cómo puedo ordenar una lista de productos poniendo primero los que caducan más pronto (FEFO) sin que me lance un NullPointerException cuando algunos artículos (como herramientas o maquinaria) tienen la fechaCaducidad en null, y cómo evito la excepción ConcurrentModificationException al eliminar elementos mientras recorro un ArrayList?
 * ¿Qué solucionó?: Permitió resolver dos puntos puntuales en la capa de servicio (Inventario.java):
 * Implementar un comparador seguro mediante Comparator.comparing(Producto::getFechaCaducidad, Comparator.nullsLast(Comparator.naturalOrder())) para que los insumos perecibles se ordenen cronológicamente por fecha más próxima a vencer y los bienes no perecibles (null) se ubiquen automáticamente al final sin interrumpir la ejecución.
 * Sustituir la eliminación tradicional dentro de un bucle for-each por el método funcional removeIf(...) de la interfaz Collection, garantizando la depuración segura del inventario sin alterar la integridad del iterador.
 * ¿Qué aprendí?: Comprendí cómo encadenar comparadores nulos-seguros (Comparator.nullsLast) junto con referencias a métodos en Java para manejar atributos opcionales sin llenar el código de condicionales if (fecha != null). Asimismo, entendí el funcionamiento interno del mecanismo fail-fast de los iteradores de ArrayList y por qué removeIf (o el uso explícito de Iterator.remove()) es la forma correcta y eficiente en tiempo O(n) para filtrar colecciones en memoria.
 * NOTA IMPORTANTE: La asistencia de IA se limitó exclusivamente a la consulta puntual descrita anteriormente. Todo el resto del proyecto —incluyendo el diseño de la arquitectura de paquetes, la jerarquía de excepciones personalizadas (InventarioException y sus subclases), la implementación de las estructuras ArrayList, HashMap, HashSet y TreeMap, la lectura con try-with-resources, la matriz de casos de prueba y el versionamiento en Git— fue desarrollado íntegramente por mí, tomando como base el material compartido en el aula virtual y los ejercicios prácticos realizados en clase. Asimismo, se aclara que no se adjunta el video demostrativo debido a que el docente indicó expresamente en clase que no es necesario subirlo para esta entrega.
 * Autor: Danilo Gabriel Ramos Estacio
 * Fecha: 12/12/2026
 */
public class Main {

    // Método exigido en Parte 1 (ítem 3): lee enteros validando rango y NumberFormatException
    public static int leerEntero(Scanner sc, String mensaje, int min, int max) {
        while (true) {
            System.out.print(mensaje);
            String entrada = sc.nextLine();
            try {
                int valor = Integer.parseInt(entrada.trim());
                if (valor < min || valor > max) {
                    System.out.println("[ERROR] El número debe estar entre " + min + " y " + max + ".");
                } else {
                    return valor;
                }
            } catch (NumberFormatException e) {
                System.out.println("[ERROR] Entrada inválida ('" + entrada + "'). Ingrese un número entero.");
            }
        }
    }

    // Crea un archivo de ejemplo para probar la carga con try-with-resources
    private static void generarArchivoEjemplo(String ruta) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ruta))) {
            pw.println("# Formato: codigo;nombre;categoria;stock;fechaCaducidad(YYYY-MM-DD o NONE)");
            pw.println("HER-001;Taladro Percutor Bosch;Herramientas;8;NONE");
            pw.println("MAQ-002;Sierra Circular Industrial;Maquinaria;3;NONE");
            pw.println("ALI-003;Kit Leche Fortificada;Alimentos;25;" + LocalDate.now().plusDays(10));
            pw.println("ALI-004;Lote Conservas Donadas;Alimentos;12;" + LocalDate.now().minusDays(5));
            pw.println("JUG-005;Set Bloques Didácticos;Juegos;15;NONE");
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Inventario inventario = new Inventario();
        String rutaDatos = "inventario_inicial.txt";

        // Red de seguridad global únicamente en main (Parte 1 - ítem 4)
        try {
            generarArchivoEjemplo(rutaDatos);
            int total = inventario.cargarDesdeArchivo(rutaDatos);
            System.out.println("=== SISTEMA DE INVENTARIO · CENTRO UNA FAMILIA DE FAMILIAS ===");
            System.out.println("Carga inicial automática (try-with-resources): " + total + " productos cargados.");

            int opcion;
            do {
                System.out.println("\n--- MENÚ PRINCIPAL ---");
                System.out.println("1. Agregar nuevo producto");
                System.out.println("2. Buscar producto por código (Optional / Excepción)");
                System.out.println("3. Eliminar producto");
                System.out.println("4. Listar productos (Código / Nombre / FEFO)");
                System.out.println("5. Registrar entrega semanal a beneficiario (HashSet + Despacho)");
                System.out.println("6. Reporte de unidades por categoría (TreeMap)");
                System.out.println("7. Reporte de productos por vencer (Streams - próximos 30 días)");
                System.out.println("8. Demostrar ConcurrentModificationException y removeIf");
                System.out.println("9. Ejecutar Benchmark (100,000 productos: ArrayList vs HashMap)");
                System.out.println("0. Salir");

                opcion = leerEntero(sc, "Seleccione una opción: ", 0, 9);

                // Captura de excepciones de negocio dentro del ciclo del menú
                try {
                    switch (opcion) {
                        case 1:
                            System.out.print("Código (ej. HER-010): ");
                            String cod = sc.nextLine();
                            System.out.print("Nombre: ");
                            String nom = sc.nextLine();
                            System.out.print("Categoría (Herramientas/Maquinaria/Alimentos/Juegos): ");
                            String cat = sc.nextLine();
                            int stk = leerEntero(sc, "Stock inicial: ", 0, 10000);
                            System.out.print("¿Tiene fecha de caducidad? (S/N): ");
                            String resp = sc.nextLine().trim();
                            LocalDate fechaCad = null;
                            if (resp.equalsIgnoreCase("S")) {
                                System.out.print("Fecha caducidad (YYYY-MM-DD): ");
                                fechaCad = LocalDate.parse(sc.nextLine().trim());
                            }
                            inventario.agregar(new Producto(cod, nom, cat, stk, fechaCad));
                            System.out.println("[OK] Producto registrado correctamente.");
                            break;

                        case 2:
                            System.out.print("Ingrese el código a buscar: ");
                            String codBuscar = sc.nextLine();
                            Producto encontrado = inventario.buscar(codBuscar);
                            System.out.println("[ENCONTRADO] " + encontrado);
                            break;

                        case 3:
                            System.out.print("Ingrese el código a eliminar: ");
                            String codEliminar = sc.nextLine();
                            inventario.eliminar(codEliminar);
                            System.out.println("[OK] Producto eliminado.");
                            break;

                        case 4:
                            System.out.println("Ordenar por: 1) Código  2) Nombre  3) Fecha de caducidad (FEFO)");
                            int crit = leerEntero(sc, "Elija criterio: ", 1, 3);
                            String tipoOrden = (crit == 1) ? "CODIGO" : (crit == 2) ? "NOMBRE" : "FEFO";
                            List<Producto> lista = inventario.listarOrdenado(tipoOrden);
                            System.out.println("\n--- LISTADO ORDENADO POR " + tipoOrden + " ---");
                            lista.forEach(System.out::println);
                            break;

                        case 5:
                            System.out.print("Cédula del beneficiario (10 dígitos): ");
                            String cedula = sc.nextLine();
                            System.out.print("Código del producto a entregar: ");
                            String codEnt = sc.nextLine();
                            int cantEnt = leerEntero(sc, "Cantidad a entregar: ", 1, 1000);
                            inventario.registrarEntregaSemanal(cedula, codEnt, cantEnt);
                            System.out.println("[OK] Entrega registrada y stock actualizado.");
                            break;

                        case 6:
                            System.out.println("\n--- UNIDADES POR CATEGORÍA (TreeMap) ---");
                            Map<String, Integer> repCat = inventario.reporteUnidadesPorCategoria();
                            repCat.forEach((k, v) -> System.out.printf("%-18s : %d unidades%n", k, v));
                            break;

                        case 7:
                            System.out.println("\n--- PRODUCTOS POR VENCER EN 30 DÍAS (Streams) ---");
                            List<Producto> porVencer = inventario.reportePorVencer(30);
                            if (porVencer.isEmpty()) {
                                System.out.println("No hay productos próximos a vencer.");
                            } else {
                                porVencer.forEach(System.out::println);
                            }
                            break;

                        case 8:
                            inventario.demostrarEliminacionSegura(10);
                            break;

                        case 9:
                            inventario.ejecutarBenchmark();
                            break;

                        case 0:
                            System.out.println("Cerrando sistema...");
                            break;
                    }
                } catch (InventarioException e) {
                    System.out.println("[AVISO DE NEGOCIO] " + e.getMessage());
                } catch (IllegalArgumentException | java.time.format.DateTimeParseException e) {
                    System.out.println("[ERROR DE DATOS] Formato incorrecto: " + e.getMessage());
                }
            } while (opcion != 0);

        } catch (Exception e) {
            System.err.println("[ERROR CRÍTICO INESPERADO] " + e.getMessage());
        } finally {
            sc.close();
        }
    }
}