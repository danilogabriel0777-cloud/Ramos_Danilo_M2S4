package servicio;

import excepciones.InventarioException;
import excepciones.ProductoNoEncontradoException;
import modelo.Producto;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Gestiona el inventario mediante ArrayList, HashMap, HashSet y TreeMap,
 * integrando excepciones personalizadas, lectura con try-with-resources y benchmark.
 * Autor: Danilo Gabriel Ramos Estacio
 * Fecha: 12/12/2026
 */
public class Inventario {
    private final List<Producto> listaProductos = new ArrayList<>();
    private final Map<String, Producto> mapaPorCodigo = new HashMap<>();
    private final Set<String> cedulasEntregasSemanales = new HashSet<>();

    // Agrega un producto verificando que no exista un código duplicado
    public void agregar(Producto p) throws InventarioException {
        if (mapaPorCodigo.containsKey(p.getCodigo())) {
            throw new InventarioException("El código [" + p.getCodigo() + "] ya está registrado en el inventario.");
        }
        listaProductos.add(p);
        mapaPorCodigo.put(p.getCodigo(), p);
    }

    // Búsqueda funcional con Optional (O(1) mediante HashMap)
    public Optional<Producto> buscarOptional(String codigo) {
        if (codigo == null) return Optional.empty();
        return Optional.ofNullable(mapaPorCodigo.get(codigo.trim().toUpperCase()));
    }

    // Búsqueda estricta que lanza ProductoNoEncontradoException en lugar de null
    public Producto buscar(String codigo) throws ProductoNoEncontradoException {
        return buscarOptional(codigo)
                .orElseThrow(() -> new ProductoNoEncontradoException(codigo));
    }

    // Elimina un producto de ambas estructuras sincronizadas
    public void eliminar(String codigo) throws ProductoNoEncontradoException {
        Producto p = buscar(codigo);
        listaProductos.remove(p);
        mapaPorCodigo.remove(p.getCodigo());
    }

    // Retorna una copia ordenada según el criterio solicitado (Código, Nombre o FEFO)
    public List<Producto> listarOrdenado(String criterio) {
        List<Producto> copia = new ArrayList<>(listaProductos);
        switch (criterio.toUpperCase()) {
            case "CODIGO":
                Collections.sort(copia); // Usa Comparable<Producto>
                break;
            case "NOMBRE":
                copia.sort(Comparator.comparing(Producto::getNombre, String.CASE_INSENSITIVE_ORDER));
                break;
            case "FEFO":
                // Primero los que caducan más pronto; los no perecibles (null) van al final
                copia.sort(Comparator.comparing(Producto::getFechaCaducidad,
                        Comparator.nullsLast(Comparator.naturalOrder())));
                break;
            default:
                throw new IllegalArgumentException("Criterio de ordenamiento no válido: " + criterio);
        }
        return copia;
    }

    // Registra la cédula del beneficiario en HashSet<String> evitando duplicados semanales
    public void registrarEntregaSemanal(String cedula, String codigoProducto, int cantidad)
            throws InventarioException {
        String cedLimpia = cedula.trim();
        if (!cedLimpia.matches("\\d{10}")) {
            throw new InventarioException("Cédula inválida: debe contener exactamente 10 dígitos numéricos.");
        }
        if (cedulasEntregasSemanales.contains(cedLimpia)) {
            throw new InventarioException("Entrega duplicada: la cédula " + cedLimpia + " ya recibió donación esta semana.");
        }
        Producto prod = buscar(codigoProducto);
        prod.despachar(cantidad); // Puede lanzar ProductoCaducadoException o StockInsuficienteException
        cedulasEntregasSemanales.add(cedLimpia);
    }

    // Reporte ordenado alfabéticamente por categoría usando TreeMap
    public Map<String, Integer> reporteUnidadesPorCategoria() {
        Map<String, Integer> resumen = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Producto p : listaProductos) {
            resumen.merge(p.getCategoria(), p.getStock(), Integer::sum);
        }
        return resumen;
    }

    // Reporte de productos próximos a vencer usando Java Streams
    public List<Producto> reportePorVencer(int diasAlerta) {
        return listaProductos.stream()
                .filter(p -> p.estaPorVencer(diasAlerta))
                .sorted(Comparator.comparing(Producto::getFechaCaducidad))
                .collect(Collectors.toList());
    }

    // Carga masiva desde archivo TXT/CSV usando try-with-resources (cierre automático)
    public int cargarDesdeArchivo(String rutaArchivo) throws IOException, InventarioException {
        int cargados = 0;
        // El BufferedReader se cierra automáticamente al salir del bloque try
        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank() || linea.startsWith("#")) continue;
                String[] partes = linea.split(";");
                String cod = partes[0].trim();
                String nom = partes[1].trim();
                String cat = partes[2].trim();
                int stk = Integer.parseInt(partes[3].trim());
                LocalDate cad = partes[4].trim().equalsIgnoreCase("NONE")
                        ? null : LocalDate.parse(partes[4].trim());
                agregar(new Producto(cod, nom, cat, stk, cad));
                cargados++;
            }
        }
        return cargados;
    }

    // Demostración de ConcurrentModificationException y su solución segura con removeIf
    public void demostrarEliminacionSegura(int stockMinimo) {
        List<Producto> prueba = new ArrayList<>(listaProductos);
        System.out.println("\n--- Demostración ConcurrentModificationException ---");
        try {
            for (Producto p : prueba) {
                if (p.getStock() < stockMinimo) {
                    prueba.remove(p); // Provoca ConcurrentModificationException
                }
            }
        } catch (ConcurrentModificationException e) {
            System.out.println("[CAPTURADA] ConcurrentModificationException al eliminar dentro de for-each.");
        }

        // Corrección profesional con removeIf (O(n) seguro)
        int antes = prueba.size();
        prueba.removeIf(p -> p.getStock() < stockMinimo);
        System.out.println("[CORREGIDO] removeIf ejecutado con éxito. Elementos antes: "
                + antes + " | después: " + prueba.size());
    }

    // Benchmark con System.nanoTime(): búsqueda lineal en ArrayList vs O(1) en HashMap (100,000 items)
    public void ejecutarBenchmark() {
        final int N = 100_000;
        List<Producto> listaGrande = new ArrayList<>(N);
        Map<String, Producto> mapaGrande = new HashMap<>(N);

        for (int i = 0; i < N; i++) {
            Producto p = new Producto("BENCH-" + i, "Item Prueba " + i, "General", 10, null);
            listaGrande.add(p);
            mapaGrande.put(p.getCodigo(), p);
        }

        String objetivo = "BENCH-99999"; // Peor caso para búsqueda lineal

        long t0List = System.nanoTime();
        Producto halladoList = null;
        for (Producto p : listaGrande) {
            if (p.getCodigo().equals(objetivo)) {
                halladoList = p;
                break;
            }
        }
        long t1List = System.nanoTime();

        long t0Map = System.nanoTime();
        Producto halladoMap = mapaGrande.get(objetivo);
        long t1Map = System.nanoTime();

        long nsList = t1List - t0List;
        long nsMap = t1Map - t0Map;

        System.out.println("\n--- Benchmark de Búsqueda (100,000 productos) ---");
        System.out.printf("ArrayList (búsqueda secuencial O(n)) : %,d ns (%.4f ms) -> %s%n",
                nsList, nsList / 1_000_000.0, halladoList != null ? halladoList.getCodigo() : "No");
        System.out.printf("HashMap   (acceso por clave O(1))    : %,d ns (%.4f ms) -> %s%n",
                nsMap, nsMap / 1_000_000.0, halladoMap != null ? halladoMap.getCodigo() : "No");
        if (nsMap > 0) {
            System.out.printf("Conclusión: HashMap fue ~%.1f veces más rápido en este escenario.%n",
                    (double) nsList / nsMap);
        }
    }
}